package org.milaifontanals.project2.api.product

import org.milaifontanals.project2.api.common.error.InvalidFilterException
import org.milaifontanals.project2.api.vat.VatCode
import java.math.BigDecimal

enum class SortField(val property: String) {
    ID("id"), NAME("name"), PRICE("price")
}

data class ProductSort(val field: SortField, val descending: Boolean)

data class ProductFilter(
    val type: ProductType? = null,
    val name: String? = null,
    val vatCode: VatCode? = null,
    val minPrice: BigDecimal? = null,
    val maxPrice: BigDecimal? = null,
    val minDurationMinutes: Int? = null,
    val maxDurationMinutes: Int? = null,
    val minWeightGrams: BigDecimal? = null,
    val maxWeightGrams: BigDecimal? = null,
    val editorial: String? = null,
    val isbn: String? = null,
    val sort: ProductSort? = null
) {

    fun validate() {
        checkRange("minPrice", "maxPrice", minPrice, maxPrice)
        checkRange("minWeightGrams", "maxWeightGrams", minWeightGrams, maxWeightGrams)
        checkRange(
            "minDurationMinutes", "maxDurationMinutes",
            minDurationMinutes?.toBigDecimal(), maxDurationMinutes?.toBigDecimal()
        )

        if (minDurationMinutes != null || maxDurationMinutes != null) {
            requireType("Duration filters", ProductType.course)
        }
        if (minWeightGrams != null || maxWeightGrams != null) {
            requireType("Weight filters", ProductType.manufactured, ProductType.material)
        }
        if (editorial != null) requireType("editorial", ProductType.book)
        if (isbn != null) requireType("isbn", ProductType.book)
    }

    private fun checkRange(minName: String, maxName: String, min: BigDecimal?, max: BigDecimal?) {
        if ((min != null && min.signum() < 0) || (max != null && max.signum() < 0)) {
            throw InvalidFilterException("$minName and $maxName must not be negative")
        }
        if (min != null && max != null && min > max) {
            throw InvalidFilterException("$minName must not be greater than $maxName")
        }
    }

    private fun requireType(filter: String, vararg allowed: ProductType) {
        if (type !in allowed) {
            val expected = allowed.joinToString(" or ") { "type=$it" }
            throw InvalidFilterException("$filter requires $expected")
        }
    }

    companion object {
        // Accepts "field,direction", for example "price,desc"
        fun parseSort(raw: String): ProductSort {
            val parts = raw.split(",")
            if (parts.size != 2) {
                throw InvalidFilterException("sort must have the form field,direction")
            }
            val field = SortField.entries.firstOrNull {
                it.name.equals(parts[0].trim(), ignoreCase = true)
            } ?: throw InvalidFilterException("sort field must be one of: id, name, price")

            val descending = when (parts[1].trim().lowercase()) {
                "asc" -> false
                "desc" -> true
                else -> throw InvalidFilterException("sort direction must be asc or desc")
            }
            return ProductSort(field, descending)
        }
    }
}