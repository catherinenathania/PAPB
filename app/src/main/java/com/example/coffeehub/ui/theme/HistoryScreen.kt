package com.example.coffeehub.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coffeehub.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(viewModel: MainViewModel) {
    // Mengambil data dari Room melalui ViewModel
    val history by viewModel.localReceipts.collectAsState(initial = emptyList())
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        item {
            Text("Riwayat Struk Belanja", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("(Data disimpan Offline/Room)", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (history.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("Belum ada riwayat belanja.")
                }
            }
        }

        items(history) { receipt ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)), // Biru sangat muda
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(receipt.shopName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Rp ${receipt.totalPrice}", color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(dateFormat.format(Date(receipt.date)), style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    // Menampilkan Raw JSON sebagai bukti data tersimpan di Room
                    Text("Detail Item (Database):", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(receipt.itemsJson, fontSize = 10.sp, lineHeight = 12.sp, color = Color.DarkGray)
                }
            }
        }
    }
}