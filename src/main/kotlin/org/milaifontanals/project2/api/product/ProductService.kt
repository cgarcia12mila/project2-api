package org.milaifontanals.project2.api.product

import org.milaifontanals.project2.api.common.error.ProductNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ProductService(
    private val productRepository: ProductRepository
) {
    fun findAll(filter: ProductFilter): List<ProductResponse> {
        filter.validate()
        return productRepository.findAll(ProductSpecifications.filter(filter))
            .map { it.toResponse() }
    }

    fun findById(id: Long): ProductResponse {
        val product = productRepository.findByIdWithVat(id)
            ?: throw ProductNotFoundException(id)
        return product.toResponse()
    }
}