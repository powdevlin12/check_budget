package com.dttrn.moneyflow.presentation.screen.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dttrn.moneyflow.presentation.component.OnboardingStepIndicator

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    onOnboardingComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Observe save completion
    LaunchedEffect(uiState.saveComplete) {
        if (uiState.saveComplete) {
            onOnboardingComplete()
        }
    }

    // Handle back press to go to previous step
    BackHandler(enabled = uiState.currentStep > 0) {
        viewModel.goToPreviousStep()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        // Step indicator
        OnboardingStepIndicator(
            currentStep = uiState.currentStep,
            totalSteps = 3,
            stepLabels = listOf("Thu nhập", "Chi cố định", "Chia quỹ"),
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(Modifier.height(32.dp))

        // Animated step content
        AnimatedContent(
            targetState = uiState.currentStep,
            transitionSpec = {
                if (targetState > initialState) {
                    // Forward: slide in from right
                    slideInHorizontally(
                        animationSpec = tween(350),
                        initialOffsetX = { it }
                    ) + fadeIn(tween(350)) togetherWith
                            slideOutHorizontally(
                                animationSpec = tween(350),
                                targetOffsetX = { -it }
                            ) + fadeOut(tween(200))
                } else {
                    // Backward: slide in from left
                    slideInHorizontally(
                        animationSpec = tween(350),
                        initialOffsetX = { -it }
                    ) + fadeIn(tween(350)) togetherWith
                            slideOutHorizontally(
                                animationSpec = tween(350),
                                targetOffsetX = { it }
                            ) + fadeOut(tween(200))
                }
            },
            modifier = Modifier.weight(1f),
            label = "onboarding_step"
        ) { step ->
            when (step) {
                0 -> OnboardingIncomeStep(
                    uiState = uiState,
                    onAddIncome = { viewModel.addIncomeEntry() },
                    onUpdateIncome = { id, name, amount, type ->
                        viewModel.updateIncomeEntry(id, name, amount, type)
                    },
                    onRemoveIncome = { viewModel.removeIncomeEntry(it) },
                    onNext = { viewModel.goToNextStep() },
                    modifier = Modifier.fillMaxSize()
                )
                1 -> OnboardingFixedExpenseStep(
                    uiState = uiState,
                    onAddExpense = { name, day -> viewModel.addFixedExpense(name = name, paymentDay = day) },
                    onAddSuggested = { name -> viewModel.addSuggestedExpense(name) },
                    onUpdateExpense = { id, name, amount, day ->
                        viewModel.updateFixedExpense(id, name, amount, day)
                    },
                    onRemoveExpense = { viewModel.removeFixedExpense(it) },
                    onNext = { viewModel.goToNextStep() },
                    onBack = { viewModel.goToPreviousStep() },
                    modifier = Modifier.fillMaxSize()
                )
                2 -> OnboardingFundsStep(
                    uiState = uiState,
                    onSelectPreset = { viewModel.selectPreset(it) },
                    onUpdateFund = { id, name, pct, icon ->
                        viewModel.updateFundEntry(id, name, pct, icon)
                    },
                    onAddCustomFund = { viewModel.addCustomFund() },
                    onRemoveFund = { viewModel.removeCustomFund(it) },
                    onComplete = { viewModel.completeOnboarding() },
                    onBack = { viewModel.goToPreviousStep() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
