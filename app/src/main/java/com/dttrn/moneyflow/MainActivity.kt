package com.dttrn.moneyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.dttrn.moneyflow.domain.repository.ISettingsRepository
import com.dttrn.moneyflow.presentation.navigation.MoneyFlowNavHost
import com.dttrn.moneyflow.presentation.theme.MoneyFlowTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: ISettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check onboarding state synchronously (fast local DB read)
        val isOnboardingDone = runBlocking { settingsRepository.isOnboardingDone() }

        setContent {
            MoneyFlowTheme {
                MoneyFlowNavHost(
                    isOnboardingDone = isOnboardingDone,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
