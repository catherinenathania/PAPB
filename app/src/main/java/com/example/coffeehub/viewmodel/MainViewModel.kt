package com.example.coffeehub.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeehub.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val roomDb = AppDatabase.getDatabase(application)
    private val receiptDao = roomDb.receiptDao()

    // State User
    var userRole by mutableStateOf("user")
    var currentUserEmail by mutableStateOf("")

    // Data State
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products = _products.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart = _cart.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders = _orders.asStateFlow()

    // Data dari Room
    val localReceipts = receiptDao.getAllReceipts()

    init {
        loadDummyProducts()
    }

    // --- LOGIC AUTH ---
    fun login(email: String, pass: String, onResult: (Boolean) -> Unit) {
        // Cek Admin Hardcode
        if (email == "admin" && pass == "123") {
            userRole = "admin"
            currentUserEmail = "admin"
            onResult(true)
            return
        }

        // Cek User Biasa (Firebase)
        if (email.isNotEmpty() && pass.isNotEmpty()) {
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener {
                    currentUserEmail = email
                    userRole = "user"
                    onResult(true)
                }
                .addOnFailureListener { onResult(false) }
        } else {
            onResult(false)
        }
    }

    fun register(email: String, pass: String, onResult: (Boolean) -> Unit) {
        if (email.isNotEmpty() && pass.isNotEmpty()) {
            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { onResult(true) }
                .addOnFailureListener { onResult(false) }
        }
    }

    fun logout() {
        auth.signOut()
        _cart.value = emptyList()
        userRole = "user"
    }

    // --- LOGIC USER ---
    fun addToCart(product: Product) {
        val currentCart = _cart.value.toMutableList()
        val existing = currentCart.find { it.product.id == product.id }
        if (existing != null) {
            existing.qty += 1
        } else {
            currentCart.add(CartItem(product, 1))
        }
        _cart.value = currentCart
    }

    fun checkout(shopName: String) {
        val currentItems = _cart.value
        if (currentItems.isEmpty()) return

        val total = currentItems.sumOf { it.product.price * it.qty }
        val dateNow = System.currentTimeMillis()

        // Simpan ke Memory (Untuk demo UI segera update)
        val newOrder = Order(
            id = "ORD-${dateNow}",
            userId = auth.currentUser?.uid ?: "guest",
            items = currentItems,
            totalPrice = total,
            shopName = shopName,
            status = "Sedang Diproses"
        )
        val currentOrders = _orders.value.toMutableList()
        currentOrders.add(0, newOrder)
        _orders.value = currentOrders

        // Simpan ke ROOM (Offline Struk)
        viewModelScope.launch {
            val receipt = ReceiptEntity(
                shopName = shopName,
                totalPrice = total,
                date = dateNow,
                itemsJson = Gson().toJson(currentItems)
            )
            receiptDao.insertReceipt(receipt)
        }

        _cart.value = emptyList()
    }

    // UPDATE: Simpan Bitmap ke Model
    fun submitReview(orderId: String, rating: Int, text: String, bitmap: Bitmap?) {
        val updatedOrders = _orders.value.map { order ->
            if (order.id == orderId) {
                order.copy(review = Review(rating, text, hasImage = bitmap != null, image = bitmap))
            } else order
        }
        _orders.value = updatedOrders
    }

    fun getShopReviews(shopName: String): List<Review> {
        return _orders.value
            .filter { it.shopName == shopName && it.review != null }
            .map { it.review!! }
    }

    // --- LOGIC ADMIN ---
    fun addProduct(name: String, price: Int) {
        val newProduct = Product(
            id = System.currentTimeMillis().toString(),
            name = name,
            price = price,
            description = "Menu baru spesial",
            imageUrl = "☕"
        )
        _products.value += newProduct
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        val updatedOrders = _orders.value.map { order ->
            if (order.id == orderId) order.copy(status = newStatus) else order
        }
        _orders.value = updatedOrders
    }

    private fun loadDummyProducts() {
        _products.value = listOf(
            Product("1", "Kopi Susu Gula Aren", 18000, "Manis alami", "☕"),
            Product("2", "Americano", 15000, "Pahit nikmat", "🥤"),
            Product("3", "Latte Art", 22000, "Lembut creamy", "🥛")
        )
    }
}