package com.dttrn.moneyflow.presentation.screen.subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.BillingCycle
import com.dttrn.moneyflow.domain.model.Subscription
import com.dttrn.moneyflow.domain.repository.ISubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class SubscriptionUiItem(
    val subscription: Subscription,
    val daysUntilRenewal: Long,
    val isUrgent: Boolean   // ≤ 3 days
)

data class AddSubscriptionFormState(
    val name: String = "",
    val icon: String = "📱",
    val amount: String = "",
    val billingCycle: BillingCycle = BillingCycle.MONTHLY,
    val nextBilling: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
    val notifyDaysBefore: Int = 3
) {
    val isValid: Boolean get() = name.isNotBlank() && (amount.toLongOrNull() ?: 0L) > 0L
    val amountLong: Long get() = amount.replace(".", "").replace(",", "").toLongOrNull() ?: 0L
}

data class SubscriptionsUiState(
    val subscriptions: List<SubscriptionUiItem> = emptyList(),
    val totalMonthly: Long = 0L,
    val totalYearly: Long = 0L,
    val upcomingCount: Int = 0,
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false
)

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val repository: ISubscriptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionsUiState())
    val uiState: StateFlow<SubscriptionsUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(AddSubscriptionFormState())
    val formState: StateFlow<AddSubscriptionFormState> = _formState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getActiveSubscriptions()
                .combine(repository.getTotalMonthlyCost()) { subs, monthly ->
                    val now = System.currentTimeMillis()
                    val items = subs.map { sub ->
                        val daysLeft = ((sub.nextBilling - now) / (24 * 60 * 60 * 1000L)).coerceAtLeast(0L)
                        SubscriptionUiItem(
                            subscription = sub,
                            daysUntilRenewal = daysLeft,
                            isUrgent = daysLeft <= 3L
                        )
                    }.sortedBy { it.daysUntilRenewal }
                    Triple(items, monthly, items.count { it.isUrgent })
                }
                .collect { (items, monthly, urgentCount) ->
                    _uiState.update {
                        it.copy(
                            subscriptions = items,
                            totalMonthly = monthly,
                            totalYearly = monthly * 12,
                            upcomingCount = urgentCount,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun showAddDialog() = _uiState.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() {
        _uiState.update { it.copy(showAddDialog = false) }
        _formState.value = AddSubscriptionFormState()
    }

    fun updateName(v: String) = _formState.update { it.copy(name = v) }
    fun updateIcon(v: String) = _formState.update { it.copy(icon = v) }
    fun updateAmount(v: String) = _formState.update { it.copy(amount = v) }
    fun updateCycle(v: BillingCycle) = _formState.update { it.copy(billingCycle = v) }
    fun updateNextBilling(v: Long) = _formState.update { it.copy(nextBilling = v) }

    fun saveSubscription() {
        viewModelScope.launch {
            val form = _formState.value
            if (!form.isValid) return@launch
            repository.addSubscription(
                Subscription(
                    name = form.name,
                    icon = form.icon,
                    amount = form.amountLong,
                    billingCycle = form.billingCycle,
                    nextBilling = form.nextBilling,
                    notifyDaysBefore = form.notifyDaysBefore
                )
            )
            hideAddDialog()
        }
    }

    fun deleteSubscription(id: Long) {
        viewModelScope.launch { repository.deleteSubscription(id) }
    }
}
