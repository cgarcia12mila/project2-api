package org.milaifontanals.project2.api.product

import jakarta.persistence.criteria.Predicate
import org.milaifontanals.project2.api.vat.VatRate
import org.springframework.data.jpa.domain.Specification

object ProductSpecifications {

    fun filter(type: ProductType?, name: String?): Specification<Product> =
        Specification { root, query, cb ->
            val predicates = mutableListOf<Predicate>()

            type?.let {
                predicates += cb.equal(root.get<ProductType>("type"), it)
            }

            name?.trim()?.takeIf { it.isNotEmpty() }?.let {
                val pattern = "%${escapeLike(it.lowercase())}%"
                predicates += cb.like(cb.lower(root.get("name")), pattern, '!')
            }

            // Avoid N+1 queries when mapping the VAT rate
            root.fetch<Product, VatRate>("vatRate")
            query.orderBy(cb.asc(root.get<Long>("id")))

            cb.and(*predicates.toTypedArray())
        }

    // Escape LIKE wildcards so user input matches literally
    private fun escapeLike(input: String): String =
        input.replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_")
}