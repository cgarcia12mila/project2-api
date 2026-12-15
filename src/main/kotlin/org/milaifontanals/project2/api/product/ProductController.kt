package org.milaifontanals.project2.api.product

import io.swagger.v3.oas.annotations.Hidden
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import org.milaifontanals.project2.api.vat.VatCode
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.view.RedirectView
import java.math.BigDecimal

@RestController
@RequestMapping("/api/products")
class ProductController(
    private val productService: ProductService
) {
    @Hidden
    @GetMapping("/")
    fun listRedirect(): RedirectView =
        RedirectView("/api/products").apply { setPropagateQueryParams(true) }

    @Hidden
    @GetMapping("/{id}/")
    fun getRedirect(@PathVariable id: Long): RedirectView =
        RedirectView("/api/products/$id")

    @Hidden
    @GetMapping("/{id}/image/")
    fun iamgeRedirect(@PathVariable id: Long): RedirectView =
        RedirectView("/api/products/$id/image")

    @GetMapping
    @Operation(
        summary = "List products",
        description = """
Returns the products that match every supplied filter (combined with AND). Results are sorted by `sort`, with ties broken by `id` ascending.

**Course filters** require `type=course`: `minDurationMinutes`, `maxDurationMinutes`.

**Weight filters** require `type=manufactured` or `type=material`: `minWeightGrams`, `maxWeightGrams`.

**Book filters** require `type=book`: `editorial`, `isbn`.

A type-specific filter sent without its matching `type` returns `400`.
        """
    )
    fun list(
        @Parameter(description = "Only products of this type. Required by the course, weight, and book filters.")
        @RequestParam(required = false) type: ProductType?,

        @Parameter(description = "Case-insensitive partial match on the name.")
        @RequestParam(required = false) name: String?,

        @Parameter(description = "Only products with this VAT code.")
        @RequestParam(required = false) vatCode: VatCode?,

        @Parameter(description = "Price greater than or equal to this value.")
        @RequestParam(required = false) minPrice: BigDecimal?,

        @Parameter(description = "Price less than or equal to this value.")
        @RequestParam(required = false) maxPrice: BigDecimal?,

        @Parameter(description = "Course only (`type=course`). Duration greater than or equal to this value, in minutes.")
        @RequestParam(required = false) minDurationMinutes: Int?,

        @Parameter(description = "Course only (`type=course`). Duration less than or equal to this value, in minutes.")
        @RequestParam(required = false) maxDurationMinutes: Int?,

        @Parameter(description = "Manufactured or material only (`type=manufactured` or `type=material`). Weight greater than or equal to this value, in grams.")
        @RequestParam(required = false) minWeightGrams: BigDecimal?,

        @Parameter(description = "Manufactured or material only (`type=manufactured` or `type=material`). Weight less than or equal to this value, in grams.")
        @RequestParam(required = false) maxWeightGrams: BigDecimal?,

        @Parameter(description = "Book only (`type=book`). Case-insensitive partial match on the publisher.")
        @RequestParam(required = false) editorial: String?,

        @Parameter(description = "Book only (`type=book`). Exact ISBN match.")
        @RequestParam(required = false) isbn: String?,

        @Parameter(description = "Sort as `field,direction`. Fields: `id`, `name`, `price`. Directions: `asc`, `desc`.")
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

    @GetMapping("/{id}")
    @Operation(summary = "Get one product", description = "Returns one product with its type-specific `details`.")
    fun get(
        @Parameter(description = "Product ID.", example = "1")
        @PathVariable id: Long
    ): ProductResponse =
        productService.findById(id)

    @GetMapping("/{id}/image", produces = [MediaType.IMAGE_PNG_VALUE])
    @Operation(
        summary = "Get a product's image",
        description = "Returns the specified product's image."
    )
    fun getImage(
        @Parameter(description = "Product ID.", example = "1")
        @PathVariable id: Long
    ): ResponseEntity<Resource> {
        val resource = ClassPathResource("static/images/products/$id.png")

        if (!resource.exists() || !resource.isReadable)
            return ResponseEntity.notFound().build()

        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(resource)
    }
}