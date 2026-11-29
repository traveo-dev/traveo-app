package com.traveo.app.feature.finance.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmer
import com.traveo.app.core.designsystem.theme.TraveoTheme

@Composable
fun FinanceScreen(
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        TraveoRefreshBox(
            isLoading = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) { refreshing ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_wallet),
                    contentDescription = "Finance",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(64.dp)
                        .shimmer(visible = refreshing, shape = CircleShape)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Finance & Wallet",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.shimmer(visible = refreshing, shape = ShimmerDefaults.TextShape)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Manage your payment methods, travel wallet, and reward points here.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.shimmer(visible = refreshing, shape = ShimmerDefaults.TextShape)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FinanceScreenPreview() {
    TraveoTheme {
        FinanceScreen()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FinanceScreenLoadingPreview() {
    TraveoTheme {
        FinanceScreen(isLoading = true)
    }
}
