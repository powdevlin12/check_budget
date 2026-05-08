package com.dttrn.moneyflow.data.local.dao

import androidx.room.ColumnInfo

/** Projection class for GROUP BY category queries */
data class CategoryAmountRow(
    @ColumnInfo(name = "categoryId") val categoryId: Long?,
    @ColumnInfo(name = "total") val total: Long
)
