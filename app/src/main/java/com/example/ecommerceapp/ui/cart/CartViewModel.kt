package com.example.ecommerceapp.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartViewModel(
    private val repository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        observeCart()
    }

    private fun observeCart() {
        repository.getCartItems()
            .onStart {
                _uiState.update {
                    it.copy(isLoading = true)
                }
            }
            .onEach { items ->
                _uiState.update {
                    it.copy(
                        items = items,
                        isLoading = false
                    )
                }
            }
            .catch {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: CartEvent) {
        when (event) {
            is CartEvent.OnToggleItem -> {
                _uiState.update { state ->
                    val updatedItems = state.items.map {
                        if (it.id == event.itemId && !it.isOutOfStock) {
                            it.copy(selected = event.isChecked)
                        } else {
                            it
                        }
                    }
                    state.copy(items = updatedItems)
                }

                viewModelScope.launch {
                    repository.updateSelectedState(event.itemId, event.isChecked)
                }
            }

            is CartEvent.OnToggleShop -> {
                _uiState.update { state ->
                    val updatedItems = state.items.map {
                        if (it.shopId == event.shopId && !it.isOutOfStock) {
                            it.copy(selected = event.isChecked)
                        } else {
                            it
                        }
                    }
                    state.copy(items = updatedItems)
                }

                viewModelScope.launch {
                    val itemsInShop = _uiState.value.items.filter {
                        it.shopId == event.shopId && !it.isOutOfStock
                    }

                    itemsInShop.forEach { item ->
                        repository.updateSelectedState(item.id, event.isChecked)
                    }
                }
            }

            is CartEvent.OnToggleAll -> {
                _uiState.update { state ->
                    val updatedItems = state.items.map {
                        if (!it.isOutOfStock) {
                            it.copy(selected = event.isChecked)
                        } else {
                            it
                        }
                    }
                    state.copy(items = updatedItems)
                }

                viewModelScope.launch {
                    val selectableItems = _uiState.value.items.filter { !it.isOutOfStock }

                    selectableItems.forEach { item ->
                        repository.updateSelectedState(item.id, event.isChecked)
                    }
                }
            }

            is CartEvent.OnUpdateQuantity -> {
                val currentItems = _uiState.value.items

                val updatedItems = currentItems.map {
                    if (it.id == event.itemId) {
                        val newQty = if (event.isIncrement) {
                            it.quantity + 1
                        } else {
                            it.quantity - 1
                        }

                        it.copy(
                            quantity = newQty.coerceIn(1, it.stock)
                        )
                    } else {
                        it
                    }
                }.filter {
                    it.quantity > 0
                }

                _uiState.update {
                    it.copy(items = updatedItems)
                }

                viewModelScope.launch {
                    try {
                        repository.updateQuantity(
                            cartItemId = event.itemId,
                            isIncrement = event.isIncrement
                        )
                    } catch (_: Exception) {
                    }
                }
            }

            is CartEvent.OnDeleteItem -> {
                _uiState.update { state ->
                    state.copy(
                        items = state.items.filter {
                            it.id != event.itemId
                        }
                    )
                }

                viewModelScope.launch {
                    repository.removeFromCart(event.itemId)
                }
            }
        }
    }
}
