package com.example.katalogku

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(vm: ShopViewModel, onOpen: (Int) -> Unit, onAdd: () -> Unit, onCart: () -> Unit) {
    val products by vm.products.collectAsState()
    val cart by vm.cart.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Semua") }

    val categories = listOf("Semua") + products.map { it.category }.distinct().sorted()
    if (products.isNotEmpty() && category !in categories) category = "Semua"
    val shown = products.filter {
        (category == "Semua" || it.category == category) && it.name.contains(query.trim(), ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("KatalogKu") }, actions = {
                TextButton(onClick = onCart) {
                    Icon(Icons.Default.ShoppingCart, "Keranjang")
                    Text(" ${cart.sumOf { it.qty }}")
                }
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, "Tambah produk") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
                label = { Text("Cari produk") }, singleLine = true)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) {
                    FilterChip(selected = it == category, onClick = { category = it }, label = { Text(it) })
                }
            }
            if (shown.isEmpty()) Text("Produk tidak ditemukan", Modifier.padding(top = 24.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp)) {
                items(shown, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth().clickable { onOpen(p.id) }) {
                        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AsyncImage(p.image, p.name, Modifier.size(88.dp), contentScale = ContentScale.Crop)
                            Column {
                                Text(p.name, style = MaterialTheme.typography.titleMedium)
                                Text(rupiah(p.price), color = MaterialTheme.colorScheme.primary)
                                Text("${p.category} · Stok ${p.stock}")
                            }
                        }
                    }
                }
            }
        }
    }
}
