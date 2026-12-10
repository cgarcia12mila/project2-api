package org.milaifontanals.project2.api.product

import org.milaifontanals.project2.api.vat.VatCode
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/api/products")
class ProductController(
    private val productService: ProductService
) {
    // GET /api/products?type=book&name=torn
    // GET /api/products?vatCode=REDUCED&sort=price,desc
    // GET /api/products?type=course&minDurationMinutes=120&maxDurationMinutes=480
    // GET /api/products?type=material&minWeightGrams=100&maxWeightGrams=1000
    // GET /api/products?type=book&isbn=978-84-000-0001-1
    @GetMapping
    fun list(
        @RequestParam(required = false) type: ProductType?,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) vatCode: VatCode?,
        @RequestParam(required = false) minPrice: BigDecimal?,
        @RequestParam(required = false) maxPrice: BigDecimal?,
        @RequestParam(required = false) minDurationMinutes: Int?,
        @RequestParam(required = false) maxDurationMinutes: Int?,
        @RequestParam(required = false) minWeightGrams: BigDecimal?,
        @RequestParam(required = false) maxWeightGrams: BigDecimal?,
        @RequestParam(required = false) editorial: String?,
        @RequestParam(required = false) isbn: String?,
        @RequestParam(required = false) sort: String?
    ): List<ProductResponse> =
        productService.findAll(
            ProductFilter(
                type = type,
                name = name,
                vatCode = vatCode,
                minPrice = minPrice,
                maxPrice = maxPrice,
                minDurationMinutes = minDurationMinutes,
                maxDurationMinutes = maxDurationMinutes,
                minWeightGrams = minWeightGrams,
                maxWeightGrams = maxWeightGrams,
                editorial = editorial,
                isbn = isbn,
                sort = sort?.let { ProductFilter.parseSort(it) }
            )
        )

    // GET /api/products/{id}
    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ProductResponse =
        productService.findById(id)
}