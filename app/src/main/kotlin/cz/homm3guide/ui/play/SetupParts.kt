// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.ContentRepository
import cz.homm3guide.engine.LineKind
import cz.homm3guide.engine.PlannedLine
import cz.homm3guide.engine.PlannedStep
import cz.homm3guide.engine.PlannedTake
import cz.homm3guide.ui.LocalGuide
import cz.homm3guide.ui.boxes.TakeRow
import cz.homm3guide.ui.components.Banner
import cz.homm3guide.ui.components.BannerKind
import cz.homm3guide.ui.components.Bullet
import cz.homm3guide.ui.components.CitedText
import cz.homm3guide.ui.components.GuideIcon
import cz.homm3guide.ui.drawings.CaptionedDrawing
import cz.homm3guide.ui.pictures.Figures
import cz.homm3guide.ui.pictures.PictureHint
import cz.homm3guide.ui.scenarios.ScenarioMaps
import cz.homm3guide.ui.text

// What a step of the setup shows: its rules, the parts to take, and where they go. The setup list and the page of the Introduction Scenario use it.

/** Rules are plain bullets. What belongs to this very game stands out. */
@Composable
fun StepLines(lines: List<PlannedLine>) {
    for (line in lines) {
        val value = text(line.text)
        val cites = listOfNotNull(line.cite)
        when (line.kind) {
            LineKind.GENERAL -> Bullet(value, cites = cites)
            LineKind.VALUE -> Bullet(value, cites = cites, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
            LineKind.SCENARIO -> Marked("map", stringResource(R.string.form_scenario)) { CitedText(value, cites) }
            LineKind.MISSING -> Marked("question", stringResource(R.string.unknown)) { CitedText(value, cites, style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) }
            LineKind.WARNING -> Banner("", kind = BannerKind.CAUTION) { CitedText(value, cites, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun Marked(icon: String, label: String, content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GuideIcon(icon, label = label, tint = MaterialTheme.colorScheme.primary, size = 18.dp, modifier = Modifier.padding(top = 2.dp))
        content()
    }
}

/** What to take. With several players, the parts below each name need no [heading]. */
@Composable
fun StepTakes(take: List<PlannedTake>, heading: Boolean = true) {
    if (take.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (heading) StepHeading(stringResource(R.string.step_take))
        for (item in take) TakeRow(item)
    }
}

/** Where the parts go: our drawings [ids], or the map of the scenario for the word "map". */
@Composable
fun StepDrawings(ids: List<String>, scenario: String?, players: Int?, maxWidth: Dp = 520.dp, heading: Boolean = true) {
    val content = LocalGuide.current.content
    val title = scenario?.let(content::scenarioHead)?.title
    val drawings = ids.filter { it != MAP || scenario in content.maps }
    if (drawings.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (heading) StepHeading(stringResource(R.string.step_place))
        for (id in drawings) {
            if (id == MAP) ScenarioMaps(scenario!!, title.orEmpty(), players = players, hint = false) else CaptionedDrawing(id, maxWidth = maxWidth)
        }
    }
}

@Composable
private fun StepHeading(title: String) = Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

/** What the books show for this step, and with [hint] the way to the pictures when some are missing. */
@Composable
fun StepFigures(step: PlannedStep, scenario: String?, hint: Boolean = true) {
    val content = LocalGuide.current.content
    val place = figuresOf(step.id)
    Figures(place)
    if (hint) PictureHint(step.pictures(content, scenario) + content.figures[place].orEmpty().map { it.pic })
}

private const val MAP = "map"

/** The steps of the Introduction Scenario have the figures of its booklet. */
private fun figuresOf(step: String) = if (step.startsWith("tutorial/")) "tutorial/s" + step.removePrefix("tutorial/") else "setup/$step"

/** All pictures that a step would like to show. Of a Unit card with the Pack side up, its official side is enough. */
private fun PlannedStep.pictures(content: ContentRepository, scenario: String?): List<String> {
    val maps = if (parts.any { MAP in it.draw }) content.maps[scenario].orEmpty().map { it.pic } else emptyList()
    return (parts.flatMap { it.take }.flatMap { it.parts }.map { it.instead ?: it.pic } + maps).distinct()
}
