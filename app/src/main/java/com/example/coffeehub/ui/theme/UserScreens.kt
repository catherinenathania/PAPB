package com.example.coffeehub.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coffeehub.model.Product
import com.example.coffeehub.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserHomeScreen(
    viewModel: MainViewModel,
    onShopClick: () -> Unit,
    onLogout: () -> Unit
) {
    // State GPS Mock
    var locationText by remember { mutableStateOf("Mendeteksi lokasi...") }
    var isLocating by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000)
        locationText = "Jl. Soekarno Hatta No. 9, Malang"
        isLocating = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Lokasi Kamu", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if(isLocating) "Loading..." else "Malang, ID", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            if (isLocating) {
                                Spacer(modifier = Modifier.width(8.dp))
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(12.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E88E5)),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        }
    ) { p ->
        Column(modifier = Modifier.padding(p).padding(16.dp)) {
            // Search Bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF5F5F5),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Icon(Icons.Default.Search, null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mau ngopi apa?", color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Rekomendasi Toko", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            // Kartu Toko
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onShopClick() },
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(64.dp), shape = RoundedCornerShape(12.dp), color = Color(0xFFE3F2FD)) {
                        Box(contentAlignment = Alignment.Center) { Text("☕", fontSize = 32.sp) }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Kopi Senja", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                            Text(" 4.8 ", fontWeight = FontWeight.Bold)
                            Text("• 0.5 km", color = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopDetailScreen(
    viewModel: MainViewModel,
    onBackClick: () -> Unit,
    onCheckoutClick: () -> Unit
) {
    val products by viewModel.products.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val allOrders by viewModel.orders.collectAsState()
    val reviews = remember(allOrders) { viewModel.getShopReviews("Kopi Senja") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kopi Senja", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E88E5))
            )
        },
        floatingActionButton = {
            if (cart.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.checkout("Kopi Senja")
                        onCheckoutClick()
                    },
                    containerColor = Color(0xFF1E88E5),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.ShoppingCart, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bayar • Rp ${cart.sumOf { it.product.price * it.qty }}")
                }
            }
        }
    ) { p ->
        LazyColumn(contentPadding = p) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daftar Menu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            items(products) { product ->
                ProductItem(product) { viewModel.addToCart(product) }
            }

            item {
                Divider(modifier = Modifier.padding(vertical = 16.dp), thickness = 8.dp, color = Color(0xFFF5F5F5))
            }

            // SECTION ULASAN
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ulasan Pembeli (${reviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (reviews.isEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Belum ada ulasan.", color = Color.Gray)
                    }
                }
            }

            items(reviews) { review ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFEEEEEE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.Gray)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(review.rating) {
                                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                                }
                                repeat(5 - review.rating) {
                                    Icon(Icons.Default.Star, null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            if (review.text.isNotEmpty()) {
                                Text(review.text, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // MENAMPILKAN GAMBAR ULASAN (JIKA ADA)
                            if (review.image != null) {
                                Image(
                                    bitmap = review.image!!.asImageBitmap(),
                                    contentDescription = "Foto Ulasan",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.LightGray)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun ProductItem(product: Product, onAdd: () -> Unit) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(product.imageUrl, fontSize = 32.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold)
                Text(product.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("Rp ${product.price}", color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold)
            }
            FilledIconButton(onClick = onAdd, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFE3F2FD))) {
                Icon(Icons.Default.Add, null, tint = Color(0xFF1E88E5))
            }
        }
    }
}