package com.dttrn.moneyflow.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val type: CategoryType,
    val isDefault: Boolean = false,
    val parentId: Long? = null
)

enum class CategoryType {
    EXPENSE, INCOME, BOTH
}
