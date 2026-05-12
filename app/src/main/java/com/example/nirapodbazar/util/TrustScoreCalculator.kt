package com.example.nirapodbazar.util

import com.example.nirapodbazar.data.model.PriceEntry
import com.example.nirapodbazar.data.model.Seller

class TrustScoreCalculator
{
    fun calculateTrustScore(
        seller: Seller,
        price: Double,
        allPrices: List<PriceEntry>,
        currentProductId: String
    ): Int
    {
        val sellerRatingScore = calculateSellerRatingScore(seller)
        val priceDeviationScore = calculatePriceDeviationScore(price, allPrices, currentProductId)

        var finalScore = (sellerRatingScore * Constants.SELLER_RATING_WEIGHT +
                priceDeviationScore * Constants.PRICE_DEVIATION_WEIGHT)


        if (seller.rating < 2.0) finalScore -= 20
        val productPrices = allPrices.filter { it.productId == currentProductId }
        if (productPrices.isNotEmpty()) {
            val avgPrice = productPrices.map { it.price }.average()
            if (price < avgPrice * 0.5) finalScore -= 30
        }
        if (!seller.verifiedSeller) finalScore -= 10

        return finalScore.toInt().coerceIn(0, 100)
    }

    private fun calculateSellerRatingScore(seller: Seller): Double
    {
        return (seller.rating / 5.0) * 100.0
    }

    private fun calculatePriceDeviationScore(
        price: Double,
        allPrices: List<PriceEntry>,
        currentProductId: String
    ): Double
    {
        val productPrices = allPrices.filter { it.productId == currentProductId }
        if (productPrices.isEmpty()) return 100.0

        val avgPrice = productPrices.map { it.price }.average()
        val deviation = Math.abs(price - avgPrice) / avgPrice * 100

        return when
        {
            deviation < 10 -> 100.0
            deviation < 20 -> 80.0
            deviation < 30 -> 60.0
            deviation < 50 -> 40.0
            else -> 20.0
        }
    }

    fun getTrustLevel(score: Int): TrustLevel
    {
        return when
        {
            score >= 80 -> TrustLevel.HIGH
            score >= 50 -> TrustLevel.MEDIUM
            score >= 30 -> TrustLevel.LOW
            else -> TrustLevel.VERY_LOW
        }
    }
}

enum class TrustLevel
{
    HIGH, MEDIUM, LOW, VERY_LOW
}