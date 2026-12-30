// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.content

/** Decides what the owned products mean for a piece of content. An empty selection means "no filter". */
class ProductFilter(private val owned: Set<String>) {

    /** For content that names the products it belongs to: it fits when at least one of them is owned. */
    fun fits(products: List<String>): Boolean = owned.isEmpty() || products.isEmpty() || products.any { it in owned }

    fun fits(product: String?): Boolean = owned.isEmpty() || product == null || product in owned

    /** For a scenario: the required products that are missing. */
    fun missing(required: List<String>): List<String> = if (owned.isEmpty()) emptyList() else required.filter { it !in owned }
}
