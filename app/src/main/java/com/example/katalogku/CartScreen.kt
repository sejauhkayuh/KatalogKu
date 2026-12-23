package com.example.katalogku

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CartScreen(vm: ShopViewModel, onBack: () -> Unit) {
    val cart by vm.cart.collectAsState()

    Scaffold(topBar = { BackBar("Keranjang", onBack) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            if (cart.isEmpty()) Text("Keranjang kosong")
            LazyColumn(Modifier.weight(1f)) {
                items(cart, key = { it.product.id }) { line ->
                    val id = line.product.id
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(line.product.name)
                            Text(rupiah(line.product.price * line.qty))
                        }
                        TextButton(onClick = { vm.setQty(id, line.qty - 1) }) { Text("−") }
                        Text("${line.qty}")
                        TextButton(onClick = { vm.setQty(id, line.qty + 1) },
                            enabled = line.qty < line.product.stock) { Text("+") }
                        TextButton(onClick = { vm.setQty(id, 0) }) { Text("Hapus") }
                    }
                }
            }
            Text("Total: ${rupiah(cart.sumOf { it.product.price * it.qty })}",
                style = MaterialTheme.typography.titleLarge)
            Button(onClick = { vm.checkout() }, enabled = cart.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Checkout") }
        }
    }
}
