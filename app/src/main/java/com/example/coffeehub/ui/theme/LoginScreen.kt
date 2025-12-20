package com.example.coffeehub.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coffeehub.viewmodel.MainViewModel

@Composable
fun LoginScreen(viewModel: MainViewModel, onLoginSuccess: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // State untuk Tab: 0 = Pelanggan, 1 = Admin
    var selectedTab by remember { mutableIntStateOf(0) }

    // Warna Biru Palette
    val BluePrimary = Color(0xFF1E88E5)
    val BlueLight = Color(0xFF6AB7FF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BluePrimary, BlueLight))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo / Judul App
        Text(
            text = "Coffee Hub",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Support SDG 8",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp), // Sudut lebih bulat
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {

                // --- BAGIAN TAB (PELANGGAN vs ADMIN) ---
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = BluePrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = BluePrimary,
                            height = 3.dp
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Pelanggan", fontWeight = FontWeight.Bold) },
                        selectedContentColor = BluePrimary,
                        unselectedContentColor = Color.Gray
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Admin", fontWeight = FontWeight.Bold) },
                        selectedContentColor = BluePrimary,
                        unselectedContentColor = Color.Gray
                    )
                }

                // Padding konten di dalam Card setelah Tab
                Column(modifier = Modifier.padding(24.dp)) {

                    // Judul dinamis berdasarkan Tab
                    Text(
                        text = if (selectedTab == 0) "Halo, Mau ngopi apa?" else "Dashboard Admin",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            // Logika Login
                            viewModel.login(email, password) { success ->
                                if (success) {
                                    // Cek apakah role user sesuai dengan Tab yang dipilih
                                    // (Misal: User biasa tidak boleh login di tab Admin)
                                    val detectedRole = viewModel.userRole

                                    if (selectedTab == 1 && detectedRole == "admin") {
                                        onLoginSuccess("admin")
                                    } else if (selectedTab == 0) {
                                        onLoginSuccess("user")
                                    } else {
                                        // Opsional: Handle jika user biasa coba login di tab admin
                                        // Untuk sekarang kita loloskan saja sesuai role asli
                                        onLoginSuccess(detectedRole)
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Masuk", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    // Tombol Daftar hanya muncul di Tab Pelanggan
                    // (Biasanya Admin dibuatkan akun manual, tidak daftar sendiri)
                    if (selectedTab == 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { viewModel.register(email, password) {} },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Belum punya akun? Daftar Sekarang")
                        }
                    }
                }
            }
        }
    }
}