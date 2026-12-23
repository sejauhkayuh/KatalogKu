package com.example.katalogku

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ShopViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = ShopDatabase.get(app).dao()

    val products = dao.products().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val cart = dao.cart().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    suspend fun find(id: Int) = dao.find(id)

    fun save(product: Product) = viewModelScope.launch {
        dao.save(product)
        if (product.id != 0) dao.qtyOf(product.id)?.let { dao.setQty(product.id, it) }
    }
    fun delete(product: Product) = viewModelScope.launch { dao.delete(product) }
    fun addToCart(id: Int) = viewModelScope.launch { dao.addOne(id) }
    fun setQty(id: Int, qty: Int) = viewModelScope.launch { dao.setQty(id, qty) }
    fun checkout() = viewModelScope.launch { dao.checkout() }
}
