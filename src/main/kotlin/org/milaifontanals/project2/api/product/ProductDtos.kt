package org.milaifontanals.project2.api.product

import java.math.BigDecimal

data class VatResponse(
    val code: String,
    val ratePercent: BigDecimal
)

data class ProductResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val imageUrl: String?,
    val type: ProductType,
    val vat: VatResponse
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
    )
)