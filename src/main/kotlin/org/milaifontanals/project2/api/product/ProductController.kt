package org.milaifontanals.project2.api.product

import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/products")
class ProductController(
    private val productService: ProductService
) {
    // GET /api/products
    // GET /api/products?type=book
    @GetMapping
    fun list(@RequestParam(required = false) type: ProductType?): List<ProductResponse> =
        productService.findAll(type)

    // GET /api/products/{id}
    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ProductResponse =
        productService.findById(id)
}