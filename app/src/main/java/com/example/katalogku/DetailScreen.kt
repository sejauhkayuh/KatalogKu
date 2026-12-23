package com.example.katalogku

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun DetailScreen(vm: ShopViewModel, id: Int, onBack: () -> Unit, onEdit: () -> Unit) {
    val products by vm.products.collectAsState()
    val cart by vm.cart.collectAsState()
    var confirm by remember { mutableStateOf(false) }
    val p = products.find { it.id == id }

    Scaffold(topBar = { BackBar("Detail Produk", onBack) }) { padding ->
        if (p == null) return@Scaffold
        val inCart = cart.find { it.product.id == id }?.qty ?: 0
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AsyncImage(p.image, p.name, Modifier.fillMaxWidth().height(240.dp))
            Text(p.name, style = MaterialTheme.typography.headlineSmall)
            Text(rupiah(p.price), style = MaterialTheme.typography.titleLarge)
            Text("Kategori: ${p.category}")
            Text("Stok: ${p.stock} (di keranjang: $inCart)")
            Text(p.description)
            Button(onClick = { vm.addToCart(id) }, enabled = inCart < p.stock, modifier = Modifier.fillMaxWidth()) {
                Text("Tambah ke Keranjang")
            }
            OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Edit") }
            TextButton(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) { Text("Hapus") }
        }
        if (confirm) AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Hapus ${p.name}?") },
            confirmButton = {
                TextButton(onClick = { confirm = false; vm.delete(p); onBack() }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Batal") } }
        )
    }
}
