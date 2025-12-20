package com.example.coffeehub.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coffeehub.viewmodel.MainViewModel

@Composable
fun OrderListScreen(
    viewModel: MainViewModel,
    onReviewClick: (String) -> Unit
) {
    val orders by viewModel.orders.collectAsState()

    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        item {
            Text("Daftar Pesanan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (orders.isEmpty()) {
            item { Text("Belum ada pesanan.", color = Color.Gray) }
        }

        items(orders) { order ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(order.shopName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        // Badge Status
                        Surface(
                            color = when(order.status) {
                                "Selesai" -> Color(0xFFE8F5E9) // Hijau muda
                                "Dalam Pengantaran" -> Color(0xFFFFFDE7) // Kuning muda
                                else -> Color(0xFFE3F2FD) // Biru muda
                            },
                            shape = CircleShape
                        ) {
                            Text(
                                order.status,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black
                            )
                        }
                    }

                    Text("Total: Rp ${order.totalPrice}", color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    // LOGIC TOMBOL PLUS (+) UNTUK ULASAN
                    if (order.status == "Selesai" && order.review == null) {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Beri Ulasan", fontSize = 12.sp, color = Color.Gray)

                            // TOMBOL PLUS
                            FilledIconButton(
                                onClick = { onReviewClick(order.id) },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF1E88E5)),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah Ulasan", tint = Color.White)
                            }
                        }
                    } else if (order.review != null) {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text("★ ${order.review.rating} - ${order.review.text}", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        if (order.review.hasImage) Text("[Gambar Terlampir]", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}