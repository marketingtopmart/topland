package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.ToplandViewModel
import com.example.ui.theme.*
import java.util.Locale
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarehouseScreen(viewModel: ToplandViewModel) {
    val products by viewModel.products.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ทั้งหมด") }

    var showEditDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }

    val categories = listOf("ทั้งหมด", "เครื่องดื่ม (Beverage)", "อาหารแห้ง (Food)", "ข้าวและแป้ง (Grain)", "ของใช้ในบ้าน (Household)")

    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { product ->
            val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) || product.barcode.contains(searchQuery)
            val matchesCategory = selectedCategory == "ทั้งหมด" || product.category == selectedCategory
            matchesSearch && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "คลังสินค้าออนไลน์",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ToplandPurple
                )
                Text(
                    text = "จัดการสต็อกและอัปเดตราคา ค้าปลีก-ส่ง",
                    style = MaterialTheme.typography.bodySmall,
                    color = ToplandTextSecondary
                )
            }
            Button(
                onClick = {
                    productToEdit = null
                    showEditDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple),
                modifier = Modifier.testTag("add_product_warehouse_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("เพิ่มสินค้าใหม่")
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ค้นหารายการสินค้าในคลัง / บาร์โค้ดสิบสามหลัก...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_warehouse_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ToplandPurple,
                focusedLabelColor = ToplandPurple
            )
        )

        // Category Scrollable Filter Tabs
        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
            edgePadding = 0.dp,
            indicator = { tabPositions ->
                val tabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)
                if (tabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                        color = ToplandPurple
                    )
                }
            },
            containerColor = Color.Transparent
        ) {
            categories.forEach { category ->
                val isSelected = category == selectedCategory
                Tab(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    text = {
                        Text(
                            text = category.substringBefore(" ("),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) ToplandPurple else ToplandTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        // Inventory list
        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "ไม่พบข้อมูลสินค้าตรงตามเงื่อนไข",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ToplandTextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProducts) { product ->
                    WarehouseProductCard(
                        product = product,
                        onEdit = {
                            productToEdit = product
                            showEditDialog = true
                        },
                        onDelete = {
                            viewModel.deleteProduct(product)
                        }
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        ProductEditDialog(
            product = productToEdit,
            onDismiss = { showEditDialog = false },
            onSave = { id, barcode, name, retail, wholesale, threshold, qty, category ->
                viewModel.saveProduct(id, barcode, name, retail, wholesale, threshold, qty, category)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun WarehouseProductCard(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val stockColor = when {
        product.stockQuantity >= 25 -> Color(0xFF2E7D32) // Healthy stock - Green
        product.stockQuantity >= 10 -> Color(0xFFE65100) // Medium stock - Orange
        else -> ToplandRed // Low stock - Red
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ToplandBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1.5f)) {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = ToplandTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "บาร์โค้ด: ${product.barcode}",
                        fontSize = 11.sp,
                        color = ToplandTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(ToplandPurpleContainer, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = ToplandPurple
                        )
                    }
                }

                // Stock label pill
                Box(
                    modifier = Modifier
                        .background(stockColor.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                        .border(1.dp, stockColor, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ในคลัง: ${product.stockQuantity} ชิ้น",
                        color = stockColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF3F0F7))

            // Pricing details and Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Text("ราคาปลีกปกติ", fontSize = 10.sp, color = ToplandTextSecondary)
                            Text(
                                text = String.format(Locale.US, "฿%,.2f", product.priceRetail),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ToplandTextPrimary
                            )
                        }
                        Column {
                            Text("ราคาส่งยกลัง", fontSize = 10.sp, color = ToplandTextSecondary)
                            Text(
                                text = String.format(Locale.US, "฿%,.2f", product.priceWholesale),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ToplandRed
                            )
                        }
                        Column {
                            Text("ขั้นต่ำราคาส่ง", fontSize = 10.sp, color = ToplandTextSecondary)
                            Text(
                                text = "${product.wholesaleThreshold} ชิ้นขึ้นไป",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ToplandPurple
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(36.dp)
                            .background(ToplandPurpleContainer, RoundedCornerShape(8.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = ToplandPurple, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFFFE5E5), RoundedCornerShape(8.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ToplandRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: (id: Int, barcode: String, name: String, priceRetail: Double, priceWholesale: Double, wholesaleThreshold: Int, stockQuantity: Int, category: String) -> Unit
) {
    var barcode by remember { mutableStateOf(product?.barcode ?: "") }
    var name by remember { mutableStateOf(product?.name ?: "") }
    var priceRetailStr by remember { mutableStateOf(product?.priceRetail?.toString() ?: "") }
    var priceWholesaleStr by remember { mutableStateOf(product?.priceWholesale?.toString() ?: "") }
    var wholesaleThresholdStr by remember { mutableStateOf(product?.wholesaleThreshold?.toString() ?: "10") }
    var stockQuantityStr by remember { mutableStateOf(product?.stockQuantity?.toString() ?: "50") }

    val categories = listOf("เครื่องดื่ม (Beverage)", "อาหารแห้ง (Food)", "ข้าวและแป้ง (Grain)", "ของใช้ในบ้าน (Household)")
    var selectedCategory by remember { mutableStateOf(product?.category ?: categories[0]) }
    var categoryExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Inventory, contentDescription = null, tint = ToplandPurple)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (product == null) "เพิ่มสินค้าใหม่ในคลัง" else "แก้ไขข้อมูลสินค้า")
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("ชื่อสินค้า") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("บาร์โค้ด / รหัสสินค้า (13 หลัก)") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Numbers, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = priceRetailStr,
                            onValueChange = { priceRetailStr = it },
                            label = { Text("ราคาปลีก (บาท)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceWholesaleStr,
                            onValueChange = { priceWholesaleStr = it },
                            label = { Text("ราคาส่ง (บาท)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = wholesaleThresholdStr,
                            onValueChange = { wholesaleThresholdStr = it },
                            label = { Text("ขั้นต่ำราคาส่ง (ชิ้น)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stockQuantityStr,
                            onValueChange = { stockQuantityStr = it },
                            label = { Text("จำนวนในคลัง") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("หมวดหมู่สินค้า") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category) },
                                    onClick = {
                                        selectedCategory = category
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val retail = priceRetailStr.toDoubleOrNull() ?: 0.0
                    val wholesale = priceWholesaleStr.toDoubleOrNull() ?: 0.0
                    val threshold = wholesaleThresholdStr.toIntOrNull() ?: 10
                    val qty = stockQuantityStr.toIntOrNull() ?: 0

                    onSave(product?.id ?: 0, barcode, name, retail, wholesale, threshold, qty, selectedCategory)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple)
            ) {
                Text("บันทึกข้อมูล")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        }
    )
}
