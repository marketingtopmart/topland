package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.data.model.Member
import com.example.ui.ToplandViewModel
import com.example.ui.Screen
import com.example.ui.theme.*
import java.util.Locale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

@Composable
fun PosScreen(viewModel: ToplandViewModel) {
    val products by viewModel.products.collectAsState()
    val members by viewModel.members.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val cartSummary by viewModel.cartSummary.collectAsState()
    val selectedMember by viewModel.selectedMember.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()
    val isTaxInvoiceRequested by viewModel.isTaxInvoiceRequested.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ทั้งหมด") }
    var showMemberSearch by remember { mutableStateOf(false) }
    var memberQuery by remember { mutableStateOf("") }

    var showPromptPayQrDialog by remember { mutableStateOf(false) }

    // Filtered POS products with Category filtering
    val filteredProducts = products.filter { product ->
        val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) || product.barcode.contains(searchQuery)
        val matchesCategory = selectedCategory == "ทั้งหมด" || product.category.startsWith(selectedCategory)
        matchesSearch && matchesCategory
    }

    // Filtered members for linkage
    val filteredMembers = members.filter { member ->
        member.phone.contains(memberQuery) || member.name.contains(memberQuery, ignoreCase = true)
    }

    // Adaptive two-column layout for tablets vs single column for mobile
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth > 768.dp

        if (isWideScreen) {
            // Wide Screen: Products Left, Cart Right (Side-by-side)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Products Panel
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PosHeaderSection(viewModel = viewModel, searchQuery = searchQuery, onSearchChange = { searchQuery = it })

                    // Interactive Category Horizontal Bar
                    val categories = listOf("ทั้งหมด") + products.map { it.category.substringBefore(" (") }.distinct()
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(categories) { category ->
                            val isSelected = selectedCategory == category
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) ToplandPurple else ToplandPurpleContainer.copy(alpha = 0.5f))
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = category,
                                    color = if (isSelected) Color.White else ToplandPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(160.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredProducts) { product ->
                            PosProductCard(product = product, onAdd = { viewModel.addToCart(product, 1) })
                        }
                    }
                }

                // Cart / Checkout Panel (on the right)
                Card(
                    modifier = Modifier
                        .weight(0.8f)
                        .fillMaxHeight()
                        .border(1.dp, ToplandBorder, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    CartCheckoutPanel(
                        viewModel = viewModel,
                        cart = cart,
                        cartSummary = cartSummary,
                        selectedMember = selectedMember,
                        paymentMethod = paymentMethod,
                        isTaxInvoiceRequested = isTaxInvoiceRequested,
                        onMemberSearchClick = { showMemberSearch = true },
                        onCheckoutClick = {
                            if (paymentMethod.contains("PromptPay")) {
                                showPromptPayQrDialog = true
                            } else {
                                viewModel.checkout()
                            }
                        }
                    )
                }
            }
        } else {
            // Mobile Screen: Full-screen Product List + Sticky Floating Bottom Cart Summary
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (cart.isNotEmpty()) 76.dp else 0.dp), // space for floating bar
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PosHeaderSection(viewModel = viewModel, searchQuery = searchQuery, onSearchChange = { searchQuery = it })

                    // Horizontal Category List
                    val categories = listOf("ทั้งหมด") + products.map { it.category.substringBefore(" (") }.distinct()
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(categories) { category ->
                            val isSelected = selectedCategory == category
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) ToplandPurple else ToplandPurpleContainer.copy(alpha = 0.5f))
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = category,
                                    color = if (isSelected) Color.White else ToplandPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = if (selectedCategory == "ทั้งหมด") "เลือกสินค้าหน้าร้าน (ค้าปลีกและส่ง)" else "หมวดหมู่: $selectedCategory",
                        fontWeight = FontWeight.Bold,
                        color = ToplandPurple,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredProducts) { product ->
                            PosProductCard(product = product, onAdd = { viewModel.addToCart(product, 1) })
                        }
                    }
                }

                // Sticky/Floating Bottom Cart Summary Bar
                if (cart.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 4.dp, start = 4.dp, end = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, ToplandPurple.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .clickable { viewModel.setScreen(Screen.CART) },
                        colors = CardDefaults.cardColors(containerColor = ToplandPurple),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = ToplandRed, contentColor = Color.White) {
                                            Text("${cartSummary.totalQuantity}")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "ตะกร้าสินค้า",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("สินค้าในตะกร้า", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                                    Text(
                                        text = String.format(Locale.US, "฿%,.2f", cartSummary.finalPrice),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("ดูตะกร้าและชำระเงิน", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // PromptPay QR digital payment dialog
    if (showPromptPayQrDialog) {
        PromptPayQrDialog(
            amount = cartSummary.finalPrice,
            onDismiss = { showPromptPayQrDialog = false },
            onConfirm = {
                showPromptPayQrDialog = false
                viewModel.checkout()
            }
        )
    }

    // Member search/add overlay dialog
    if (showMemberSearch) {
        AlertDialog(
            onDismissRequest = { showMemberSearch = false },
            title = { Text("เชื่อมโยงสมาชิก เอ ที พอยต์") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = memberQuery,
                        onValueChange = { memberQuery = it },
                        placeholder = { Text("ค้นหาด้วยชื่อ หรือเบอร์โทรสิบหลัก") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredMembers) { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ToplandPurpleContainer.copy(alpha = 0.5f))
                                    .clickable {
                                        viewModel.selectMember(m)
                                        showMemberSearch = false
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = m.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = "เบอร์: ${m.phone}", fontSize = 12.sp, color = ToplandTextSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(ToplandPurple, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "${m.points} แต้ม", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMemberSearch = false }) {
                    Text("ปิดหน้าต่าง")
                }
            }
        )
    }
}

@Composable
fun PosHeaderSection(
    viewModel: ToplandViewModel,
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    val barcodeQuery by viewModel.barcodeQuery.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // App header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PointOfSale,
                    contentDescription = null,
                    tint = ToplandPurple,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ระบบหน้าร้านขายปลีกและส่ง (POS)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ToplandPurple
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product Search text
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("ค้นหาสินค้า...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .weight(1.2f)
                    .height(52.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ToplandPurple,
                    focusedLabelColor = ToplandPurple
                )
            )

            // Simulated Barcode Scanner (Type and Enter / Trigger buttons)
            Row(
                modifier = Modifier
                    .weight(1.8f)
                    .background(Color(0xFFEEEEEE), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = ToplandPurple,
                    modifier = Modifier.size(20.dp)
                )
                OutlinedTextField(
                    value = barcodeQuery,
                    onValueChange = { viewModel.barcodeQuery.value = it },
                    placeholder = { Text("ยิงบาร์โค้ดสินค้า...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ToplandPurple,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                )
                Button(
                    onClick = { viewModel.handleBarcodeScan() },
                    colors = ButtonDefaults.buttonColors(containerColor = ToplandRed),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("จำลองการยิง", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Quick scanner simulation keys
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("จำลองยิงบาร์โค้ดทันที:", fontSize = 9.sp, color = ToplandTextSecondary)
            Box(
                modifier = Modifier
                    .background(ToplandPurpleContainer, RoundedCornerShape(4.dp))
                    .clickable {
                        viewModel.barcodeQuery.value = "8850029011111"
                        viewModel.handleBarcodeScan()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text("🔴 แสกนโค้ก", fontSize = 9.sp, color = ToplandPurple, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .background(ToplandPurpleContainer, RoundedCornerShape(4.dp))
                    .clickable {
                        viewModel.barcodeQuery.value = "8851012110123"
                        viewModel.handleBarcodeScan()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text("🍜 แสกนมาม่า", fontSize = 9.sp, color = ToplandPurple, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PosProductCard(
    product: Product,
    onAdd: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, ToplandBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onAdd),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Category/Stock indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(ToplandPurpleContainer, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = product.category.substringBefore(" ("),
                        fontSize = 8.sp,
                        color = ToplandPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "สต็อก: ${product.stockQuantity}",
                    fontSize = 9.sp,
                    color = if (product.stockQuantity < 10) ToplandRed else Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = ToplandTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(34.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Pricing tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("ราคาปลีกปกติ", fontSize = 8.sp, color = ToplandTextSecondary)
                    Text(
                        text = String.format(Locale.US, "%.0f.-", product.priceRetail),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = ToplandPurple
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("ส่งเมื่อซื้อ ${product.wholesaleThreshold}+", fontSize = 7.sp, color = ToplandRed)
                    Text(
                        text = String.format(Locale.US, "%.0f.-", product.priceWholesale),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ToplandRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(imageVector = Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ใส่ตะกร้า", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CartCheckoutPanel(
    viewModel: ToplandViewModel,
    cart: Map<Product, Int>,
    cartSummary: com.example.ui.CartSummary,
    selectedMember: Member?,
    paymentMethod: String,
    isTaxInvoiceRequested: Boolean,
    onMemberSearchClick: () -> Unit,
    onCheckoutClick: () -> Unit
) {
    val taxName by viewModel.taxInvoiceName.collectAsState()
    val taxId by viewModel.taxInvoiceTaxId.collectAsState()
    val taxAddress by viewModel.taxInvoiceAddress.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Cart Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null, tint = ToplandPurple)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ตะกร้าสินค้า (${cartSummary.totalQuantity})", fontWeight = FontWeight.Bold, color = ToplandPurple, fontSize = 14.sp)
            }
            if (cart.isNotEmpty()) {
                TextButton(onClick = { viewModel.clearCart() }) {
                    Text("ล้างตะกร้า", color = ToplandRed, fontSize = 12.sp)
                }
            }
        }

        // Cart items list (Scrollable)
        Box(modifier = Modifier.weight(1f)) {
            if (cart.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("ยังไม่มีสินค้าในตะกร้า", color = ToplandTextSecondary, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cart.keys.toList()) { p ->
                        val qty = cart[p] ?: 0
                        val isWholesale = qty >= p.wholesaleThreshold
                        val price = if (isWholesale) p.priceWholesale else p.priceRetail

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.3f)) {
                                Text(
                                    text = p.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "฿%.2f / ชิ้น", price),
                                        fontSize = 11.sp,
                                        color = ToplandPurple
                                    )
                                    if (isWholesale) {
                                        Box(
                                            modifier = Modifier
                                                .background(ToplandRedContainer, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("ราคาส่ง 📦", fontSize = 8.sp, color = ToplandRed, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Quantity selectors
                            Row(
                                modifier = Modifier.weight(0.9f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.updateCartQuantity(p, qty - 1) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "$qty",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(20.dp),
                                    textAlign = TextAlign.Center
                                )
                                IconButton(
                                    onClick = { viewModel.updateCartQuantity(p, qty + 1) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }

                            Text(
                                text = String.format(Locale.US, "฿%.1f", price * qty),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(0.6f),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }

        // Loyalty Member link block
        Divider(color = Color(0xFFF3F0F7), modifier = Modifier.padding(vertical = 8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF9F6FC))
                .clickable(onClick = onMemberSearchClick)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (selectedMember != null) Icons.Default.VerifiedUser else Icons.Default.Loyalty,
                    contentDescription = null,
                    tint = if (selectedMember != null) Color(0xFF2E7D32) else ToplandPurple,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = selectedMember?.let { "${it.name} (${it.tier})" } ?: "ค้นหาสมาชิกสะสมแต้ม เอ ที พอยต์",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedMember != null) Color(0xFF2E7D32) else ToplandTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectedMember != null) {
                IconButton(onClick = { viewModel.selectMember(null) }, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = ToplandRed, modifier = Modifier.size(14.dp))
                }
            } else {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = ToplandPurple, modifier = Modifier.size(16.dp))
            }
        }

        // Digital Payment selection
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("PromptPay QR 📱", "เงินสด 💵", "บัตรเครดิต 💳").forEach { method ->
                val isSelected = paymentMethod == method
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) ToplandPurple else Color(0xFFF3F4F6))
                        .clickable { viewModel.setPaymentMethod(method) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = method,
                        color = if (isSelected) Color.White else ToplandTextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Full tax invoice options
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isTaxInvoiceRequested,
                onCheckedChange = { viewModel.toggleTaxInvoice(it) },
                colors = CheckboxDefaults.colors(checkedColor = ToplandPurple)
            )
            Text(
                text = "ออกใบกำกับภาษีเต็มรูปแบบ (E-Tax)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ToplandPurple
            )
        }

        if (isTaxInvoiceRequested) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = taxName,
                    onValueChange = { viewModel.taxInvoiceName.value = it },
                    placeholder = { Text("ชื่อบริษัท / ชื่อผู้ซื้อ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 11.sp)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = taxId,
                        onValueChange = { viewModel.taxInvoiceTaxId.value = it },
                        placeholder = { Text("เลขผู้เสียภาษี 13 หลัก") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                    OutlinedTextField(
                        value = taxAddress,
                        onValueChange = { viewModel.taxInvoiceAddress.value = it },
                        placeholder = { Text("ที่อยู่ผู้ซื้อ") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calculations and checkout triggers
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ToplandPurpleContainer.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (cartSummary.discountAmount > 0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ส่วนลดราคาส่งสะสม:", fontSize = 11.sp, color = ToplandRed)
                    Text(String.format(Locale.US, "-฿%,.2f", cartSummary.discountAmount), fontSize = 11.sp, color = ToplandRed, fontWeight = FontWeight.Bold)
                }
            }
            if (selectedMember != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("แต้มสะสมที่จะได้รับ:", fontSize = 11.sp, color = Color(0xFF2E7D32))
                    Text("+${cartSummary.pointsEarned} แต้ม เอ ที", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ยอดสุทธิที่ต้องชำระ:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ToplandPurple)
                Text(String.format(Locale.US, "฿%,.2f", cartSummary.finalPrice), fontSize = 18.sp, fontWeight = FontWeight.Black, color = ToplandPurple)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Checkout Button
        Button(
            onClick = onCheckoutClick,
            colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("checkout_payment_button"),
            enabled = cart.isNotEmpty()
        ) {
            Icon(imageVector = Icons.Default.Payments, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("ชำระเงินและพิมพ์ใบเสร็จ", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PromptPayQrDialog(
    amount: Double,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.QrCode2, contentDescription = null, tint = Color(0xFF003D6D))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ชำระผ่าน PromptPay QR")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("สแกนคิวอาร์โค้ดด้วยแอปธนาคารใดก็ได้เพื่อชำระเงิน", fontSize = 12.sp, color = ToplandTextSecondary)

                // PromptPay style Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .background(Color(0xFF003D6D), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Thai QR Payment", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                // QR Canvas
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .border(1.dp, Color.LightGray)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sizeVal = this.size.width
                        val padding = 10f
                        val qrSize = sizeVal - padding * 2

                        // Drawing simulated QR box corners
                        drawRect(Color.Black, Offset(padding, padding), Size(45f, 45f))
                        drawRect(Color.White, Offset(padding + 10f, padding + 10f), Size(25f, 25f))

                        drawRect(Color.Black, Offset(padding + qrSize - 45f, padding), Size(45f, 45f))
                        drawRect(Color.White, Offset(padding + qrSize - 35f, padding + 10f), Size(25f, 25f))

                        drawRect(Color.Black, Offset(padding, padding + qrSize - 45f), Size(45f, 45f))
                        drawRect(Color.White, Offset(padding + 10f, padding + qrSize - 35f), Size(25f, 25f))

                        // Draw lines as QR modules patterns
                        for (i in 0..10) {
                            val x = padding + 60f + (i * 12f)
                            if (i % 2 == 0) {
                                drawLine(Color.Black, Offset(x, padding + 15f), Offset(x, padding + qrSize - 60f), strokeWidth = 5f)
                            }
                        }
                    }
                }

                Text(
                    text = String.format(Locale.US, "ยอดชำระ: ฿%,.2f", amount),
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = ToplandPurple
                )
                Text("เลขบัญชีผู้รับ: บริษัท ท็อปแลนด์อาเขต จำกัด", fontSize = 11.sp, color = ToplandTextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple)
            ) {
                Text("ชำระเงินสำเร็จแล้ว")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        }
    )
}
