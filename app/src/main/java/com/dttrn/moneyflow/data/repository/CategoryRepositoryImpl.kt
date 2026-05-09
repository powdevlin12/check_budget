package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.CategoryDao
import com.dttrn.moneyflow.data.local.entity.CategoryEntity
import com.dttrn.moneyflow.domain.model.Category
import com.dttrn.moneyflow.domain.model.CategoryType
import com.dttrn.moneyflow.domain.repository.ICategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : ICategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> =
        dao.getAllCategories().map { list ->
            list.map { it.toDomain() }
        }

    override fun getCategoriesByType(type: CategoryType): Flow<List<Category>> = when (type) {
        CategoryType.EXPENSE -> dao.getExpenseCategories().map { list -> list.map { it.toDomain() } }
        CategoryType.INCOME -> dao.getIncomeCategories().map { list -> list.map { it.toDomain() } }
        CategoryType.BOTH -> getAllCategories()
    }

    override suspend fun addCategory(category: Category): Long = dao.insert(category.toEntity())
    override suspend fun updateCategory(category: Category) = dao.update(category.toEntity())
    override suspend fun deleteCategory(id: Long) = dao.delete(id)

    private fun CategoryEntity.toDomain() = Category(
        id = id, name = name, icon = icon, color = color,
        type = CategoryType.valueOf(type),
        isDefault = isDefault == 1, parentId = parentId
    )

    private fun Category.toEntity() = CategoryEntity(
        id = id, name = name, icon = icon, color = color,
        type = type.name, isDefault = if (isDefault) 1 else 0, parentId = parentId
    )
}
