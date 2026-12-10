package org.milaifontanals.project2.api.product

import org.milaifontanals.project2.api.common.error.InvalidFilterException
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertFailsWith

class ProductFilterTest {

    @Test
    fun `rejects minPrice greater than maxPrice`() {
        val filter = ProductFilter(minPrice = BigDecimal("50"), maxPrice = BigDecimal("10"))
        assertFailsWith<InvalidFilterException> { filter.validate() }
    }

    @Test
    fun `rejects duration filter without type course`() {
        val filter = ProductFilter(type = ProductType.book, minDurationMinutes = 60)
        assertFailsWith<InvalidFilterException> { filter.validate() }
    }

    @Test
    fun `rejects weight filter for courses`() {
        val filter = ProductFilter(type = ProductType.course, minWeightGrams = BigDecimal("10"))
        assertFailsWith<InvalidFilterException> { filter.validate() }
    }

    @Test
    fun `rejects unknown sort field`() {
        assertFailsWith<InvalidFilterException> { ProductFilter.parseSort("description,asc") }
    }

    @Test
    fun `accepts valid sort`() {
        val sort = ProductFilter.parseSort("price,desc")
        kotlin.test.assertEquals(SortField.PRICE, sort.field)
        kotlin.test.assertTrue(sort.descending)
    }
}