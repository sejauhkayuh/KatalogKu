package com.example.katalogku

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun FormScreen(vm: ShopViewModel, id: Int, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var stock by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var image by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(id) {
        if (!loaded) {
            vm.find(id)?.let {
                name = it.name; price = it.price.toString(); stock = it.stock.toString()
                category = it.category; description = it.description; image = it.image
            }
            loaded = true
        }
    }

    // Pilih gambar dari galeri dan simpan izin aksesnya
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            image = uri.toString()
        }
    }

    @Composable
    fun field(value: String, label: String, number: Boolean = false, onChange: (String) -> Unit) =
        OutlinedTextField(
            value, onChange, Modifier.fillMaxWidth(), label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text)
        )

    Scaffold(topBar = { BackBar(if (id == 0) "Tambah Produk" else "Edit Produk", onBack) }) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            field(name, "Nama") { name = it }
            field(price, "Harga (Rp)", true) { price = it.filter(Char::isDigit) }
            field(stock, "Stok", true) { stock = it.filter(Char::isDigit) }
            field(category, "Kategori") { category = it }
            field(description, "Deskripsi") { description = it }
            if (image.isNotEmpty()) AsyncImage(image, "Gambar produk", Modifier.fillMaxWidth().height(160.dp))
            OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Pilih Gambar") }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
            Button(modifier = Modifier.fillMaxWidth(), enabled = loaded, onClick = {
                val p = price.toLongOrNull()
                val s = stock.toIntOrNull()
                if (name.isBlank() || category.isBlank() || p == null || s == null || image.isEmpty()) {
                    error = "Nama, harga, stok, kategori, dan gambar wajib diisi"
                } else {
                    vm.save(Product(id, name.trim(), p, description.trim(), s, category.trim(), image))
                    onBack()
                }
            }) { Text("Simpan") }
        }
    }
}
