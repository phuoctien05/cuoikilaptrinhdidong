package com.autoshop.ui.customer.screens.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.autoshop.model.Product
import com.autoshop.model.VehicleFitment
import com.autoshop.model.matchesVehicle
import com.autoshop.ui.components.AutoShopEmptyState
import com.autoshop.ui.components.AutoShopErrorState
import com.autoshop.ui.components.AutoShopLoadingState
import com.autoshop.ui.components.ProductCard
import com.autoshop.ui.customer.viewmodel.ProductViewModel
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun VehicleFitmentSearchScreen(
    productViewModel: ProductViewModel,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit
) {
    val state by productViewModel.uiState.collectAsStateWithLifecycle()
    var selectedMake by rememberSaveable { mutableStateOf("") }
    var selectedModel by rememberSaveable { mutableStateOf("") }
    var selectedYear by rememberSaveable { mutableStateOf("") }
    val fitments = state.products.flatMap(Product::vehicleFitments)
    val makes = fitments.map(VehicleFitment::make).distinctBy(String::lowercase).sorted()
    val models = fitments
        .filter { it.make.equals(selectedMake, ignoreCase = true) }
        .map(VehicleFitment::model)
        .distinctBy(String::lowercase)
        .sorted()
    val years = fitments
        .filter {
            it.make.equals(selectedMake, ignoreCase = true) &&
                it.model.equals(selectedModel, ignoreCase = true)
        }
        .flatMap { it.fromYear..it.toYear }
        .distinct()
        .sortedDescending()
        .map(Int::toString)
    val results = selectedYear.toIntOrNull()?.let { year ->
        state.products.filter { it.matchesVehicle(selectedMake, selectedModel, year) }
    }.orEmpty()

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = AutoShopSpacing.large, vertical = AutoShopSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Quay lại")
                }
                Text(
                    "Tìm phụ tùng theo xe",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                "Chọn chính xác xe của bạn để xem các sản phẩm đã được xác nhận tương thích.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            VehicleSelector(
                label = "Hãng xe",
                value = selectedMake,
                options = makes,
                enabled = makes.isNotEmpty(),
                onSelect = {
                    selectedMake = it
                    selectedModel = ""
                    selectedYear = ""
                }
            )
            VehicleSelector(
                label = "Dòng xe",
                value = selectedModel,
                options = models,
                enabled = selectedMake.isNotBlank(),
                onSelect = {
                    selectedModel = it
                    selectedYear = ""
                }
            )
            VehicleSelector(
                label = "Năm sản xuất",
                value = selectedYear,
                options = years,
                enabled = selectedModel.isNotBlank(),
                onSelect = { selectedYear = it }
            )

            when {
                state.isLoadingProducts -> AutoShopLoadingState(
                    "Đang tải dữ liệu tương thích...",
                    modifier = Modifier.weight(1f)
                )
                state.productError != null -> AutoShopErrorState(
                    message = "Không tải được danh sách sản phẩm.",
                    onRetry = productViewModel::retry,
                    modifier = Modifier.weight(1f),
                    retryLabel = "Thử tải lại"
                )
                makes.isEmpty() -> AutoShopEmptyState(
                    title = "Chưa có dữ liệu tương thích xe",
                    message = "Quản trị viên cần khai báo hãng, dòng và năm xe cho sản phẩm.",
                    modifier = Modifier.weight(1f)
                )
                selectedYear.isBlank() -> AutoShopEmptyState(
                    title = "Chọn xe của bạn",
                    message = "Chọn hãng xe, dòng xe và năm sản xuất để lọc phụ tùng.",
                    modifier = Modifier.weight(1f)
                )
                results.isEmpty() -> AutoShopEmptyState(
                    title = "Chưa tìm thấy phụ tùng phù hợp",
                    message = "Hiện chưa có sản phẩm được khai báo tương thích với xe này.",
                    modifier = Modifier.weight(1f)
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
                ) {
                    items(results, key = Product::id) { product ->
                        ProductCard(
                            product = product,
                            categoryName = state.categories
                                .firstOrNull { it.id == product.categoryId }
                                ?.name.orEmpty(),
                            onClick = { onProductClick(product.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleSelector(
    label: String,
    value: String,
    options: List<String>,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    var expanded by rememberSaveable(label) { mutableStateOf(false) }

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { expanded = !expanded },
            label = { Text(label) },
            readOnly = true,
            enabled = enabled,
            trailingIcon = {
                TextButton(onClick = { expanded = !expanded }, enabled = enabled) {
                    Text(if (expanded) "▲" else "▼")
                }
            },
            placeholder = { Text(if (enabled) "Chọn $label" else "Chọn bước trước") }
        )
        DropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.82f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
