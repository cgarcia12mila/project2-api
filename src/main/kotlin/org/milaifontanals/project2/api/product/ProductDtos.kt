package org.milaifontanals.project2.api.product

import java.math.BigDecimal
import java.math.RoundingMode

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
    val priceWithVat: BigDecimal,
    val imageUrl: String?,
    val type: ProductType,
    val vat: VatResponse,
    val details: ProductDetails
)

fun Product.toResponse(): ProductResponse {
    val rate = vatRate!!
    return ProductResponse(
        id = id,
        name = name,
        description = description,
        price = price,
        priceWithVat = price.add(calculateVat(price, rate.ratePercent)),
        imageUrl = imageUrl,
        type = type,
        vat = VatResponse(
            code = vatRate!!.code,
            ratePercent = vatRate!!.ratePercent
        ),
        details = toDetails()
    )
}

private val ONE_HUNDRED = BigDecimal("100")

fun calculateVat(amount: BigDecimal, ratePercent: BigDecimal): BigDecimal =
    amount.multiply(ratePercent).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP)

fun Product.toDetails(): ProductDetails = when (this) {
    is Course -> CourseDetails(durationMinutes)
    is Book -> BookDetails(editorial, isbn)
    is ManufacturedProduct -> ManufacturedDetails(weightGrams, lengthCm, widthCm, heightCm)
    is Material -> MaterialDetails(weightGrams)
    else -> error("Unknown product subtype: ${this::class.qualifiedName}")
}