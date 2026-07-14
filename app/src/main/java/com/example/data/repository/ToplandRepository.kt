package com.example.data.repository

import com.example.data.local.ProductDao
import com.example.data.local.MemberDao
import com.example.data.local.TransactionDao
import com.example.data.model.Product
import com.example.data.model.Member
import com.example.data.model.SalesTransaction
import com.example.data.model.TransactionItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class ToplandRepository(
    private val productDao: ProductDao,
    private val memberDao: MemberDao,
    private val transactionDao: TransactionDao
) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()
    val allTransactions: Flow<List<SalesTransaction>> = transactionDao.getAllTransactions()
    val allTransactionItems: Flow<List<TransactionItem>> = transactionDao.getAllTransactionItems()

    suspend fun getProductById(id: Int): Product? = productDao.getProductById(id)
    suspend fun getProductByBarcode(barcode: String): Product? = productDao.getProductByBarcode(barcode)
    suspend fun insertProduct(product: Product) = productDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)

    suspend fun getMemberByPhone(phone: String): Member? = memberDao.getMemberByPhone(phone)
    suspend fun insertMember(member: Member) = memberDao.insertMember(member)
    suspend fun updateMember(member: Member) = memberDao.updateMember(member)
    suspend fun deleteMember(member: Member) = memberDao.deleteMember(member)

    // Complete transaction with auto stock reduction and loyalty points updating
    suspend fun completeTransaction(
        transactionId: String,
        totalPrice: Double,
        discountAmount: Double,
        finalPrice: Double,
        paymentMethod: String,
        memberPhone: String?,
        pointsEarned: Int,
        taxInvoiceRequested: Boolean,
        taxInvoiceNo: String?,
        buyerTaxId: String?,
        buyerName: String?,
        buyerAddress: String?,
        cartItems: List<Pair<Product, Int>> // Product and purchase quantity
    ): SalesTransaction {
        // Create SalesTransaction model
        val transaction = SalesTransaction(
            transactionId = transactionId,
            timestamp = System.currentTimeMillis(),
            totalPrice = totalPrice,
            discountAmount = discountAmount,
            finalPrice = finalPrice,
            paymentMethod = paymentMethod,
            memberPhone = memberPhone,
            pointsEarned = pointsEarned,
            taxInvoiceRequested = taxInvoiceRequested,
            taxInvoiceNo = taxInvoiceNo,
            buyerTaxId = buyerTaxId,
            buyerName = buyerName,
            buyerAddress = buyerAddress
        )

        // Insert Transaction Info
        transactionDao.insertTransaction(transaction)

        // Convert cart items to TransactionItems and update stock
        val transactionItems = cartItems.map { (product, quantity) ->
            // Update stock quantity
            val newStock = (product.stockQuantity - quantity).coerceAtLeast(0)
            productDao.updateStock(product.id, newStock)

            // Determine if wholesale applied
            val wholesaleApplied = quantity >= product.wholesaleThreshold
            val unitPrice = if (wholesaleApplied) product.priceWholesale else product.priceRetail

            TransactionItem(
                transactionId = transactionId,
                productId = product.id,
                productName = product.name,
                quantity = quantity,
                unitPrice = unitPrice,
                totalPrice = unitPrice * quantity,
                isWholesaleApplied = wholesaleApplied
            )
        }

        // Insert Transaction Items
        transactionDao.insertTransactionItems(transactionItems)

        // Update A T POINT loyalty program points for members
        if (memberPhone != null && pointsEarned > 0) {
            memberDao.addPointsToMember(memberPhone, pointsEarned)
            // Update Member level/tier if threshold crossed
            val member = memberDao.getMemberByPhone(memberPhone)
            if (member != null) {
                val currentPoints = member.points + pointsEarned
                val newTier = when {
                    currentPoints >= 5000 -> "Platinum 👑"
                    currentPoints >= 2000 -> "Gold 🏆"
                    currentPoints >= 800 -> "Silver 🥈"
                    else -> "Bronze 🥉"
                }
                if (newTier != member.tier) {
                    memberDao.updateMember(member.copy(points = currentPoints, tier = newTier))
                }
            }
        }

        return transaction
    }

    suspend fun getTransactionItems(transactionId: String): List<TransactionItem> {
        return transactionDao.getItemsForTransaction(transactionId)
    }

    // Populate initial items if database is blank
    suspend fun prepopulateDatabaseIfEmpty() {
        val products = productDao.getAllProducts().first()
        if (products.isEmpty()) {
            val initialProducts = listOf(
                Product(
                    barcode = "8850029011111",
                    name = "โคคา-โคล่า รสออริจินัล (แพ็ค 12 กระป๋อง)",
                    priceRetail = 180.0,
                    priceWholesale = 150.0,
                    wholesaleThreshold = 5,
                    stockQuantity = 45,
                    category = "เครื่องดื่ม (Beverage)"
                ),
                Product(
                    barcode = "8850999012345",
                    name = "น้ำดื่มตราสิงห์ 600ml (แพ็ค 12 ขวด)",
                    priceRetail = 120.0,
                    priceWholesale = 100.0,
                    wholesaleThreshold = 8,
                    stockQuantity = 60,
                    category = "เครื่องดื่ม (Beverage)"
                ),
                Product(
                    barcode = "8851012110123",
                    name = "บะหมี่กึ่งสำเร็จรูป มาม่า รสหมูสับ (กล่อง 30 ซอง)",
                    priceRetail = 180.0,
                    priceWholesale = 165.0,
                    wholesaleThreshold = 3,
                    stockQuantity = 25,
                    category = "อาหารแห้ง (Food)"
                ),
                Product(
                    barcode = "8852001110001",
                    name = "ข้าวหอมมะลิแท้ 100% ไดโนเสาร์ (ถุง 5 กก.)",
                    priceRetail = 245.0,
                    priceWholesale = 220.0,
                    wholesaleThreshold = 5,
                    stockQuantity = 35,
                    category = "ข้าวและแป้ง (Grain)"
                ),
                Product(
                    barcode = "8850388112233",
                    name = "กระดาษทิชชู่ ม้วนใหญ่ ดับเบิ้ลเอ (แพ็ค 24 ม้วน)",
                    priceRetail = 160.0,
                    priceWholesale = 140.0,
                    wholesaleThreshold = 4,
                    stockQuantity = 20,
                    category = "ของใช้ในบ้าน (Household)"
                ),
                Product(
                    barcode = "8850123456789",
                    name = "โออิชิ กรีนที รสต้นตำรับ 350ml (ยกลัง 24 ขวด)",
                    priceRetail = 380.0,
                    priceWholesale = 340.0,
                    wholesaleThreshold = 2,
                    stockQuantity = 15,
                    category = "เครื่องดื่ม (Beverage)"
                ),
                Product(
                    barcode = "8852233445566",
                    name = "นมสดหนองโพ รสจืด 225ml (กล่องสี่เหลี่ยม แพ็ค 36 กล่อง)",
                    priceRetail = 410.0,
                    priceWholesale = 385.0,
                    wholesaleThreshold = 3,
                    stockQuantity = 18,
                    category = "เครื่องดื่ม (Beverage)"
                ),
                Product(
                    barcode = "8853344556677",
                    name = "ปลากระป๋องสามแม่ครัว (ยกลัง 50 กระป๋อง)",
                    priceRetail = 950.0,
                    priceWholesale = 880.0,
                    wholesaleThreshold = 2,
                    stockQuantity = 12,
                    category = "อาหารแห้ง (Food)"
                )
            )
            for (p in initialProducts) {
                productDao.insertProduct(p)
            }
        }

        val members = memberDao.getAllMembers().first()
        if (members.isEmpty()) {
            val initialMembers = listOf(
                Member(
                    name = "คุณวิชัย รักดี (LINE: A T POINT)",
                    phone = "0812345678",
                    points = 1250,
                    tier = "Gold 🏆",
                    isLineConnected = true
                ),
                Member(
                    name = "คุณสมพงษ์ แก้วดี (LINE: A T POINT)",
                    phone = "0898765432",
                    points = 450,
                    tier = "Bronze 🥉",
                    isLineConnected = true
                ),
                Member(
                    name = "หจก. ท็อปแลนด์การค้า (ขายส่ง)",
                    phone = "055999888",
                    points = 6200,
                    tier = "Platinum 👑",
                    isLineConnected = false
                ),
                Member(
                    name = "คุณนารี สวยงาม (LINE: A T POINT)",
                    phone = "0855554444",
                    points = 950,
                    tier = "Silver 🥈",
                    isLineConnected = true
                )
            )
            for (m in initialMembers) {
                memberDao.insertMember(m)
            }
        }
    }
}
