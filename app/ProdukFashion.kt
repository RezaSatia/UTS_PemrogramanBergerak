package com.example.rezadok

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rezadok.ui.theme.RezadokTheme
import java.text.NumberFormat
import java.util.Locale

// --- Model Data Baju ---
data class Baju(
    val id: Int,
    val nama: String,
    val harga: Int,
    val deskripsi: String,
    // Di aplikasi nyata, gunakan URL gambar atau Resource ID
    val warnaPlaceholder: Color
)

// --- Data Dummy ---
val daftarBaju = listOf(
    Baju(1, "Kaos Polos Hitam", 75000, "Bahan Cotton Combed 30s, Adem dan Nyaman", Color(0xFF333333)),
    Baju(2, "Kemeja Flanel Kotak", 150000, "Motif kotak-kotak klasik, cocok untuk casual", Color(0xFFB71C1C)),
    Baju(3, "Jaket Denim Vintage", 250000, "Denim tebal 14oz, gaya retro 90an", Color(0xFF1565C0)),
    Baju(4, "Celana Chino Cream", 120000, "Slim fit, bahan stretch yang fleksibel", Color(0xFFFDD835)),
    Baju(5, "Hoodie Oversized", 185000, "Fleece tebal, hangat untuk cuaca dingin", Color(0xFF757575)),
    Baju(6, "Batik Modern", 200000, "Corak batik printing modern, cocok untuk kondangan", Color(0xFF5D4037))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RezadokTheme {
                AplikasiTokoBaju()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AplikasiTokoBaju() {
    // State untuk keranjang belanja (Map: Baju -> Jumlah)
    var keranjang by remember { mutableStateOf(mapOf<Baju, Int>()) }
    // State untuk navigasi sederhana (true = lihat keranjang, false = lihat daftar produk)
    var isLihatKeranjang by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (isLihatKeranjang) "Keranjang Saya" else "Rezadok Fashion") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    if (isLihatKeranjang) {
                        IconButton(onClick = { isLihatKeranjang = false }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                actions = {
                    if (!isLihatKeranjang) {
                        IconButton(onClick = { isLihatKeranjang = true }) {
                            BadgedBox(
                                badge = {
                                    if (keranjang.isNotEmpty()) {
                                        Badge {
                                            val totalItem = keranjang.values.sum()
                                            Text("$totalItem")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Keranjang")
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLihatKeranjang) {
            HalamanKeranjang(
                keranjang = keranjang,
                modifier = Modifier.padding(innerPadding),
                onRemoveItem = { baju ->
                    // Logika menghapus item
                    val currentQty = keranjang[baju] ?: 0
                    if (currentQty > 1) {
                        keranjang = keranjang + (baju to currentQty - 1)
                    } else {
                        keranjang = keranjang - baju
                    }
                },
                onCheckout = {
                    Toast.makeText(context, "Pesanan Berhasil Dibuat!", Toast.LENGTH_LONG).show()
                    keranjang = emptyMap()
                    isLihatKeranjang = false
                }
            )
        } else {
            HalamanDaftarProduk(
                produks = daftarBaju,
                modifier = Modifier.padding(innerPadding),
                onBeliClick = { baju ->
                    val currentQty = keranjang[baju] ?: 0
                    keranjang = keranjang + (baju to currentQty + 1)
                    Toast.makeText(context, "${baju.nama} masuk keranjang", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun HalamanDaftarProduk(
    produks: List<Baju>,
    modifier: Modifier = Modifier,
    onBeliClick: (Baju) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        items(produks) { baju ->
            ItemProduk(baju = baju, onBeliClick = onBeliClick)
        }
    }
}

@Composable
fun ItemProduk(baju: Baju, onBeliClick: (Baju) -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Placeholder Gambar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(baju.warnaPlaceholder, shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = baju.nama.take(1),
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = baju.nama,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatRupiah(baju.harga),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onBeliClick(baju) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Beli")
            }
        }
    }
}

@Composable
fun HalamanKeranjang(
    keranjang: Map<Baju, Int>,
    modifier: Modifier = Modifier,
    onRemoveItem: (Baju) -> Unit,
    onCheckout: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (keranjang.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Keranjang Anda kosong", style = MaterialTheme.typography.headlineSmall)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(keranjang.toList()) { (baju, qty) ->
                    ItemKeranjang(baju, qty, onRemoveItem)
                }
            }

            // Bagian Total & Checkout
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    val totalHarga = keranjang.entries.sumOf { it.key.harga * it.value }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Pembayaran:", style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatRupiah(totalHarga),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onCheckout,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bayar Sekarang")
                    }
                }
            }
        }
    }
}

@Composable
fun ItemKeranjang(baju: Baju, qty: Int, onRemoveItem: (Baju) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(baju.warnaPlaceholder, shape = RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(baju.nama, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${formatRupiah(baju.harga)} x $qty",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Text(
                    "Total: ${formatRupiah(baju.harga * qty)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = { onRemoveItem(baju) }) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red)
            }
        }
    }
}

// Fungsi helper untuk format Rupiah
fun formatRupiah(number: Int): String {
    val localeID = Locale("in", "ID")
    val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
    return formatRupiah.format(number)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    RezadokTheme {
        AplikasiTokoBaju()
    }
}
