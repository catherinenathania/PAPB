package com.example.coffeehub.ui.theme

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.coffeehub.viewmodel.MainViewModel
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    orderId: String,
    viewModel: MainViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(0) }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // State untuk Dialog Pilihan (Kamera/Galeri)
    var showImageSourceDialog by remember { mutableStateOf(false) }

    // 1. LAUNCHER KAMERA
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) imageBitmap = bitmap
    }

    // 2. LAUNCHER GALERI (File)
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            // Konversi Uri ke Bitmap sederhana
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(it)
                imageBitmap = BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 3. LAUNCHER IZIN KAMERA
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) cameraLauncher.launch(null)
    }

    // --- DIALOG PILIHAN ---
    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Pilih Sumber Foto") },
            text = { Text("Ambil dari kamera atau pilih dari file galeri?") },
            confirmButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    // Buka Kamera (Cek Izin dulu)
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        cameraLauncher.launch(null)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) { Text("Kamera") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    // Buka Galeri
                    galleryLauncher.launch("image/*")
                }) { Text("Galeri/File") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tulis Ulasan") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Kembali")
                    }
                }
            )
        }
    ) { p ->
        Column(
            modifier = Modifier.padding(p).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // AREA FOTO
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEEEEEE))
                    .clickable { showImageSourceDialog = true }, // Munculkan Dialog
                contentAlignment = Alignment.Center
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap!!.asImageBitmap(),
                        contentDescription = "Foto",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.Gray, modifier = Modifier.size(32.dp))
                        Text("Tambah Foto", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            Text("Tap kotak di atas untuk upload", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top=8.dp))

            Spacer(modifier = Modifier.height(24.dp))

            // RATING
            Text("Berikan Rating:", fontWeight = FontWeight.Bold)
            Row {
                (1..5).forEach { star ->
                    IconButton(onClick = { rating = star }) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = if (star <= rating) Color(0xFFFFC107) else Color.LightGray,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // INPUT TEXT
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Ceritakan pengalamanmu") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // TOMBOL KIRIM
            Button(
                onClick = {
                    viewModel.submitReview(orderId, rating, text, imageBitmap)
                    onBackClick()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = rating > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Text("Kirim Ulasan", fontWeight = FontWeight.Bold)
            }
        }
    }
}