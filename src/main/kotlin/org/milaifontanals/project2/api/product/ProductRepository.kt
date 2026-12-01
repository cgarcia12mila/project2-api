package org.milaifontanals.project2.api.product

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ProductRepository : JpaRepository<Product, Long> {

    // Fetch the VAT rate in the same query to avoid N+1 queries
    @Query("select p from Product p join fetch p.vatRate order by p.id")
    fun findAllWithVat(): List<Product>

    @Query("select p from Product p join fetch p.vatRate where p.type = :type order by p.id")
    fun findAllByTypeWithVat(type: ProductType): List<Product>

    @Query("select p from Product p join fetch p.vatRate where p.id = :id")
    fun findByIdWithVat(id: Long): Product?
}