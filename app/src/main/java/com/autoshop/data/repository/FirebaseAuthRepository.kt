package com.autoshop.data.repository

import com.autoshop.model.Address
import com.autoshop.model.UserProfile
import com.autoshop.model.UserRole
import com.autoshop.repository.AuthError
import com.autoshop.repository.AuthOperationResult
import com.autoshop.repository.AuthRepository
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.io.IOException

class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    override suspend fun restoreSession(): AuthOperationResult<UserProfile?> {
        val firebaseUser = firebaseAuth.currentUser
            ?: return AuthOperationResult.Success(null)

        return try {
            AuthOperationResult.Success(loadProfile(firebaseUser.uid))
        } catch (exception: ProfileNotFoundException) {
            firebaseAuth.signOut()
            AuthOperationResult.Failure(AuthError.PROFILE_NOT_FOUND)
        } catch (exception: InvalidUserProfileException) {
            firebaseAuth.signOut()
            AuthOperationResult.Failure(AuthError.PROFILE_INVALID)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseException) {
            AuthOperationResult.Failure(mapFirebaseError(exception))
        } catch (exception: IOException) {
            AuthOperationResult.Failure(AuthError.NETWORK)
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): AuthOperationResult<UserProfile> {
        val firebaseUser = try {
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .await()
                .user
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseException) {
            return AuthOperationResult.Failure(mapFirebaseError(exception))
        } catch (exception: IOException) {
            return AuthOperationResult.Failure(AuthError.NETWORK)
        } ?: return AuthOperationResult.Failure(AuthError.UNKNOWN)

        val profile = UserProfile(
            uid = firebaseUser.uid,
            fullName = fullName,
            email = email,
            phone = phone,
            address = Address(),
            role = UserRole.CUSTOMER
        )

        val writeError = try {
            firestore.collection(USERS_COLLECTION)
                .document(firebaseUser.uid)
                .set(profile.toFirestoreDocument())
                .await()
            null
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseException) {
            mapFirebaseError(exception)
        } catch (exception: IOException) {
            AuthError.NETWORK
        }

        if (writeError != null) {
            val accountRemoved = tryRemoveNewAccount(firebaseUser)
            if (!accountRemoved) {
                firebaseAuth.signOut()
                return AuthOperationResult.Failure(
                    AuthError.PROFILE_SAVE_FAILED_ACCOUNT_REMAINS
                )
            }
            return AuthOperationResult.Failure(AuthError.PROFILE_SAVE_FAILED)
        }

        return AuthOperationResult.Success(profile)
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): AuthOperationResult<UserProfile> {
        return try {
            val firebaseUser = firebaseAuth
                .signInWithEmailAndPassword(email, password)
                .await()
                .user ?: return AuthOperationResult.Failure(AuthError.UNKNOWN)

            AuthOperationResult.Success(loadProfile(firebaseUser.uid))
        } catch (exception: ProfileNotFoundException) {
            firebaseAuth.signOut()
            AuthOperationResult.Failure(AuthError.PROFILE_NOT_FOUND)
        } catch (exception: InvalidUserProfileException) {
            firebaseAuth.signOut()
            AuthOperationResult.Failure(AuthError.PROFILE_INVALID)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseException) {
            AuthOperationResult.Failure(mapFirebaseError(exception))
        } catch (exception: IOException) {
            AuthOperationResult.Failure(AuthError.NETWORK)
        }
    }

