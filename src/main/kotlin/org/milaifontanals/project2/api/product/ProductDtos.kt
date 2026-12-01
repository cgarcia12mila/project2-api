package org.milaifontanals.project2.api.product

import java.math.BigDecimal

data class VatResponse(
    val code: String,
    val ratePercent: BigDecimal
)

sealed interface ProductDetails

data class CourseDetails(
    val durationMinutes: Int
) : ProductDetails

data class BookDetails(
    val editorial: String,
    val isbn: String
) : ProductDetails

data class ManufacturedDetails(
    val weightGrams: BigDecimal,
    val lengthCm: BigDecimal,
    val widthCm: BigDecimal,
    val heightCm: BigDecimal
) : ProductDetails

data class MaterialDetails(
    val weightGrams: BigDecimal
) : ProductDetails

data class ProductResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val imageUrl: String?,
    val type: ProductType,
    val vat: VatResponse,
    val details: ProductDetails
)

fun Product.toResponse() = ProductResponse(
    id = id,
    name = name,
    description = description,
    price = price,
    imageUrl = imageUrl,
    type = type,
    vat = VatResponse(
        code = vatRate!!.code,
        ratePercent = vatRate!!.ratePercent
    ),
    details = toDetails()
)

fun Product.toDetails(): ProductDetails = when (this) {
    is Course -> CourseDetails(durationMinutes)
    is Book -> BookDetails(editorial, isbn)
    is ManufacturedProduct -> ManufacturedDetails(weightGrams, lengthCm, widthCm, heightCm)
    is Material -> MaterialDetails(weightGrams)
    else -> error("Unknown product subtype: ${this::class.qualifiedName}")
}