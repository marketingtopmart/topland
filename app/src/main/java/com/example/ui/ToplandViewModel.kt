package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.model.Product
import com.example.data.model.Member
import com.example.data.model.SalesTransaction
import com.example.data.model.TransactionItem
import com.example.data.repository.ToplandRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class Screen {
    POS,
    CART,
    WAREHOUSE,
    DASHBOARD,
    MEMBER
}

class ToplandViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application.applicationContext,
            AppDatabase::class.java,
            "topland_arcade_db"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository: ToplandRepository by lazy {
        ToplandRepository(
            database.productDao(),
            database.memberDao(),
            database.transactionDao()
        )
    }

    // UI State variables
    val products = MutableStateFlow<List<Product>>(emptyList())
    val members = MutableStateFlow<List<Member>>(emptyList())
    val transactions = MutableStateFlow<List<SalesTransaction>>(emptyList())
    val transactionItems = MutableStateFlow<List<TransactionItem>>(emptyList())

    // Active Navigation Screen
    private val _activeScreen = MutableStateFlow(Screen.POS)
    val activeScreen: StateFlow<Screen> = _activeScreen.asStateFlow()

    // POS Cart State: maps Product to Quantity
    private val _cart = MutableStateFlow<Map<Product, Int>>(emptyMap())
    val cart: StateFlow<Map<Product, Int>> = _cart.asStateFlow()

    // POS Checkout variables
    private val _selectedMember = MutableStateFlow<Member?>(null)
    val selectedMember: StateFlow<Member?> = _selectedMember.asStateFlow()

    private val _paymentMethod = MutableStateFlow("PromptPay QR 📱") // PromptPay QR, Cash, Credit Card
    val paymentMethod: StateFlow<String> = _paymentMethod.asStateFlow()

    private val _isTaxInvoiceRequested = MutableStateFlow(false)
    val isTaxInvoiceRequested: StateFlow<Boolean> = _isTaxInvoiceRequested.asStateFlow()

    val taxInvoiceName = MutableStateFlow("")
    val taxInvoiceTaxId = MutableStateFlow("")
    val taxInvoiceAddress = MutableStateFlow("")

    // Product scan/search state
    val searchQuery = MutableStateFlow("")
    val barcodeQuery = MutableStateFlow("")

    // Selected historic transaction for invoice detail view
    private val _selectedTransactionForInvoice = MutableStateFlow<SalesTransaction?>(null)
    val selectedTransactionForInvoice: StateFlow<SalesTransaction?> = _selectedTransactionForInvoice.asStateFlow()

    private val _itemsForSelectedTransaction = MutableStateFlow<List<TransactionItem>>(emptyList())
    val itemsForSelectedTransaction: StateFlow<List<TransactionItem>> = _itemsForSelectedTransaction.asStateFlow()

    // Notification messages
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    // Dynamic POS Calculations
    val cartSummary = _cart.map { currentCart ->
        var total = 0.0
        var savings = 0.0
        var totalQty = 0

        currentCart.forEach { (product, quantity) ->
            totalQty += quantity
            val isWholesale = quantity >= product.wholesaleThreshold
            val retailCost = product.priceRetail * quantity
            val wholesaleCost = product.priceWholesale * quantity

            if (isWholesale) {
                total += wholesaleCost
                savings += (retailCost - wholesaleCost)
            } else {
                total += retailCost
            }
        }

        // Earn 1 point per 20 THB spent
        val pointsEarned = (total / 20.0).toInt()

        CartSummary(
            totalPrice = total + savings,
            discountAmount = savings,
            finalPrice = total,
            totalQuantity = totalQty,
            pointsEarned = pointsEarned
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CartSummary(0.0, 0.0, 0.0, 0, 0)
    )

    init {
        // Collect from database flows
        viewModelScope.launch {
            repository.prepopulateDatabaseIfEmpty()

            repository.allProducts.collect { products.value = it }
        }
        viewModelScope.launch {
            repository.allMembers.collect { members.value = it }
        }
        viewModelScope.launch {
            repository.allTransactions.collect { transactions.value = it }
        }
        viewModelScope.launch {
            repository.allTransactionItems.collect { transactionItems.value = it }
        }
    }

    fun setScreen(screen: Screen) {
        _activeScreen.value = screen
    }

    // POS Operations
    fun addToCart(product: Product, quantity: Int = 1) {
        val currentCart = _cart.value.toMutableMap()
        // Check if item exists matching the ID (use find to get existing key correctly to avoid reference mismatch issues)
        val existingKey = currentCart.keys.find { it.id == product.id }
        if (existingKey != null) {
            val currentQty = currentCart[existingKey] ?: 0
            val requestedQty = currentQty + quantity
            if (requestedQty <= product.stockQuantity) {
                currentCart[existingKey] = requestedQty
                _cart.value = currentCart
                showToast("เพิ่ม ${product.name} ในตะกร้า")
            } else {
                showToast("สินค้าชิ้นนี้มีในคลังไม่เพียงพอ (คงเหลือ ${product.stockQuantity})")
            }
        } else {
            if (quantity <= product.stockQuantity) {
                currentCart[product] = quantity
                _cart.value = currentCart
                showToast("เพิ่ม ${product.name} ในตะกร้า")
            } else {
                showToast("สินค้าชิ้นนี้มีในคลังไม่เพียงพอ (คงเหลือ ${product.stockQuantity})")
            }
        }
    }

    fun updateCartQuantity(product: Product, quantity: Int) {
        val currentCart = _cart.value.toMutableMap()
        val existingKey = currentCart.keys.find { it.id == product.id } ?: product
        if (quantity <= 0) {
            currentCart.remove(existingKey)
            showToast("ลบ ${product.name} ออกจากตะกร้า")
        } else if (quantity <= product.stockQuantity) {
            currentCart[existingKey] = quantity
        } else {
            currentCart[existingKey] = product.stockQuantity
            showToast("สินค้าคงเหลือสูงสุด ${product.stockQuantity} ชิ้น")
        }
        _cart.value = currentCart
    }

    fun removeFromCart(product: Product) {
        val currentCart = _cart.value.toMutableMap()
        val existingKey = currentCart.keys.find { it.id == product.id }
        if (existingKey != null) {
            currentCart.remove(existingKey)
            _cart.value = currentCart
            showToast("ลบ ${product.name} ออกจากตะกร้า")
        }
    }

    fun clearCart() {
        _cart.value = emptyMap()
        _selectedMember.value = null
        _isTaxInvoiceRequested.value = false
        taxInvoiceName.value = ""
        taxInvoiceTaxId.value = ""
        taxInvoiceAddress.value = ""
    }

    fun selectMember(member: Member?) {
        _selectedMember.value = member
        if (member != null) {
            showToast("เชื่อมโยงสมาชิก: ${member.name} (เอ ที พอยต์: ${member.points} คะแนน)")
            // Auto fill tax invoice if info seems complete
            if (_isTaxInvoiceRequested.value && taxInvoiceName.value.isEmpty()) {
                taxInvoiceName.value = member.name
            }
        } else {
            showToast("ยกเลิกการใช้รหัสสมาชิก")
        }
    }

    fun setPaymentMethod(method: String) {
        _paymentMethod.value = method
    }

    fun toggleTaxInvoice(requested: Boolean) {
        _isTaxInvoiceRequested.value = requested
        if (requested && _selectedMember.value != null && taxInvoiceName.value.isEmpty()) {
            taxInvoiceName.value = _selectedMember.value!!.name
        }
    }

    // Scan mock barcode input
    fun handleBarcodeScan() {
        val barcode = barcodeQuery.value.trim()
        if (barcode.isNotEmpty()) {
            viewModelScope.launch {
                val matched = repository.getProductByBarcode(barcode)
                if (matched != null) {
                    if (matched.stockQuantity > 0) {
                        addToCart(matched, 1)
                        barcodeQuery.value = ""
                    } else {
                        showToast("ขออภัย สินค้า '${matched.name}' หมดคลัง!")
                    }
                } else {
                    showToast("ไม่พบสินค้าบาร์โค้ด: $barcode")
                }
            }
        }
    }

    // Submit transaction
    fun checkout() {
        val currentCart = _cart.value
        if (currentCart.isEmpty()) {
            showToast("ตะกร้าสินค้าว่างเปล่า!")
            return
        }

        viewModelScope.launch {
            val summary = cartSummary.value
            val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
            val timeStr = SimpleDateFormat("HHmmss", Locale.getDefault()).format(Date())
            val transactionId = "TX-$dateStr-$timeStr"
            val taxInvoiceNo = if (_isTaxInvoiceRequested.value) "TAX-$dateStr-$timeStr" else null

            val cartItemsList = currentCart.map { Pair(it.key, it.value) }

            val completedTx = repository.completeTransaction(
                transactionId = transactionId,
                totalPrice = summary.totalPrice,
                discountAmount = summary.discountAmount,
                finalPrice = summary.finalPrice,
                paymentMethod = _paymentMethod.value,
                memberPhone = _selectedMember.value?.phone,
                pointsEarned = summary.pointsEarned,
                taxInvoiceRequested = _isTaxInvoiceRequested.value,
                taxInvoiceNo = taxInvoiceNo,
                buyerTaxId = if (_isTaxInvoiceRequested.value) taxInvoiceTaxId.value else null,
                buyerName = if (_isTaxInvoiceRequested.value) taxInvoiceName.value else null,
                buyerAddress = if (_isTaxInvoiceRequested.value) taxInvoiceAddress.value else null,
                cartItems = cartItemsList
            )

            // Select this invoice immediately so they can view details
            viewInvoiceDetails(completedTx)
            clearCart()
            showToast("ชำระเงินสำเร็จแล้ว! พิมพ์ใบเสร็จ/ใบกำกับภาษีเรียบร้อย")
        }
    }

    // View specific historic invoice details
    fun viewInvoiceDetails(transaction: SalesTransaction?) {
        _selectedTransactionForInvoice.value = transaction
        if (transaction != null) {
            viewModelScope.launch {
                val items = repository.getTransactionItems(transaction.transactionId)
                _itemsForSelectedTransaction.value = items
            }
        } else {
            _itemsForSelectedTransaction.value = emptyList()
        }
    }

    // Member management
    fun registerMember(name: String, phone: String, isLineConnected: Boolean) {
        if (name.trim().isEmpty() || phone.trim().isEmpty()) {
            showToast("กรุณากรอกข้อมูลให้ครบถ้วน")
            return
        }
        viewModelScope.launch {
            val existing = repository.getMemberByPhone(phone)
            if (existing != null) {
                showToast("เบอร์โทรศัพท์นี้ลงทะเบียนแล้ว!")
                return@launch
            }

            val newMember = Member(
                name = name.trim(),
                phone = phone.trim(),
                points = 100, // Welcome points
                tier = "Bronze 🥉",
                isLineConnected = isLineConnected
            )
            repository.insertMember(newMember)
            showToast("ลงทะเบียนสมาชิกสำเร็จ (รับคะแนนต้อนรับ 100 คะแนน!)")
        }
    }

    // Product Warehouse Operations
    fun saveProduct(
        id: Int = 0,
        barcode: String,
        name: String,
        priceRetail: Double,
        priceWholesale: Double,
        wholesaleThreshold: Int,
        stockQuantity: Int,
        category: String
    ) {
        if (name.trim().isEmpty() || barcode.trim().isEmpty()) {
            showToast("กรุณาระบุชื่อสินค้าและบาร์โค้ด")
            return
        }

        viewModelScope.launch {
            val product = Product(
                id = id,
                barcode = barcode.trim(),
                name = name.trim(),
                priceRetail = priceRetail,
                priceWholesale = priceWholesale,
                wholesaleThreshold = wholesaleThreshold,
                stockQuantity = stockQuantity,
                category = category
            )
            repository.insertProduct(product)
            showToast(if (id == 0) "เพิ่มสินค้าสำเร็จ" else "แก้ไขข้อมูลสินค้าสำเร็จ")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            showToast("ลบสินค้า '${product.name}' แล้ว")
        }
    }

    private fun showToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.emit(msg)
        }
    }
}

data class CartSummary(
    val totalPrice: Double,
    val discountAmount: Double,
    val finalPrice: Double,
    val totalQuantity: Int,
    val pointsEarned: Int
)
