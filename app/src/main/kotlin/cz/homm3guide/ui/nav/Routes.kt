// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.nav

import kotlinx.serialization.Serializable

/** All places in the app. Arguments are ids of the content, so every route survives a restart of the process. */
@Serializable
sealed interface Route {
    // The five tabs
    @Serializable data object Play : Route
    @Serializable data object Rules : Route
    @Serializable data object Scenarios : Route
    @Serializable data object Boxes : Route
    @Serializable data object More : Route

    // Rules
    @Serializable data class Group(val id: String) : Route
    @Serializable data class Article(val id: String) : Route
    @Serializable data object Rulings : Route
    @Serializable data class Ruling(val id: String) : Route
    @Serializable data object Faq : Route
    @Serializable data class FaqEntry(val id: String) : Route
    @Serializable data class Glossary(val term: String? = null) : Route
    @Serializable data class Symbols(val id: String? = null) : Route
    @Serializable data object Units : Route
    @Serializable data class UnitCard(val id: String) : Route
    @Serializable data object Heroes : Route
    @Serializable data class Hero(val id: String) : Route
    @Serializable data object Towns : Route
    @Serializable data class Town(val faction: String) : Route
    @Serializable data object Locations : Route
    @Serializable data class Location(val id: String) : Route
    @Serializable data class Tiles(val id: String? = null) : Route
    @Serializable data class Search(val text: String = "") : Route

    // Scenarios
    @Serializable data class Scenario(val id: String) : Route
    @Serializable data object Campaigns : Route
    @Serializable data class Campaign(val id: String) : Route
    @Serializable data object Battlefield : Route
    @Serializable data object Tournament : Route
    @Serializable data object Tutorial : Route

    // Play
    @Serializable data class NewGame(val scenario: String? = null) : Route
    @Serializable data object Setup : Route
    @Serializable data object Game : Route
    @Serializable data object Combat : Route
    @Serializable data object Guards : Route
    @Serializable data object Trade : Route
    @Serializable data object Score : Route
    @Serializable data object PutAway : Route

    // Boxes
    @Serializable data class Box(val id: String) : Route
    @Serializable data class Place(val id: String) : Route
    @Serializable data class Component(val family: String) : Route
    /** A tray for models; [code] marks one compartment. */
    @Serializable data class Tray(val id: String, val code: String? = null) : Route
    @Serializable data object FindComponent : Route
    @Serializable data object Catalogue : Route
    @Serializable data class CatalogueSection(val id: String) : Route
    @Serializable data object Gaps : Route
    @Serializable data object Profile : Route

    // More
    @Serializable data object Settings : Route
    @Serializable data object Pictures : Route
    @Serializable data object Products : Route
    @Serializable data object Sources : Route
    @Serializable data object About : Route
    @Serializable data object Libraries : Route
    /** The full text of a licence, see [cz.homm3guide.data.LegalText]. */
    @Serializable data class Licence(val name: String) : Route
}
