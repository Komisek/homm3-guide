// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import cz.homm3guide.ui.boxes.BoxScreen
import cz.homm3guide.ui.boxes.BoxesHome
import cz.homm3guide.ui.boxes.CatalogueScreen
import cz.homm3guide.ui.boxes.ComponentScreen
import cz.homm3guide.ui.boxes.FindScreen
import cz.homm3guide.ui.boxes.GapsScreen
import cz.homm3guide.ui.boxes.PlaceScreen
import cz.homm3guide.ui.boxes.ProfileScreen
import cz.homm3guide.ui.boxes.SectionScreen
import cz.homm3guide.ui.boxes.TrayScreen
import cz.homm3guide.ui.more.AboutScreen
import cz.homm3guide.ui.more.LibrariesScreen
import cz.homm3guide.ui.more.LicenceScreen
import cz.homm3guide.ui.more.MoreHome
import cz.homm3guide.ui.more.ProductsScreen
import cz.homm3guide.ui.more.SettingsScreen
import cz.homm3guide.ui.more.SourcesScreen
import cz.homm3guide.ui.nav.Route
import cz.homm3guide.ui.pictures.PicturesScreen
import cz.homm3guide.ui.play.CombatScreen
import cz.homm3guide.ui.play.GameScreen
import cz.homm3guide.ui.play.GuardsScreen
import cz.homm3guide.ui.play.NewGameScreen
import cz.homm3guide.ui.play.PlayHome
import cz.homm3guide.ui.play.PutAwayScreen
import cz.homm3guide.ui.play.ScoreScreen
import cz.homm3guide.ui.play.SetupScreen
import cz.homm3guide.ui.play.TradeScreen
import cz.homm3guide.ui.rules.ArticleScreen
import cz.homm3guide.ui.rules.FaqList
import cz.homm3guide.ui.rules.FaqScreen
import cz.homm3guide.ui.rules.GlossaryScreen
import cz.homm3guide.ui.rules.GroupScreen
import cz.homm3guide.ui.rules.HeroList
import cz.homm3guide.ui.rules.HeroScreen
import cz.homm3guide.ui.rules.LocationList
import cz.homm3guide.ui.rules.LocationScreen
import cz.homm3guide.ui.rules.RulesHome
import cz.homm3guide.ui.rules.RulingList
import cz.homm3guide.ui.rules.RulingScreen
import cz.homm3guide.ui.rules.SymbolsScreen
import cz.homm3guide.ui.rules.TilesScreen
import cz.homm3guide.ui.rules.TownList
import cz.homm3guide.ui.rules.TownScreen
import cz.homm3guide.ui.rules.UnitList
import cz.homm3guide.ui.rules.UnitScreen
import cz.homm3guide.ui.scenarios.BattlefieldScreen
import cz.homm3guide.ui.scenarios.CampaignList
import cz.homm3guide.ui.scenarios.CampaignScreen
import cz.homm3guide.ui.scenarios.ScenarioList
import cz.homm3guide.ui.scenarios.ScenarioScreen
import cz.homm3guide.ui.scenarios.TournamentScreen
import cz.homm3guide.ui.scenarios.TutorialScreen
import cz.homm3guide.ui.search.SearchScreen

/** Which screen belongs to which route. */
fun NavGraphBuilder.rulesScreens() {
    composable<Route.Rules> { RulesHome() }
    composable<Route.Group> { GroupScreen(it.toRoute<Route.Group>().id) }
    composable<Route.Article> { ArticleScreen(it.toRoute<Route.Article>().id) }
    composable<Route.Rulings> { RulingList() }
    composable<Route.Ruling> { RulingScreen(it.toRoute<Route.Ruling>().id) }
    composable<Route.Faq> { FaqList() }
    composable<Route.FaqEntry> { FaqScreen(it.toRoute<Route.FaqEntry>().id) }
    composable<Route.Glossary> { GlossaryScreen(it.toRoute<Route.Glossary>().term) }
    composable<Route.Symbols> { SymbolsScreen(it.toRoute<Route.Symbols>().id) }
    composable<Route.Units> { UnitList() }
    composable<Route.UnitCard> { UnitScreen(it.toRoute<Route.UnitCard>().id) }
    composable<Route.Heroes> { HeroList() }
    composable<Route.Hero> { HeroScreen(it.toRoute<Route.Hero>().id) }
    composable<Route.Towns> { TownList() }
    composable<Route.Town> { TownScreen(it.toRoute<Route.Town>().faction) }
    composable<Route.Locations> { LocationList() }
    composable<Route.Location> { LocationScreen(it.toRoute<Route.Location>().id) }
    composable<Route.Tiles> { TilesScreen(it.toRoute<Route.Tiles>().id) }
    composable<Route.Search> { SearchScreen(it.toRoute<Route.Search>().text) }
}

fun NavGraphBuilder.playScreens() {
    composable<Route.Play> { PlayHome() }
    composable<Route.NewGame> { NewGameScreen(it.toRoute<Route.NewGame>().scenario) }
    composable<Route.Setup> { SetupScreen() }
    composable<Route.Game> { GameScreen() }
    composable<Route.Combat> { CombatScreen() }
    composable<Route.Guards> { GuardsScreen() }
    composable<Route.Trade> { TradeScreen() }
    composable<Route.Score> { ScoreScreen() }
    composable<Route.PutAway> { PutAwayScreen() }
}

fun NavGraphBuilder.scenarioScreens() {
    composable<Route.Scenarios> { ScenarioList() }
    composable<Route.Scenario> { ScenarioScreen(it.toRoute<Route.Scenario>().id) }
    composable<Route.Campaigns> { CampaignList() }
    composable<Route.Campaign> { CampaignScreen(it.toRoute<Route.Campaign>().id) }
    composable<Route.Battlefield> { BattlefieldScreen() }
    composable<Route.Tournament> { TournamentScreen() }
    composable<Route.Tutorial> { TutorialScreen() }
}

fun NavGraphBuilder.boxScreens() {
    composable<Route.Boxes> { BoxesHome() }
    composable<Route.Box> { BoxScreen(it.toRoute<Route.Box>().id) }
    composable<Route.Place> { PlaceScreen(it.toRoute<Route.Place>().id) }
    composable<Route.Component> { ComponentScreen(it.toRoute<Route.Component>().family) }
    composable<Route.Tray> { entry -> entry.toRoute<Route.Tray>().let { TrayScreen(it.id, it.code) } }
    composable<Route.FindComponent> { FindScreen() }
    composable<Route.Catalogue> { CatalogueScreen() }
    composable<Route.CatalogueSection> { SectionScreen(it.toRoute<Route.CatalogueSection>().id) }
    composable<Route.Gaps> { GapsScreen() }
    composable<Route.Profile> { ProfileScreen() }
}

fun NavGraphBuilder.moreScreens() {
    composable<Route.More> { MoreHome() }
    composable<Route.Settings> { SettingsScreen() }
    composable<Route.Pictures> { PicturesScreen() }
    composable<Route.Products> { ProductsScreen() }
    composable<Route.Sources> { SourcesScreen() }
    composable<Route.About> { AboutScreen() }
    composable<Route.Libraries> { LibrariesScreen() }
    composable<Route.Licence> { LicenceScreen(it.toRoute<Route.Licence>().name) }
}
