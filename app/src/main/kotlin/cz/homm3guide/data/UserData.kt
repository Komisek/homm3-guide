// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.data

import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.UserPlace
import cz.homm3guide.engine.CampaignProgress
import cz.homm3guide.engine.CardValues
import cz.homm3guide.engine.RulingChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Everything the user has chosen or recorded, except the running game. */
data class UserData(
    val settings: Settings = Settings(),
    val rulings: Map<String, RulingChoice> = emptyMap(),
    val places: List<UserPlace> = emptyList(),
    val campaigns: Map<String, CampaignProgress> = emptyMap(),
    val ownProfile: StorageProfile? = null,
    /** Pack sides that the user copied from their own cards, by unit. */
    val packValues: Map<String, CardValues> = emptyMap(),
) {
    companion object {
        fun of(settings: SettingsStore, user: UserStore): Flow<UserData> =
            combine(settings.settings, user.rulings, user.places, user.campaigns, user.ownProfile, ::UserData)
                .combine(user.packValues) { data, packs -> data.copy(packValues = packs) }
    }
}
