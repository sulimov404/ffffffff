package com.addonstudio.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.addonstudio.ai.ui.AddonStudioNavHost
import com.addonstudio.ai.ui.AddonStudioViewModel
import com.addonstudio.ai.ui.AddonStudioViewModelFactory
import com.addonstudio.ai.ui.theme.AddonStudioTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AddonStudioViewModel by viewModels {
        AddonStudioViewModelFactory(
            container = (application as AddonStudioApp).container,
            context = applicationContext
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.state.collectAsState()
            AddonStudioTheme(mode = state.themeMode) {
                AddonStudioNavHost(viewModel = viewModel, state = state)
            }
        }
    }
}
