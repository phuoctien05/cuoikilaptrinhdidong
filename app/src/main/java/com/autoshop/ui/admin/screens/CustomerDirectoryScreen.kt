package com.autoshop.ui.admin.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autoshop.model.UserRole
import com.google.firebase.firestore.FirebaseFirestore

private data class DirectoryUser(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: UserRole
)

@Composable
fun CustomerDirectoryScreen(
    canManageRoles: Boolean,
    onBack: () -> Unit
) {
    var users by remember { mutableStateOf<List<DirectoryUser>>(emptyList()) }
    var search by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val firestore = remember { FirebaseFirestore.getInstance() }

    DisposableEffect(canManageRoles, firestore) {
        val collection = firestore.collection("users")
        val query = if (canManageRoles) collection else collection.whereEqualTo("role", "customer")
        val registration = query.addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                error = exception.localizedMessage ?: "Không thể tải danh sách khách hàng."
            } else {
                error = null
                users = snapshot?.documents.orEmpty().mapNotNull { document ->
                    val role = UserRole.fromValue(document.getString("role").orEmpty())
                        ?: return@mapNotNull null
                    DirectoryUser(
                        id = document.id,
                        name = document.getString("fullName").orEmpty(),
                        email = document.getString("email").orEmpty(),
                        phone = document.getString("phone").orEmpty(),
                        role = role
                    )
                }
            }
        }
        onDispose { registration.remove() }
    }

    val filteredUsers = users.filter { user ->
        val term = search.trim()
        term.isEmpty() || user.name.contains(term, true) ||
            user.email.contains(term, true) || user.phone.contains(term, true)
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onBack) { Text("Quay lại") }
                Text(
                    if (canManageRoles) "Khách hàng & nhân viên" else "Hỗ trợ khách hàng",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tìm tên, email hoặc số điện thoại") },
                singleLine = true
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Text("${filteredUsers.size} tài khoản")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredUsers, key = DirectoryUser::id) { user ->
                    DirectoryUserCard(
                        user = user,
                        canManageRoles = canManageRoles,
                        onRoleChange = { newRole ->
                            firestore.collection("users").document(user.id)
                                .update("role", newRole.value)
                                .addOnFailureListener { exception ->
                                    error = exception.localizedMessage
                                        ?: "Không thể cập nhật quyền."
                                }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectoryUserCard(
    user: DirectoryUser,
    canManageRoles: Boolean,
    onRoleChange: (UserRole) -> Unit
) {
    var expanded by remember(user.id) { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(user.name.ifBlank { "Chưa cập nhật tên" }, style = MaterialTheme.typography.titleMedium)
            Text(user.email)
            if (user.phone.isNotBlank()) Text(user.phone)
            if (canManageRoles && user.role != UserRole.ADMIN) {
                Column {
                    OutlinedButton(onClick = { expanded = true }) {
                        Text("Vai trò: ${user.role.value}")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf(
                            UserRole.CUSTOMER,
                            UserRole.ORDER_STAFF,
                            UserRole.INVENTORY_STAFF,
                            UserRole.CUSTOMER_SUPPORT
                        ).forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.value) },
                                onClick = {
                                    expanded = false
                                    if (role != user.role) onRoleChange(role)
                                }
                            )
                        }
                    }
                }
            } else {
                Text("Vai trò: ${user.role.value}", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
