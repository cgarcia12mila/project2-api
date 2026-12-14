package org.milaifontanals.project2.api.product

import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertEquals

class ProductVatTest {

    @Test
    fun `calculates general VAT`() {
        assertEquals(BigDecimal("25.20"), calculateVat(BigDecimal("120.00"), BigDecimal("21.00")))
    }

    @Test
    fun `calculates super reduced VAT`() {
        assertEquals(BigDecimal("1.14"), calculateVat(BigDecimal("28.50"), BigDecimal("4.00")))
    }

    @Test
    fun `rounds half up to two decimals`() {
        // 14.50 * 21% = 3.045 -> 3.05
        assertEquals(BigDecimal("3.05"), calculateVat(BigDecimal("14.50"), BigDecimal("21.00")))
    }
}