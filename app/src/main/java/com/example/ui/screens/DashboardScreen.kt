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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SalesTransaction
import com.example.data.model.Product
import com.example.ui.ToplandViewModel
import com.example.ui.components.InvoiceDialog
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: ToplandViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val products by viewModel.products.collectAsState()
    val transactionItems by viewModel.transactionItems.collectAsState()

    var selectedTxForDialog by remember { mutableStateOf<SalesTransaction?>(null) }
    val itemsForSelectedTx by viewModel.itemsForSelectedTransaction.collectAsState()

    // 1. Calculations
    val totalSales = transactions.sumOf { it.finalPrice }
    val totalDiscounts = transactions.sumOf { it.discountAmount }
    val transactionCount = transactions.size
    val averageTicket = if (transactionCount > 0) totalSales / transactionCount else 0.0

    // Low stock items filtering
    val lowStockItems = products.filter { it.stockQuantity < 10 }

    // Grouping category sales for charts
    val categorySales = remember(transactionItems) {
        val map = mutableMapOf<String, Double>()
        transactionItems.forEach { item ->
            // Map categories simply (Beverage, Food, Grain, Household)
            val cleanCategory = if (item.productName.contains("โค้ก") || item.productName.contains("น้ำ") || item.productName.contains("นม") || item.productName.contains("โออิชิ")) {
                "เครื่องดื่ม"
            } else if (item.productName.contains("มาม่า") || item.productName.contains("ปลากระป๋อง")) {
                "อาหารแห้ง"
            } else if (item.productName.contains("ข้าว")) {
                "ข้าวและแป้ง"
            } else {
                "ของใช้ในบ้าน"
            }
            map[cleanCategory] = (map[cleanCategory] ?: 0.0) + item.totalPrice
        }
        // Fill default if empty for visualization aesthetics
        if (map.isEmpty()) {
            map["เครื่องดื่ม"] = 1250.0
            map["อาหารแห้ง"] = 890.0
            map["ข้าวและแป้ง"] = 1800.0
            map["ของใช้ในบ้าน"] = 620.0
        }
        map
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dashboard Title banner
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "แดชบอร์ดสรุปยอดขาย",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ToplandPurple
                    )
                    Text(
                        text = "รายงานวิเคราะห์ยอดแบบเรียลไทม์ (REAL-TIME)",
                        style = MaterialTheme.typography.bodySmall,
                        color = ToplandTextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = null,
                    tint = ToplandPurple,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "ยอดขายรวมสุทธิ",
                        value = String.format(Locale.US, "฿%,.2f", totalSales),
                        icon = Icons.Default.AttachMoney,
                        containerColor = ToplandPurple,
                        contentColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "บิลที่ขายได้",
                        value = "$transactionCount รายการ",
                        icon = Icons.Default.LocalMall,
                        containerColor = ToplandRed,
                        contentColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "ส่วนลดราคาส่งสะสม",
                        value = String.format(Locale.US, "฿%,.2f", totalDiscounts),
                        icon = Icons.Default.TrendingDown,
                        containerColor = ToplandSurface,
                        contentColor = ToplandTextPrimary,
                        borderColor = ToplandBorder,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "ยอดเฉลี่ยต่อบิล",
                        value = String.format(Locale.US, "฿%,.1f", averageTicket),
                        icon = Icons.Default.TrendingUp,
                        containerColor = ToplandSurface,
                        contentColor = ToplandTextPrimary,
                        borderColor = ToplandBorder,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Beautiful custom Canvas Sales Charts
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ToplandBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "สัดส่วนยอดขายแบ่งตามหมวดหมู่ (บาท)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ToplandPurple
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    CategoryBarChart(categorySales = categorySales)
                }
            }
        }

        // Low stock Warehouse alert
        if (lowStockItems.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ToplandRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ToplandRedContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ToplandRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "สินค้าใกล้หมดคลังออนไลน์ (ต่ำกว่า 10 ชิ้น)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ToplandRed
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            lowStockItems.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ToplandTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.5f)
                                    )
                                    Text(
                                        text = "คงเหลือเพียง ${item.stockQuantity} ชิ้น ⚠️",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ToplandRed,
                                        modifier = Modifier.weight(0.7f),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Real-time Past transactions
        item {
            Text(
                text = "ประวัติการขายล่าสุด (คลิกเพื่อดูใบกำกับภาษีเต็มรูปแบบ)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ToplandPurple,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ไม่มีข้อมูลประวัติธุรกรรม",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ToplandTextSecondary
                    )
                }
            }
        } else {
            items(transactions) { tx ->
                TransactionRow(
                    transaction = tx,
                    onClick = {
                        viewModel.viewInvoiceDetails(tx)
                        selectedTxForDialog = tx
                    }
                )
            }
        }
    }

    // Display re-printable Receipt / Invoice dialog if selected
    if (selectedTxForDialog != null) {
        InvoiceDialog(
            transaction = selectedTxForDialog!!,
            items = itemsForSelectedTx,
            onDismiss = {
                viewModel.viewInvoiceDetails(null)
                selectedTxForDialog = null
            }
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .let {
                if (borderColor != null) it.border(1.dp, borderColor, RoundedCornerShape(16.dp)) else it
            },
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (containerColor == Color.White) ToplandPurple else ToplandGold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = contentColor
            )
        }
    }
}

@Composable
fun CategoryBarChart(categorySales: Map<String, Double>) {
    val keys = categorySales.keys.toList()
    val values = categorySales.values.toList()
    val maxValue = (values.maxOrNull() ?: 1.0).coerceAtLeast(1.0)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        keys.forEachIndexed { index, category ->
            val saleVal = categorySales[category] ?: 0.0
            val fraction = (saleVal / maxValue).toFloat()

            val barColor = when (category) {
                "เครื่องดื่ม" -> Brush.horizontalGradient(listOf(ToplandPurple, ToplandPurpleLight))
                "อาหารแห้ง" -> Brush.horizontalGradient(listOf(ToplandRed, Color(0xFFFFA299)))
                "ข้าวและแป้ง" -> Brush.horizontalGradient(listOf(ToplandGold, Color(0xFFFEEA00)))
                else -> Brush.horizontalGradient(listOf(Color(0xFF00B4D8), Color(0xFF90E0EF)))
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = category,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ToplandTextPrimary
                    )
                    Text(
                        text = String.format(Locale.US, "฿%,.2f", saleVal),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ToplandPurple
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))

                // Draw horizontal bar representing fraction
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEEEEEE))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(RoundedCornerShape(8.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: SalesTransaction,
    onClick: () -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM yy • HH:mm", Locale.getDefault())
    val dateStr = formatter.format(Date(transaction.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ToplandBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.5f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (transaction.taxInvoiceRequested) ToplandPurpleContainer else Color(0xFFFFF2F2),
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = if (transaction.taxInvoiceRequested) ToplandPurple else ToplandRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = transaction.transactionId,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ToplandTextPrimary
                    )
                    Text(
                        text = dateStr,
                        fontSize = 11.sp,
                        color = ToplandTextSecondary
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1.2f)
            ) {
                Text(
                    text = String.format(Locale.US, "฿%,.2f", transaction.finalPrice),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = ToplandPurple
                )
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .background(Color(0xFFF3F4F6), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (transaction.taxInvoiceRequested) "VAT 7% • ใบกำกับภาษี" else "ใบเสร็จอย่างย่อ",
                        fontSize = 9.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
