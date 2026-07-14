package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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

@Composable
fun CartScreen(viewModel: ToplandViewModel) {
    val members by viewModel.members.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val cartSummary by viewModel.cartSummary.collectAsState()
    val selectedMember by viewModel.selectedMember.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()
    val isTaxInvoiceRequested by viewModel.isTaxInvoiceRequested.collectAsState()

    var showMemberSearch by remember { mutableStateOf(false) }
    var memberQuery by remember { mutableStateOf("") }
    var showPromptPayQrDialog by remember { mutableStateOf(false) }

    val filteredMembers = members.filter { member ->
        member.phone.contains(memberQuery) || member.name.contains(memberQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (cart.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = ToplandPurple.copy(alpha = 0.3f),
                    modifier = Modifier.size(96.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "ยังไม่มีสินค้าในตะกร้า",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ToplandTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "กรุณาเลือกซื้อสินค้าจากแท็บ POS หน้าร้าน",
                    fontSize = 14.sp,
                    color = ToplandTextSecondary
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.setScreen(Screen.POS) },
                    colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple)
                ) {
                    Icon(imageVector = Icons.Default.PointOfSale, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ไปหน้าร้านค้า POS", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxSize()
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
