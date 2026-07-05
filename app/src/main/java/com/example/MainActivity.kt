package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.MainMarketplaceLayout
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SentinelDarkBg
import com.example.ui.viewmodel.MarketplaceViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MarketplaceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SentinelDarkBg
                ) {
                    val identity by viewModel.identity.collectAsState()

                    if (identity == null) {
                        OnboardingScreen(viewModel = viewModel)
                    } else {
                        MainMarketplaceLayout(viewModel = viewModel, identity = identity!!)
                    }
                }
            }
        }
    }
}
