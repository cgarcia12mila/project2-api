package org.milaifontanals.project2.api.product

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.PrimaryKeyJoinColumn
import jakarta.persistence.Table

@Entity
@Table(name = "books")
@PrimaryKeyJoinColumn(name = "product_id")
class Book(
    @Column(nullable = false, length = 150)
    var editorial: String = "",

    @Column(nullable = false, unique = true, length = 20)
    var isbn: String = ""
) : Product(ProductType.book)