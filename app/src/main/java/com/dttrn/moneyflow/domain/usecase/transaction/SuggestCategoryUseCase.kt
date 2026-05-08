package com.dttrn.moneyflow.domain.usecase.transaction

import com.dttrn.moneyflow.domain.model.Category
import com.dttrn.moneyflow.domain.repository.ICategoryRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SuggestCategoryUseCase @Inject constructor(
    private val categoryRepository: ICategoryRepository
) {
    private val keywordMap = mapOf(
        "cafe" to "Cafe",
        "coffee" to "Cafe",
        "highlands" to "Cafe",
        "trung nguyên" to "Cafe",
        "phúc long" to "Cafe",
        "the coffee" to "Cafe",
        "cơm" to "Ăn uống",
        "phở" to "Ăn uống",
        "bún" to "Ăn uống",
        "ăn" to "Ăn uống",
        "grab food" to "Ăn uống",
        "shopeefood" to "Ăn uống",
        "gofood" to "Ăn uống",
        "baemin" to "Ăn uống",
        "xăng" to "Di chuyển",
        "grab" to "Di chuyển",
        "taxi" to "Di chuyển",
        "xe" to "Di chuyển",
        "bus" to "Di chuyển",
        "parking" to "Di chuyển",
        "shopee" to "Mua sắm",
        "tiki" to "Mua sắm",
        "lazada" to "Mua sắm",
        "mua" to "Mua sắm",
        "điện" to "Tiện ích",
        "nước" to "Tiện ích",
        "internet" to "Tiện ích",
        "fpt" to "Tiện ích",
        "viettel" to "Tiện ích",
        "mobifone" to "Tiện ích",
        "thuốc" to "Sức khỏe",
        "bệnh viện" to "Sức khỏe",
        "khám" to "Sức khỏe",
        "phòng khám" to "Sức khỏe",
        "học" to "Giáo dục",
        "sách" to "Giáo dục",
        "netflix" to "Giải trí",
        "spotify" to "Giải trí",
        "game" to "Giải trí",
        "cinema" to "Giải trí",
        "movie" to "Giải trí",
    )

    suspend operator fun invoke(note: String): Category? {
        if (note.isBlank()) return null
        val noteLower = note.lowercase().trim()
        val matchedCategoryName = keywordMap.entries
            .firstOrNull { (keyword, _) -> noteLower.contains(keyword) }
            ?.value ?: return null

        return categoryRepository.getAllCategories().first()
            .firstOrNull { it.name == matchedCategoryName }
    }
}
