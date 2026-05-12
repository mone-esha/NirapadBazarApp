package com.example.nirapodbazar.ui.results

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nirapodbazar.data.model.PriceEntry
import com.example.nirapodbazar.data.model.Seller
import com.example.nirapodbazar.data.repository.ProductRepository
import com.example.nirapodbazar.util.TrustLevel
import com.example.nirapodbazar.util.TrustScoreCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PriceWithTrust(
    val priceEntry: PriceEntry,
    val seller: Seller?,
    val trustScore: Int = 100,
    val trustLevel: TrustLevel = TrustLevel.HIGH
)

data class ResultsState(
    val productId: String = "",
    val isLoading: Boolean = false,
    val prices: List<PriceWithTrust> = emptyList(),
    val error: String? = null
)

class ResultsViewModel : ViewModel()
{
    private val repository = ProductRepository()
    private val trustCalculator = TrustScoreCalculator()
    private val _state = MutableStateFlow(ResultsState())
    val state: StateFlow<ResultsState> = _state

    fun loadProductPrices(productId: String)
    {
        Log.d("RESULTS_DEBUG", "Loading prices for productId: '$productId'")
        _state.value = _state.value.copy(productId = productId, isLoading = true)

        viewModelScope.launch {
            try {
                val prices = repository.getProductPrices(productId)
                Log.d("RESULTS_DEBUG", "Found ${prices.size} prices")

                val allPrices = repository.getAllPrices()

                val pricesWithTrust = prices.map { priceEntry ->
                    Log.d("RESULTS_DEBUG", "Processing price: ${priceEntry.price} from ${priceEntry.sellerName}, sellerId: ${priceEntry.sellerId}")

                    val seller = repository.getSeller(priceEntry.sellerId)
                    Log.d("RESULTS_DEBUG", "Seller found: ${seller?.name}, rating: ${seller?.rating}")

                    val trustScore = if (seller != null) {
                        trustCalculator.calculateTrustScore(
                            seller = seller,
                            price = priceEntry.price,
                            allPrices = allPrices,
                            currentProductId = productId
                        )
                    } else 50

                    PriceWithTrust(
                        priceEntry = priceEntry,
                        seller = seller,
                        trustScore = trustScore,
                        trustLevel = trustCalculator.getTrustLevel(trustScore)
                    )
                }.sortedByDescending { it.trustScore }

                Log.d("RESULTS_DEBUG", "Final prices list size: ${pricesWithTrust.size}")

                _state.value = _state.value.copy(
                    isLoading = false,
                    prices = pricesWithTrust
                )
            } catch (e: Exception)
            {
                Log.e("RESULTS_DEBUG", "Error: ${e.message}", e)
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}