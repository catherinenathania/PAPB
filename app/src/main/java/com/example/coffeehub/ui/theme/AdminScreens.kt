package com.example.coffeehub.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coffeehub.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: MainViewModel, onLogout: () -> Unit) {
    val orders by viewModel.orders.collectAsState()
    var newMenuName by remember { mutableStateOf("") }
    var newMenuPrice by remember { mutableStateOf("") }

    // Warna Tema Biru Konsisten
    val BluePrimary = Color(0xFF1E88E5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BluePrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, "Logout")
                    }
                }
            )
        }
    ) { p ->
        LazyColumn(contentPadding = p, modifier = Modifier.padding(16.dp)) {
            // CARD 1: FORM TAMBAH MENU
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Tambah Menu Baru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BluePrimary)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row {
                            OutlinedTextField(
                                value = newMenuName,
                                onValueChange = { newMenuName = it },
                                label = { Text("Nama Menu") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedTextField(
                                value = newMenuPrice,
                                onValueChange = { newMenuPrice = it },
                                label = { Text("Harga") },
                                modifier = Modifier.width(120.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.addProduct(newMenuName, newMenuPrice.toIntOrNull() ?: 0)
                                newMenuName = ""
                                newMenuPrice = ""
                            },
                            modifier = Modifier.fillMaxWidth().padding(top=16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Simpan Menu")
                        }
                    }
                }
            }

            // HEADER PESANAN
            item {
                Text("Pesanan Masuk", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // LIST PESANAN
            items(orders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text("Order #${order.id.takeLast(4)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("${order.items.size} Item • Rp ${order.totalPrice}", color = Color.Gray, fontSize = 14.sp)
                            }

                            // Status Badge
                            Surface(
                                color = if(order.status == "Selesai") Color(0xFFE8F5E9) else BluePrimary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    order.status,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = if(order.status == "Selesai") Color(0xFF2E7D32) else BluePrimary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF5F5F5))

                        // Tombol Aksi Admin
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            if (order.status == "Sedang Diproses") {
                                Button(
                                    onClick = { viewModel.updateOrderStatus(order.id, "Dalam Pengantaran") },
                                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Kirim Pesanan")
                                }
                            } else if (order.status == "Dalam Pengantaran") {
                                Button(
                                    onClick = { viewModel.updateOrderStatus(order.id, "Selesai") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)), // Hijau
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Selesaikan Order")
                                }
                            } else {
                                Text("✅ Transaksi Selesai", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.align(androidx.compose.ui.Alignment.CenterVertically))
                            }
                        }
                    }
                }
            }
        }
    }
}