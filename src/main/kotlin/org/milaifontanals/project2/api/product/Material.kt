package org.milaifontanals.project2.api.product

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.PrimaryKeyJoinColumn
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "materials")
@PrimaryKeyJoinColumn(name = "product_id")
class Material(
    @Column(name = "weight_grams", nullable = false, precision = 10, scale = 2)
    var weightGrams: BigDecimal = BigDecimal.ZERO
) : Product(ProductType.material)