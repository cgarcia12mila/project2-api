package org.milaifontanals.project2.api.common.error

class ProductNotFoundException(id: Long) : RuntimeException("Product $id not found")