package org.milaifontanals.project2.api.product

import org.milaifontanals.project2.api.common.error.ProductNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ProductService(
    private val productRepository: ProductRepository
) {
    fun findAll(type: ProductType?): List<ProductResponse> {
        val products = if (type == null)
            productRepository.findAllWithVat()
        else
            productRepository.findAllByTypeWithVat(type)

        return products.map { it.toResponse() }
    }

    fun findById(id: Long): ProductResponse {
        val product = productRepository.findByIdWithVat(id)
            ?: throw ProductNotFoundException(id)
        return product.toResponse()
    }
}