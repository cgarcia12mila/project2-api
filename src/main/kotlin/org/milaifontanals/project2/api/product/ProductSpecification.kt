package org.milaifontanals.project2.api.product

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.Expression
import jakarta.persistence.criteria.Predicate
import jakarta.persistence.criteria.Root
import org.milaifontanals.project2.api.vat.VatRate
import org.springframework.data.jpa.domain.Specification
import java.math.BigDecimal

object ProductSpecifications {

    fun filter(f: ProductFilter): Specification<Product> =
        Specification { root, query, cb ->
            val predicates = mutableListOf<Predicate>()

            f.type?.let {
                predicates += cb.equal(root.get<ProductType>("type"), it)
            }

            f.name?.trim()?.takeIf { it.isNotEmpty() }?.let {
                predicates += containsIgnoreCase(cb, root.get<String>("name"), it)
            }

            f.vatCode?.let {
                predicates += cb.equal(root.get<VatRate>("vatRate").get<String>("code"), it.name)
            }

            f.minPrice?.let {
                predicates += cb.greaterThanOrEqualTo(root.get<BigDecimal>("price"), it)
            }
            f.maxPrice?.let {
                predicates += cb.lessThanOrEqualTo(root.get<BigDecimal>("price"), it)
            }

            f.minDurationMinutes?.let {
                predicates += cb.greaterThanOrEqualTo(durationPath(root, cb), it)
            }
            f.maxDurationMinutes?.let {
                predicates += cb.lessThanOrEqualTo(durationPath(root, cb), it)
            }

            f.type?.let { weightPath(root, cb, it) }?.let { weight ->
                f.minWeightGrams?.let { predicates += cb.greaterThanOrEqualTo(weight, it) }
                f.maxWeightGrams?.let { predicates += cb.lessThanOrEqualTo(weight, it) }
            }

            f.editorial?.trim()?.takeIf { it.isNotEmpty() }?.let {
                predicates += containsIgnoreCase(
                    cb, cb.treat(root, Book::class.java).get<String>("editorial"), it
                )
            }
            f.isbn?.trim()?.takeIf { it.isNotEmpty() }?.let {
                predicates += cb.equal(cb.treat(root, Book::class.java).get<String>("isbn"), it)
            }

            // Avoid N+1 queries when mapping the VAT rate
            root.fetch<Product, VatRate>("vatRate")

            val sort = f.sort ?: ProductSort(SortField.ID, descending = false)
            val sortPath = root.get<Any>(sort.field.property)
            query.orderBy(
                if (sort.descending) cb.desc(sortPath) else cb.asc(sortPath),
                cb.asc(root.get<Long>("id")) // stable tie-breaker
            )

            cb.and(*predicates.toTypedArray())
        }

    private fun durationPath(root: Root<Product>, cb: CriteriaBuilder): Expression<Int> =
        cb.treat(root, Course::class.java).get<Int>("durationMinutes")

    private fun weightPath(
        root: Root<Product>,
        cb: CriteriaBuilder,
        type: ProductType
    ): Expression<BigDecimal>? = when (type) {
        ProductType.manufactured -> cb.treat(root, ManufacturedProduct::class.java).get<BigDecimal>("weightGrams")
        ProductType.material -> cb.treat(root, Material::class.java).get<BigDecimal>("weightGrams")
        else -> null
    }

    private fun containsIgnoreCase(
        cb: CriteriaBuilder,
        path: Expression<String>,
        text: String
    ): Predicate =
        cb.like(cb.lower(path), "%${escapeLike(text.lowercase())}%", '!')

    // Escape LIKE wildcards so user input matches literally
    private fun escapeLike(input: String): String =
        input.replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_")
}