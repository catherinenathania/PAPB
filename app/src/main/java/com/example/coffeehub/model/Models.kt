package com.example.coffeehub.model

import android.graphics.Bitmap

// Data Toko
data class CoffeeShop(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val rating: Double = 0.0,
    val distance: String = "0.0 km"
)

// Data Produk/Menu
data class Product(
    val id: String = "",
    val name: String = "",
    val price: Int = 0,
    val description: String = "",
    val imageUrl: String = ""
)

// Item Keranjang
data class CartItem(
    val product: Product,
    var qty: Int
)

// Data Pesanan
data class Order(
    val id: String = "",
    val userId: String = "",
    val items: List<CartItem> = emptyList(),
    val totalPrice: Int = 0,
    val status: String = "Sedang Diproses", // "Sedang Diproses", "Dalam Pengantaran", "Selesai"
    val shopName: String = "",
    val review: Review? = null,
    val date: Long = System.currentTimeMillis()
)

// Data Ulasan (UPDATE: Ditambahkan field image)
data class Review(
    val rating: Int = 0,
    val text: String = "",
    val hasImage: Boolean = false,
    val image: Bitmap? = null // Menyimpan gambar asli di memori
)