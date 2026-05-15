package com.dttrn.moneyflow.presentation.screen.categories.components

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dttrn.moneyflow.presentation.screen.categories.CategoryFilter

enum class CategoryTypeEnum {
    EXPENSE, INCOME, ALL
}

data class CategoryType(
    val title : String,
    val type: CategoryFilter
)

@Composable
fun TabCategories(tabActive : CategoryFilter, onChangeTab:(CategoryFilter) -> Unit) {
    val listType = listOf(
        CategoryType(title = "Chi tiêu", type = CategoryFilter.EXPENSE),
        CategoryType(title = "Thu nhập", type = CategoryFilter.INCOME),
        CategoryType(title = "Tất cả", type = CategoryFilter.ALL),
    )

    fun getColorTextActive(type : CategoryFilter) : Color {
        return if (tabActive == type) Color(0xFFFFFFFF) else Color(0xFF675DF9)
    }

    fun getColorBgActive(type : CategoryFilter) : Color {
        return if (tabActive == type) Color(0xFF675DF9) else Color(0xFFFFFFFF)
    }

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        listType.forEach {
            it ->
            Box(modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                . background(getColorBgActive(it.type))
                .padding(vertical = 8.dp)
                .clickable {
                    // Handle the click event here
                    onChangeTab(it.type)
                }
            ) {
                Text(text = it.title, modifier = Modifier.fillMaxWidth() , style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, color = getColorTextActive(it.type)))
            }
        }
    }
}
