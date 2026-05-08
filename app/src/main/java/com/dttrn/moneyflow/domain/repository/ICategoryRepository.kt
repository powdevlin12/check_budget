package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.Category
import com.dttrn.moneyflow.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface ICategoryRepository {
    fun getAllCategories(): Flow<List<Category>>
    fun getCategoriesByType(type: CategoryType): Flow<List<Category>>
    suspend fun addCategory(category: Category): Long
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(id: Long)
}
