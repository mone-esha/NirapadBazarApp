package com.example.nirapodbazar.ui.results

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nirapodbazar.util.TrustLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductResultsScreen(
    productId: String,
    onBackClick: () -> Unit,
    viewModel: ResultsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(productId) {
        viewModel.loadProductPrices(productId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("মূল্য তুলনা") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when
        {
            state.isLoading ->
                {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            state.prices.isEmpty() ->
                {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("কোনো মূল্য পাওয়া যায়নি")
                }
            }
            else ->
                {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    items(state.prices) { priceWithTrust ->
                        PriceCard(priceWithTrust = priceWithTrust)
                    }
                }
            }
        }
    }
}

@Composable
fun PriceCard(priceWithTrust: PriceWithTrust)
{
    val trustColor = when (priceWithTrust.trustLevel)
    {
        TrustLevel.HIGH -> Color(0xFF4CAF50)
        TrustLevel.MEDIUM -> Color(0xFFFFC107)
        TrustLevel.LOW -> Color(0xFFFF9800)
        TrustLevel.VERY_LOW -> Color(0xFFF44336)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f))
                {
                    Text(
                        text = priceWithTrust.priceEntry.sellerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "মূল্য: ৳${String.format("%.2f", priceWithTrust.priceEntry.price)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Trust: ${priceWithTrust.trustScore}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = trustColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically)
                    {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = trustColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (priceWithTrust.trustLevel)
                            {
                                TrustLevel.HIGH -> "নির্ভরযোগ্য"
                                TrustLevel.MEDIUM -> "মধ্যম"
                                TrustLevel.LOW -> "সতর্কতা"
                                TrustLevel.VERY_LOW -> "ঝুঁকিপূর্ণ"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = trustColor
                        )
                    }
                }
            }

            if (priceWithTrust.seller != null)
            {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "বিক্রেতা রেটিং: ${priceWithTrust.seller.rating}/5.0",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}