package com.example.nirapodbazar.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.example.nirapodbazar.data.model.PriceEntry
import com.example.nirapodbazar.data.model.Product
import com.example.nirapodbazar.data.model.Seller
import kotlinx.coroutines.tasks.await

class ProductRepository
{
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun searchProducts(query: String): List<Product>
    {
        return try
        {
            val snapshot = firestore.collection("products")
                .get()
                .await()

            val allProducts = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.copy(id = doc.id)
            }

            allProducts.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                        product.category.contains(query, ignoreCase = true) ||
                        product.description.contains(query, ignoreCase = true)
            }
        } catch (e: Exception)
        {
            android.util.Log.e("SEARCH_ERROR", "Search failed: ${e.message}")
            emptyList()
        }
    }

    suspend fun getProductPrices(productId: String): List<PriceEntry>
    {
        return try
        {
            android.util.Log.d("PRICE_DEBUG", "Getting prices for productId: $productId")
            val snapshot = firestore.collection("prices")
                .whereEqualTo("productId", productId)
                .get()
                .await()

            val prices = snapshot.documents.mapNotNull { doc ->
                val price = doc.toObject(PriceEntry::class.java)
                android.util.Log.d("PRICE_DEBUG", "Found price: ${price?.price} from ${price?.sellerName}")
                price
            }

            android.util.Log.d("PRICE_DEBUG", "Total prices found: ${prices.size}")
            prices
        } catch (e: Exception)
        {
            android.util.Log.e("PRICE_DEBUG", "Error getting prices: ${e.message}")
            emptyList()
        }
    }

    suspend fun getSeller(sellerId: String): Seller?
    {
        return try
        {
            val document = firestore.collection("sellers")
                .document(sellerId)
                .get()
                .await()
            document.toObject(Seller::class.java)
        } catch (e: Exception)
        {
            null
        }
    }

    suspend fun getAllPrices(): List<PriceEntry>
    {
        return try
        {
            val snapshot = firestore.collection("prices")
                .get()
                .await()
            snapshot.documents.mapNotNull { it.toObject(PriceEntry::class.java) }
        } catch (e: Exception)
        {
            emptyList()
        }
    }
}