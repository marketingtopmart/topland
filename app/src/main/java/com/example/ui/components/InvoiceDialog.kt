package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.SalesTransaction
import com.example.data.model.TransactionItem
import com.example.ui.theme.ToplandPurple
import com.example.ui.theme.ToplandPurpleContainer
import com.example.ui.theme.ToplandRed
import com.example.ui.theme.ToplandTextPrimary
import com.example.ui.theme.ToplandTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InvoiceDialog(
    transaction: SalesTransaction,
    items: List<TransactionItem>,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (transaction.taxInvoiceRequested) Icons.Default.Verified else Icons.Default.Receipt,
                            contentDescription = null,
                            tint = if (transaction.taxInvoiceRequested) ToplandPurple else ToplandRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (transaction.taxInvoiceRequested) "ใบกำกับภาษีเต็มรูปแบบ" else "ใบเสร็จรับเงินอย่างย่อ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ToplandTextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                // Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFFFCFCFD))
                        .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        // Store Details
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "บริษัท ท็อปแลนด์อาเขต จำกัด (มหาชน)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ToplandPurple,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "เลขประจำตัวผู้เสียภาษี: 0107563000124 (สำนักงานใหญ่)",
                                style = MaterialTheme.typography.bodySmall,
                                color = ToplandTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "64 ถนนราเมศวร์ ต.ในเมือง อ.เมือง จ.พิษณุโลก 65000",
                                style = MaterialTheme.typography.bodySmall,
                                color = ToplandTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Decorative receipt cut-out line
                            Text(
                                text = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                maxLines = 1
                            )
                        }
                    }

                    item {
                        // Invoice Metadata
                        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                        val dateStr = formatter.format(Date(transaction.timestamp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ReceiptRow(label = "เลขที่ใบเสร็จ:", value = transaction.transactionId)
                            if (transaction.taxInvoiceRequested && transaction.taxInvoiceNo != null) {
                                ReceiptRow(
                                    label = "เลขที่ใบกำกับภาษี:",
                                    value = transaction.taxInvoiceNo,
                                    isBold = true,
                                    valueColor = ToplandPurple
                                )
                            }
                            ReceiptRow(label = "วันที่/เวลา:", value = dateStr)
                            ReceiptRow(label = "วิธีการชำระเงิน:", value = transaction.paymentMethod)
                            ReceiptRow(label = "สถานะ:", value = "ชำระเงินสำเร็จ (PAID) ✅", valueColor = Color(0xFF2E7D32))
                        }
                    }

                    if (transaction.taxInvoiceRequested) {
                        item {
                            // Tax Buyer Info
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF3E8FF).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFFEADBFF), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ข้อมูลผู้เสียภาษี (ลูกค้า)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ToplandPurple
                                )
                                Divider(color = Color(0xFFEADBFF), modifier = Modifier.padding(vertical = 4.dp))
                                ReceiptRow(label = "นามผู้ซื้อ:", value = transaction.buyerName ?: "-")
                                ReceiptRow(label = "เลขประจำตัวผู้เสียภาษี:", value = transaction.buyerTaxId ?: "-")
                                ReceiptRow(label = "ที่อยู่ผู้เสียภาษี:", value = transaction.buyerAddress ?: "-")
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        // Items Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFEEEEEE))
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "รายการสินค้า", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f))
                            Text(text = "จำนวน", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.7f), textAlign = TextAlign.End)
                            Text(text = "ราคา/หน่วย", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                            Text(text = "รวม (บาท)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                    }

                    items(items) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.5f)) {
                                Text(
                                    text = item.productName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ToplandTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.isWholesaleApplied) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .background(ToplandPurpleContainer, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "ราคาส่ง 📦",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ToplandPurple
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(0.7f),
                                textAlign = TextAlign.End,
                                color = ToplandTextPrimary
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f", item.unitPrice),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(0.8f),
                                textAlign = TextAlign.End,
                                color = ToplandTextPrimary
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f", item.totalPrice),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End,
                                fontWeight = FontWeight.Bold,
                                color = ToplandTextPrimary
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        // Computations
                        val vatRate = 0.07
                        val finalPrice = transaction.finalPrice
                        val vatAmount = finalPrice * (vatRate / (1.0 + vatRate))
                        val beforeVat = finalPrice - vatAmount

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ReceiptRow(
                                label = "มูลค่าสินค้ารวมทั้งสิ้น (ก่อนหักส่วนลด):",
                                value = String.format(Locale.US, "%.2f บาท", transaction.totalPrice)
                            )
                            if (transaction.discountAmount > 0) {
                                ReceiptRow(
                                    label = "ส่วนลดราคาส่งรวม:",
                                    value = String.format(Locale.US, "-%.2f บาท", transaction.discountAmount),
                                    valueColor = ToplandRed
                                )
                            }
                            Divider(modifier = Modifier.padding(vertical = 4.dp))
                            ReceiptRow(
                                label = "ราคาสินค้ารวมสุทธิ (รวม VAT):",
                                value = String.format(Locale.US, "%.2f บาท", finalPrice),
                                isBold = true,
                                labelSize = 16,
                                valueSize = 18,
                                valueColor = ToplandPurple
                            )
                            ReceiptRow(
                                label = "มูลค่าแยกนอกฐานภาษี (ก่อน VAT):",
                                value = String.format(Locale.US, "%.2f บาท", beforeVat)
                            )
                            ReceiptRow(
                                label = "ภาษีมูลค่าเพิ่ม VAT 7% (รวมแล้ว):",
                                value = String.format(Locale.US, "%.2f บาท", vatAmount)
                            )
                        }
                    }

                    if (transaction.memberPhone != null) {
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ToplandPurpleContainer.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .border(1.dp, ToplandPurpleContainer, RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "สมาชิก เอ ที พอยต์ (A T POINT)",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ToplandPurple
                                    )
                                    Icon(
                                        imageVector = Icons.Default.QrCode2,
                                        contentDescription = null,
                                        tint = ToplandPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                ReceiptRow(label = "เบอร์โทรศัพท์สมาชิก:", value = transaction.memberPhone)
                                ReceiptRow(
                                    label = "คะแนนสะสมที่ได้รับจากบิลนี้:",
                                    value = "+${transaction.pointsEarned} แต้ม",
                                    valueColor = Color(0xFF2E7D32),
                                    isBold = true
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🙏 ขอบพระคุณที่ใช้บริการ ท็อปแลนด์อาเขต 🙏",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ToplandPurple
                            )
                            Text(
                                text = "สอบถามข้อมูล โทร. 055-242222 หรือ LINE @atpoint",
                                style = MaterialTheme.typography.bodySmall,
                                color = ToplandTextSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "ปิดหน้าต่าง")
                    }
                    Button(
                        onClick = { /* Print action simulation */ },
                        colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Print, contentDescription = "Print")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "พิมพ์เอกสาร")
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    labelSize: Int = 13,
    valueSize: Int = 13,
    valueColor: Color = ToplandTextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = labelSize.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = ToplandTextSecondary,
            modifier = Modifier.weight(1.2f)
        )
        Text(
            text = value,
            fontSize = valueSize.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.8f)
        )
    }
}
