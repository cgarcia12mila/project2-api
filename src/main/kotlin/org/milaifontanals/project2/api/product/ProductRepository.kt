package org.milaifontanals.project2.api.product

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ProductRepository : JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Query("select p from Product p join fetch p.vatRate where p.id = :id")
    fun findByIdWithVat(id: Long): Product?
}