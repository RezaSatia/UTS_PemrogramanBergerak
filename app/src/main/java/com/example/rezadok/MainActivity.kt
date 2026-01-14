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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rezadok.ui.theme.RezadokTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

// --- ENUM & DATA CLASSES ---
enum class Screen { HOME, CART, HISTORY }

data class Baju(
    val id: Int,
    val nama: String,
    val harga: Int,
    val warnaPlaceholder: Color,
    var stok: Int,
    val ukuranTersedia: List<String> = listOf("S", "M", "L", "XL")
)

data class CartItemKey(val baju: Baju, val ukuran: String)

data class Transaksi(
    val id: String,
    val tanggal: String,
    val total: Int,
    val itemsRingkasan: String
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
    // --- STATE DATA ---
    val daftarProduk = remember {
        mutableStateListOf(
            Baju(1, "Kaos Polos Hitam", 75000, Color(0xFF333333), stok = 10),
            Baju(2, "Kemeja Flanel", 150000, Color(0xFFB71C1C), stok = 5),
            Baju(3, "Jaket Denim", 250000, Color(0xFF1565C0), stok = 3),
            Baju(4, "Celana Chino", 120000, Color(0xFFFDD835), stok = 8),
            Baju(5, "Hoodie Oversized", 185000, Color(0xFF757575), stok = 4),
            Baju(6, "Batik Modern", 200000, Color(0xFF5D4037), stok = 6)
        )
    }

    var keranjang by remember { mutableStateOf(mapOf<CartItemKey, Int>()) }
    var riwayat by remember { mutableStateOf(listOf<Transaksi>()) }
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    // State Dialog
    var produkYangDipilih by remember { mutableStateOf<Baju?>(null) } // Untuk beli
    var produkYangDiedit by remember { mutableStateOf<Baju?>(null) } // Untuk edit stok
    var showDialogTambahProduk by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = when(currentScreen) {
                        Screen.HOME -> "Rezadok Fashion"
                        Screen.CART -> "Keranjang"
                        Screen.HISTORY -> "Riwayat"
                    })
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    if (currentScreen != Screen.HOME) {
                        IconButton(onClick = { currentScreen = Screen.HOME }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                actions = {
                    if (currentScreen == Screen.HOME) {
                        IconButton(onClick = { currentScreen = Screen.HISTORY }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Riwayat")
                        }
                        IconButton(onClick = { currentScreen = Screen.CART }) {
                            BadgedBox(
                                badge = {
                                    if (keranjang.isNotEmpty()) {
                                        Badge { Text("${keranjang.values.sum()}") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Keranjang")
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentScreen == Screen.HOME) {
                FloatingActionButton(
                    onClick = { showDialogTambahProduk = true },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
                }
            }
        }
    ) { innerPadding ->

        Box(modifier = Modifier.padding(innerPadding)) {
            when(currentScreen) {
                Screen.HOME -> {
                    HalamanDaftarProduk(
                        produks = daftarProduk,
                        onBeliClick = { baju -> produkYangDipilih = baju },
                        onEditStokClick = { baju -> produkYangDiedit = baju }
                    )
                }
                Screen.CART -> {
                    HalamanKeranjang(
                        keranjang = keranjang,
                        onRemoveItem = { itemKey ->
                            val currentQty = keranjang[itemKey] ?: 0
                            if (currentQty > 1) keranjang = keranjang + (itemKey to currentQty - 1)
                            else keranjang = keranjang - itemKey
                        },
                        onCheckout = {
                            if (keranjang.isNotEmpty()) {
                                // Kurangi Stok
                                keranjang.forEach { (key, qty) ->
                                    val index = daftarProduk.indexOfFirst { it.id == key.baju.id }
                                    if (index != -1) {
                                        val itemLama = daftarProduk[index]
                                        daftarProduk[index] = itemLama.copy(stok = itemLama.stok - qty)
                                    }
                                }
                                // Catat Transaksi
                                val totalBayar = keranjang.entries.sumOf { it.key.baju.harga * it.value }
                                val ringkasan = keranjang.entries.joinToString(", ") { "${it.key.baju.nama} (${it.key.ukuran}) x${it.value}" }
                                val transaksiBaru = Transaksi(
                                    id = "TRX-${System.currentTimeMillis().toString().takeLast(6)}",
                                    tanggal = getCurrentDate(),
                                    total = totalBayar,
                                    itemsRingkasan = ringkasan
                                )
                                riwayat = listOf(transaksiBaru) + riwayat
                                keranjang = emptyMap()
                                Toast.makeText(context, "Checkout Berhasil!", Toast.LENGTH_SHORT).show()
                                currentScreen = Screen.HISTORY
                            }
                        }
                    )
                }
                Screen.HISTORY -> HalamanRiwayat(riwayat)
            }

            // --- DIALOG SECTION ---

            // 1. Dialog Pilih Ukuran (Beli)
            if (produkYangDipilih != null) {
                DialogPilihUkuran(
                    baju = produkYangDipilih!!,
                    onDismiss = { produkYangDipilih = null },
                    onAddToCart = { ukuran ->
                        val key = CartItemKey(produkYangDipilih!!, ukuran)
                        val currentQtyInCart = keranjang[key] ?: 0
                        if (currentQtyInCart + 1 <= produkYangDipilih!!.stok) {
                            keranjang = keranjang + (key to currentQtyInCart + 1)
                            Toast.makeText(context, "Masuk Keranjang", Toast.LENGTH_SHORT).show()
                            produkYangDipilih = null
                        } else {
                            Toast.makeText(context, "Stok Habis!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            // 2. Dialog Tambah Produk
            if (showDialogTambahProduk) {
                DialogTambahProduk(
                    onDismiss = { showDialogTambahProduk = false },
                    onSimpan = { nama, harga, stok ->
                        val newId = (daftarProduk.maxOfOrNull { it.id } ?: 0) + 1
                        val randomColor = Color(Random.nextLong(0xFF000000, 0xFFFFFFFF))
                        val newBaju = Baju(newId, nama, harga, randomColor, stok)
                        daftarProduk.add(0, newBaju)
                        showDialogTambahProduk = false
                        Toast.makeText(context, "Produk Berhasil Ditambah!", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // 3. Dialog Edit Stok
            if (produkYangDiedit != null) {
                DialogEditStok(
                    baju = produkYangDiedit!!,
                    onDismiss = { produkYangDiedit = null },
                    onSimpan = { stokBaru ->
                        val index = daftarProduk.indexOfFirst { it.id == produkYangDiedit!!.id }
                        if (index != -1) {
                            daftarProduk[index] = daftarProduk[index].copy(stok = stokBaru)
                        }
                        produkYangDiedit = null
                        Toast.makeText(context, "Stok Diperbarui!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

// --- DIALOG COMPONENTS ---

@Composable
fun DialogEditStok(baju: Baju, onDismiss: () -> Unit, onSimpan: (Int) -> Unit) {
    var stokStr by remember { mutableStateOf(baju.stok.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Stok") },
        text = {
            Column {
                Text("Produk: ${baju.nama}", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = stokStr,
                    onValueChange = { if (it.all { char -> char.isDigit() }) stokStr = it },
                    label = { Text("Jumlah Stok Baru") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (stokStr.isNotEmpty()) onSimpan(stokStr.toInt())
                },
                enabled = stokStr.isNotEmpty()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun DialogTambahProduk(onDismiss: () -> Unit, onSimpan: (String, Int, Int) -> Unit) {
    var nama by remember { mutableStateOf("") }
    var hargaStr by remember { mutableStateOf("") }
    var stokStr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Produk Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Produk") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = hargaStr,
                    onValueChange = { if (it.all { char -> char.isDigit() }) hargaStr = it },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = stokStr,
                    onValueChange = { if (it.all { char -> char.isDigit() }) stokStr = it },
                    label = { Text("Stok Awal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nama.isNotEmpty() && hargaStr.isNotEmpty() && stokStr.isNotEmpty()) {
                        onSimpan(nama, hargaStr.toInt(), stokStr.toInt())
                    }
                },
                enabled = nama.isNotEmpty() && hargaStr.isNotEmpty() && stokStr.isNotEmpty()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun DialogPilihUkuran(baju: Baju, onDismiss: () -> Unit, onAddToCart: (String) -> Unit) {
    var selectedSize by remember { mutableStateOf(baju.ukuranTersedia.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Ukuran") },
        text = {
            Column {
                Text(baju.nama, fontWeight = FontWeight.Bold)
                Text("Sisa Stok: ${baju.stok}", color = if(baju.stok < 3) Color.Red else Color.Gray)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    baju.ukuranTersedia.forEach { ukuran ->
                        FilterChip(
                            selected = (selectedSize == ukuran),
                            onClick = { selectedSize = ukuran },
                            label = { Text(ukuran) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onAddToCart(selectedSize) }, enabled = baju.stok > 0) {
                Text(if(baju.stok > 0) "+ Keranjang" else "Habis")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

// --- SCREEN COMPONENTS ---

@Composable
fun HalamanDaftarProduk(
    produks: List<Baju>,
    onBeliClick: (Baju) -> Unit,
    onEditStokClick: (Baju) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(produks) { baju ->
            Card(elevation = CardDefaults.cardElevation(4.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Box(Modifier.fillMaxWidth().height(100.dp).background(baju.warnaPlaceholder, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Text(baju.nama.take(1), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        if (baju.stok == 0) Box(Modifier.fillMaxSize().background(Color.Black.copy(0.6f)), contentAlignment = Alignment.Center) { Text("HABIS", color = Color.Red, fontWeight = FontWeight.Bold) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(baju.nama, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)

                    // Row Harga & Stok (dengan tombol Edit)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formatRupiah(baju.harga), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Stok: ${baju.stok}", fontSize = 12.sp, color = Color.Gray)
                            // Tombol Edit Stok Kecil
                            IconButton(
                                onClick = { onEditStokClick(baju) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Stok", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { onBeliClick(baju) }, modifier = Modifier.fillMaxWidth(), enabled = baju.stok > 0) { Text("Beli") }
                }
            }
        }
    }
}

@Composable
fun HalamanKeranjang(keranjang: Map<CartItemKey, Int>, onRemoveItem: (CartItemKey) -> Unit, onCheckout: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        if (keranjang.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Keranjang Kosong") }
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(keranjang.toList()) { (itemKey, qty) ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(50.dp).background(itemKey.baju.warnaPlaceholder, RoundedCornerShape(4.dp)))
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(itemKey.baju.nama, fontWeight = FontWeight.Bold)
                                Text("Size: ${itemKey.ukuran} | ${formatRupiah(itemKey.baju.harga)} x $qty", fontSize = 12.sp)
                            }
                            IconButton({ onRemoveItem(itemKey) }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                        }
                    }
                }
            }
            Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Bayar: ${formatRupiah(keranjang.entries.sumOf { it.key.baju.harga * it.value })}")
            }
        }
    }
}

@Composable
fun HalamanRiwayat(listTransaksi: List<Transaksi>) {
    if (listTransaksi.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Belum ada riwayat") }
    } else {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(listTransaksi) { trx ->
                Card {
                    Column(Modifier.padding(16.dp).fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(trx.id, fontWeight = FontWeight.Bold)
                            Text(trx.tanggal, fontSize = 12.sp)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        Text(trx.itemsRingkasan, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Total: ${formatRupiah(trx.total)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun formatRupiah(number: Int): String = NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(number)
fun getCurrentDate(): String = SimpleDateFormat("dd MMM HH:mm", Locale("id", "ID")).format(Date())

@Preview(showBackground = true)
@Composable
fun PreviewApp() { RezadokTheme { AplikasiTokoBaju() } }
