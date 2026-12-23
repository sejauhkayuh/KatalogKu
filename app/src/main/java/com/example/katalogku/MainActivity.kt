package com.example.katalogku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val vm: ShopViewModel = viewModel()
                val nav = rememberNavController()
                NavHost(nav, startDestination = "list") {
                    composable("list") {
                        ListScreen(vm,
                            onOpen = { nav.navigate("detail/$it") },
                            onAdd = { nav.navigate("form/0") },
                            onCart = { nav.navigate("cart") })
                    }
                    composable("detail/{id}") { entry ->
                        val id = entry.arguments?.getString("id")?.toInt() ?: 0
                        DetailScreen(vm, id,
                            onBack = { nav.popBackStack() },
                            onEdit = { nav.navigate("form/$id") })
                    }
                    composable("form/{id}") { entry ->
                        val id = entry.arguments?.getString("id")?.toInt() ?: 0
                        FormScreen(vm, id, onBack = { nav.popBackStack() })
                    }
                    composable("cart") { CartScreen(vm, onBack = { nav.popBackStack() }) }
                }
            }
        }
    }
}
