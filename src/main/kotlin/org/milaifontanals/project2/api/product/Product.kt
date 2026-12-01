package org.milaifontanals.project2.api.product

import jakarta.persistence.*
import org.milaifontanals.project2.api.vat.VatRate
import java.math.BigDecimal

@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.JOINED)
abstract class Product(
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var type: ProductType = ProductType.course
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0

    @Column(nullable = false, length = 150)
    var name: String = ""

    @Column(columnDefinition = "TEXT")
    var description: String? = null

    @Column(nullable = false, precision = 10, scale = 2)
    var price: BigDecimal = BigDecimal.ZERO

    @Column(name = "image_url", length = 500)
    var imageUrl: String? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vat_rate_id", nullable = false)
    var vatRate: VatRate? = null
}