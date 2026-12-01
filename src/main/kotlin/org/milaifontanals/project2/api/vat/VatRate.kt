package org.milaifontanals.project2.api.vat

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "vat_rates")
class VatRate(
    @Id
    val id: Int = 0,

    @Column(nullable = false, unique = true, length = 20)
    val code: String = "",

    @Column(name = "rate_percent", nullable = false, precision = 5, scale = 2)
    val ratePercent: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false, length = 100)
    val description: String = ""
)