    override suspend fun sendPasswordResetEmail(
        email: String
    ): AuthOperationResult<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            AuthOperationResult.Success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseAuthException) {
            if (exception.errorCode == "ERROR_USER_NOT_FOUND") {
                AuthOperationResult.Success(Unit)
            } else {
                AuthOperationResult.Failure(mapFirebaseError(exception))
            }
        } catch (exception: FirebaseException) {
            AuthOperationResult.Failure(mapFirebaseError(exception))
        } catch (exception: IOException) {
            AuthOperationResult.Failure(AuthError.NETWORK)
        }
    }

    override suspend fun updateProfile(
        profile: UserProfile
    ): AuthOperationResult<UserProfile> {
        if (firebaseAuth.currentUser?.uid != profile.uid) {
            return AuthOperationResult.Failure(AuthError.AUTH_REQUIRED)
        }

        return try {
            firestore.collection(USERS_COLLECTION)
                .document(profile.uid)
                .update(
                    mapOf(
                        "fullName" to profile.fullName,
                        "phone" to profile.phone,
                        "address" to mapOf(
                            "line" to profile.address.line,
                            "ward" to profile.address.ward,
                            "district" to profile.address.district,
                            "city" to profile.address.city
                        )
                    )
                )
                .await()
            AuthOperationResult.Success(profile)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseException) {
            val error = when (exception) {
                is FirebaseFirestoreException -> when (exception.code) {
                    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        AuthError.PERMISSION_DENIED
                    FirebaseFirestoreException.Code.UNAVAILABLE,
                    FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                        AuthError.NETWORK
                    else -> AuthError.UNKNOWN
                }
                is FirebaseNetworkException -> AuthError.NETWORK
                else -> AuthError.UNKNOWN
            }
            AuthOperationResult.Failure(error)
        } catch (exception: IOException) {
            AuthOperationResult.Failure(AuthError.NETWORK)
        }
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    private suspend fun loadProfile(uid: String): UserProfile {
        val snapshot = firestore.collection(USERS_COLLECTION)
            .document(uid)
            .get()
            .await()

        if (!snapshot.exists()) {
            throw ProfileNotFoundException()
        }

        val data = snapshot.data ?: throw InvalidUserProfileException()
        val roleValue = data["role"] as? String
            ?: throw InvalidUserProfileException()
        val role = UserRole.fromValue(roleValue)
            ?: throw InvalidUserProfileException()
        val addressData = data["address"] as? Map<*, *>
            ?: throw InvalidUserProfileException()

        return UserProfile(
            uid = uid,
            fullName = data["fullName"] as? String
                ?: throw InvalidUserProfileException(),
            email = data["email"] as? String
                ?: throw InvalidUserProfileException(),
            phone = data["phone"] as? String
                ?: throw InvalidUserProfileException(),
            address = Address(
                line = addressData["line"] as? String
                    ?: throw InvalidUserProfileException(),
                ward = addressData["ward"] as? String
                    ?: throw InvalidUserProfileException(),
                district = addressData["district"] as? String
                    ?: throw InvalidUserProfileException(),
                city = addressData["city"] as? String
                    ?: throw InvalidUserProfileException()
            ),
            role = role
        )
    }

    private suspend fun tryRemoveNewAccount(user: FirebaseUser): Boolean =
        try {
            user.delete().await()
            true
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: FirebaseException) {
            false
        } catch (exception: IOException) {
            false
        }

    private fun UserProfile.toFirestoreDocument(): Map<String, Any> = mapOf(
        "fullName" to fullName,
        "email" to email,
        "phone" to phone,
        "address" to mapOf(
            "line" to address.line,
            "ward" to address.ward,
            "district" to address.district,
            "city" to address.city
        ),
        "role" to UserRole.CUSTOMER.value,
        "createdAt" to FieldValue.serverTimestamp()
    )

    private fun mapFirebaseError(exception: FirebaseException): AuthError =
        when (exception) {
            is FirebaseAuthException -> when (exception.errorCode) {
                "ERROR_INVALID_EMAIL" -> AuthError.INVALID_EMAIL
                "ERROR_WEAK_PASSWORD" -> AuthError.WEAK_PASSWORD
                "ERROR_EMAIL_ALREADY_IN_USE" -> AuthError.EMAIL_ALREADY_IN_USE
                "ERROR_USER_NOT_FOUND" -> AuthError.USER_NOT_FOUND
                "ERROR_WRONG_PASSWORD",
                "ERROR_INVALID_CREDENTIAL",
                "ERROR_INVALID_LOGIN_CREDENTIALS" -> AuthError.INVALID_CREDENTIALS
                "ERROR_NETWORK_REQUEST_FAILED" -> AuthError.NETWORK
                else -> AuthError.UNKNOWN
            }
            is FirebaseNetworkException -> AuthError.NETWORK
            is FirebaseFirestoreException -> when (exception.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    AuthError.PERMISSION_DENIED
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> AuthError.NETWORK
                else -> AuthError.UNKNOWN
            }
            else -> AuthError.UNKNOWN
        }

    private class ProfileNotFoundException : Exception()
    private class InvalidUserProfileException : Exception()

    private companion object {
        const val USERS_COLLECTION = "users"
    }
}
