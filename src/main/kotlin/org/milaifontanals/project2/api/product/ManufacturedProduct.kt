package org.milaifontanals.project2.api.product

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.PrimaryKeyJoinColumn
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "manufactured_products")
@PrimaryKeyJoinColumn(name = "product_id")
class ManufacturedProduct(
    @Column(name = "weight_grams", nullable = false, precision = 10, scale = 2)
    var weightGrams: BigDecimal = BigDecimal.ZERO,

    @Column(name = "length_cm", nullable = false, precision = 8, scale = 2)
    var lengthCm: BigDecimal = BigDecimal.ZERO,

    @Column(name = "width_cm", nullable = false, precision = 8, scale = 2)
    var widthCm: BigDecimal = BigDecimal.ZERO,

    @Column(name = "height_cm", nullable = false, precision = 8, scale = 2)
    var heightCm: BigDecimal = BigDecimal.ZERO
) : Product(ProductType.manufactured)