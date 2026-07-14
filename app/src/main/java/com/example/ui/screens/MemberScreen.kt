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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.ToplandViewModel
import com.example.ui.theme.*

@Composable
fun MemberScreen(viewModel: ToplandViewModel) {
    val members by viewModel.members.collectAsState()
    var searchPhone by remember { mutableStateOf("") }
    var showRegisterDialog by remember { mutableStateOf(false) }

    // Filter members based on search
    val filteredMembers = remember(members, searchPhone) {
        if (searchPhone.trim().isEmpty()) {
            members
        } else {
            members.filter { it.phone.contains(searchPhone.trim()) || it.name.contains(searchPhone, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Loyalty Brand banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ToplandPurple, ToplandRed)
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "เอ ที พอยต์ (A T POINT)",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "สะสมคะแนนจากไลน์ @atpoint สำหรับท็อปแลนด์อาเขต",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(
                    imageVector = Icons.Default.CardMembership,
                    contentDescription = null,
                    tint = ToplandGold,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        // Search & Register Action bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchPhone,
                onValueChange = { searchPhone = it },
                label = { Text("ค้นหาเบอร์โทร / ชื่อสมาชิก") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_member_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ToplandPurple,
                    focusedLabelColor = ToplandPurple
                )
            )

            Button(
                onClick = { showRegisterDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple),
                modifier = Modifier
                    .height(56.dp)
                    .testTag("register_member_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("สมัครสมาชิก")
            }
        }

        // Members List / Cards
        if (filteredMembers.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "ไม่พบรายชื่อสมาชิก",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ToplandTextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredMembers) { member ->
                    MemberLoyaltyCard(member = member)
                }
            }
        }
    }

    if (showRegisterDialog) {
        RegisterMemberDialog(
            onDismiss = { showRegisterDialog = false },
            onRegister = { name, phone, line ->
                viewModel.registerMember(name, phone, line)
                showRegisterDialog = false
            }
        )
    }
}

@Composable
fun MemberLoyaltyCard(member: Member) {
    val tierColor = when {
        member.tier.contains("Platinum") -> Brush.horizontalGradient(listOf(Color(0xFF240046), Color(0xFF5A189A)))
        member.tier.contains("Gold") -> Brush.horizontalGradient(listOf(Color(0xFFD00000), ToplandGoldDark))
        member.tier.contains("Silver") -> Brush.horizontalGradient(listOf(Color(0xFF708238), Color(0xFFAACC00)))
        else -> Brush.horizontalGradient(listOf(ToplandPurple, ToplandPurpleLight))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .background(tierColor)
                .padding(16.dp)
        ) {
            // Card Top
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "A T POINT LOYALTY CARD",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = member.name,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "เบอร์โทร: ${member.phone}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = member.tier,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card Bottom with barcode design and point balance
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Barcode custom drawing
                Column(
                    modifier = Modifier.weight(1.3f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BarcodeCanvas(
                        barcodeData = member.phone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(35.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "AT-${member.phone}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Points status
                Column(
                    modifier = Modifier.weight(0.7f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "คะแนนสะสมคงเหลือ",
                        fontSize = 9.sp,
                        color = ToplandTextSecondary
                    )
                    Text(
                        text = "${member.points}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = ToplandPurple
                    )
                    Text(
                        text = "แต้มเอที",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = ToplandRed
                    )
                }
            }

            // LINE integration status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Message,
                        contentDescription = null,
                        tint = if (member.isLineConnected) Color(0xFF06C755) else Color.LightGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (member.isLineConnected) "เชื่อมต่อ LINE @atpoint สำเร็จ" else "ไม่ได้เชื่อมต่อ LINE",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
                if (member.isLineConnected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF06C755),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BarcodeCanvas(barcodeData: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val lineCount = 40
        val spacePerLine = width / lineCount

        // Generate barcode lines with varying width based on hash values of data
        val dataHash = barcodeData.hashCode().toString()
        for (i in 0 until lineCount) {
            val charIndex = i % dataHash.length
            val charVal = dataHash[charIndex].digitToIntOrNull() ?: 3
            val isLine = (i * charVal) % 3 != 0

            if (isLine) {
                val strokeWidth = if (charVal % 2 == 0) 3.5f else 1.5f
                val startX = i * spacePerLine
                drawLine(
                    color = Color.Black,
                    start = Offset(startX, 0f),
                    end = Offset(startX, height),
                    strokeWidth = strokeWidth
                )
            }
        }
    }
}

@Composable
fun RegisterMemberDialog(
    onDismiss: () -> Unit,
    onRegister: (String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var connectLine by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.CardMembership, contentDescription = null, tint = ToplandPurple)
                Spacer(modifier = Modifier.width(8.dp))
                Text("สมัครสมาชิกเอที พอยต์")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "รับสิทธิพิเศษสะสมแต้มและส่วนลดราคาส่ง ท็อปแลนด์อาเขต ทันทีหลังสมัคร!",
                    fontSize = 12.sp,
                    color = ToplandTextSecondary
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ชื่อ-นามสกุล") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("เบอร์โทรศัพท์ (สิบหลัก)") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { connectLine = !connectLine }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = connectLine,
                        onCheckedChange = { connectLine = it },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF06C755))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("ผูกบัญชีสะสมแต้มผ่าน LINE A T POINT", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("เพื่อแจ้งเตือนแต้มสะสมและรับคูปองส่วนลดแบบ CJ / 7-11", fontSize = 11.sp, color = ToplandTextSecondary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onRegister(name, phone, connectLine) },
                colors = ButtonDefaults.buttonColors(containerColor = ToplandPurple)
            ) {
                Text("ลงทะเบียนสมาชิก")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        }
    )
}
