package com.example.nirapodbazar.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nirapodbazar.data.model.Product
import com.example.nirapodbazar.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HomeState(
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false
)

class HomeViewModel : ViewModel()
{
    private val repository = ProductRepository()
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state

    fun updateSearchQuery(query: String)
    {
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun searchProducts()
    {
        val query = _state.value.searchQuery.trim()
        if (query.isEmpty()) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try
            {
                val products = repository.searchProducts(query)
                _state.value = _state.value.copy(
                    isLoading = false,
                    products = products,
                    hasSearched = true
                )
            } catch (e: Exception)
            {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}