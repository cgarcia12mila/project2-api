package org.milaifontanals.project2.api.product

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.PrimaryKeyJoinColumn
import jakarta.persistence.Table

@Entity
@Table(name = "courses")
@PrimaryKeyJoinColumn(name = "product_id")
class Course(
    @Column(name = "duration_minutes", nullable = false)
    var durationMinutes: Int = 0
) : Product(ProductType.course)