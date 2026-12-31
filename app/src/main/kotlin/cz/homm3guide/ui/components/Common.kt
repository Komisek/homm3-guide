// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.content.Tier
import cz.homm3guide.ui.icons.GuideIcons
import cz.homm3guide.ui.theme.LocalGameColors

/**
 * How much text fits into a line: the width of the screen in dp, as if the letters had their normal size. Most phones have
 * about 400; a small screen, large letters or both make it less.
 */
@Composable
@ReadOnlyComposable
fun lineWidth(): Float = LocalConfiguration.current.screenWidthDp / LocalDensity.current.fontScale

/** Below these values of [lineWidth], things that usually stand side by side stand below each other, so that no word has to break. */
const val SHORT_LINE = 335f
const val VERY_SHORT_LINE = 290f

/** One of our own pictograms. Without a [label] it is decoration and screen readers skip it. */
@Composable
fun GuideIcon(name: String, modifier: Modifier = Modifier, label: String? = null, size: Dp = 24.dp, tint: Color = LocalContentColor.current) {
    Icon(GuideIcons[name], contentDescription = label, modifier = modifier.size(size), tint = tint)
}

/** An icon on a soft round field, the sign of a list row. */
@Composable
fun IconBadge(name: String, modifier: Modifier = Modifier, muted: Boolean = false, tint: Color? = null) {
    val back = if (muted) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer
    val front = tint ?: if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer
    Box(modifier.size(42.dp).clip(CircleShape).background(back), contentAlignment = Alignment.Center) {
        GuideIcon(name, size = 24.dp, tint = front)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: @Composable (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        action?.invoke()
    }
}

/** The card that most content stands on. */
@Composable
fun Panel(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, color: Color? = null, content: @Composable ColumnScope.() -> Unit) {
    val colors = CardDefaults.cardColors(containerColor = color ?: MaterialTheme.colorScheme.surfaceContainerLow)
    val border = if (color == null) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)) else null
    val inside: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
    if (onClick == null) {
        Card(modifier.fillMaxWidth(), colors = colors, border = border, content = inside)
    } else {
        Card(onClick, modifier.fillMaxWidth(), colors = colors, border = border, content = inside)
    }
}

/** Czech names of units, places and terms are common nouns in lower case. A title starts with a capital letter all the same. */
fun String.asTitle(): String = replaceFirstChar { it.titlecase() }

/** A row of a list. With [onClick] it leads somewhere. */
@Composable
fun NavRow(
    title: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: String? = null,
    muted: Boolean = false,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    /** The numbers of a card. They stand at the end, or below the name where a line is short. */
    values: @Composable (() -> Unit)? = null,
) {
    val isShort = lineWidth() < SHORT_LINE
    Row(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
            .heightIn(min = 56.dp).padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (leading != null) leading() else if (icon != null) IconBadge(icon, muted = muted)
        Column(Modifier.weight(1f)) {
            Text(
                title.asTitle(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (isShort) values?.invoke()
        }
        if (!isShort) values?.invoke()
        trailing?.invoke()
    }
}

enum class BannerKind { INFO, CAUTION, RULING }

/** A coloured note. The icon and the words carry the meaning, the colour only helps. */
@Composable
fun Banner(text: String, modifier: Modifier = Modifier, kind: BannerKind = BannerKind.INFO, title: String? = null, onClick: (() -> Unit)? = null, extra: @Composable (ColumnScope.() -> Unit)? = null) {
    val scheme = MaterialTheme.colorScheme
    val (back, front, icon) = when (kind) {
        BannerKind.INFO -> Triple(scheme.tertiaryContainer, scheme.onTertiaryContainer, "note")
        BannerKind.CAUTION -> Triple(scheme.secondaryContainer, scheme.onSecondaryContainer, "question")
        BannerKind.RULING -> Triple(scheme.secondaryContainer, scheme.onSecondaryContainer, "faq")
    }
    val content: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GuideIcon(icon, size = 20.dp, tint = front, modifier = Modifier.padding(top = 1.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (title != null) Text(title, style = MaterialTheme.typography.titleSmall)
                if (text.isNotEmpty()) Text(richText(text), style = MaterialTheme.typography.bodyMedium)
                extra?.invoke(this)
            }
        }
    }
    if (onClick == null) {
        Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = back, contentColor = front, content = content)
    } else {
        Surface(onClick, modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = back, contentColor = front, content = content)
    }
}

/** A short label such as "3 players" or "not in your collection". */
@Composable
fun Tag(text: String, modifier: Modifier = Modifier, icon: String? = null, color: Color = MaterialTheme.colorScheme.surfaceVariant, onColor: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(
        modifier.clip(MaterialTheme.shapes.extraSmall).background(color).padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) GuideIcon(icon, size = 14.dp, tint = onColor)
        Text(text, style = MaterialTheme.typography.labelMedium, color = onColor)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagRow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
}

/** The star of a unit tier. The letter tells the tiers apart without colour. */
@Composable
fun TierStar(tier: Tier, modifier: Modifier = Modifier, size: Dp = 26.dp) {
    val label = stringResource(tierName(tier))
    // The letter belongs to the drawing: it grows with the star, not with the text size.
    val letter = with(LocalDensity.current) { (size * 0.42f).toSp() }
    Box(modifier.size(size).clearAndSetSemantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        GuideIcon("star-gold", size = size, tint = LocalGameColors.current.of(tier))
        Text(
            label.take(1),
            style = MaterialTheme.typography.labelSmall,
            fontSize = letter,
            lineHeight = letter,
            fontWeight = FontWeight.Bold,
            color = LocalGameColors.current.onTier,
        )
    }
}

fun tierName(tier: Tier): Int = when (tier) {
    Tier.BRONZE -> R.string.tier_bronze
    Tier.SILVER -> R.string.tier_silver
    Tier.GOLD -> R.string.tier_gold
    Tier.AZURE -> R.string.tier_azure
}

/** Minus, value, plus. Every tracker uses it. [label] is what a screen reader hears together with what is [shown]. */
@Composable
fun Stepper(
    value: Int,
    label: String,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
    min: Int = 0,
    max: Int = 999,
    big: Boolean = false,
    shown: String = "$value",
) {
    val less = stringResource(R.string.less, label)
    val more = stringResource(R.string.more_of, label)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        OutlinedIconButton(onClick = { onChange(-step) }, enabled = value > min, modifier = Modifier.size(48.dp)) {
            Text("−", style = MaterialTheme.typography.titleLarge, modifier = Modifier.clearAndSetSemantics { contentDescription = less })
        }
        Box(Modifier.padding(horizontal = 4.dp).size(width = 44.dp, height = 48.dp).semantics { contentDescription = "$label: $shown" }, contentAlignment = Alignment.Center) {
            Text(
                shown,
                style = if (big) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
        OutlinedIconButton(onClick = { onChange(step) }, enabled = value < max, modifier = Modifier.size(48.dp)) {
            Text("+", style = MaterialTheme.typography.titleLarge, modifier = Modifier.clearAndSetSemantics { contentDescription = more })
        }
    }
}

/** Chips of which one is chosen. With [none] the choice can also be taken back. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceChips(options: List<T>, selected: T?, label: @Composable (T) -> String, onSelect: (T?) -> Unit, modifier: Modifier = Modifier, none: Boolean = false, enabled: (T) -> Boolean = { true }) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (option in options) {
            FilterChip(
                selected = option == selected,
                enabled = enabled(option),
                onClick = { onSelect(if (none && option == selected) null else option) },
                label = { Text(label(option)) },
            )
        }
    }
}

/** A part that opens on demand. */
@Composable
fun Expandable(title: String, modifier: Modifier = Modifier, open: Boolean = false, subtitle: String? = null, icon: String? = null, key: String = title, content: @Composable ColumnScope.() -> Unit) {
    var isOpen by rememberSaveable(key) { mutableStateOf(open) }
    Expandable(title, isOpen, { isOpen = !isOpen }, modifier, subtitle, icon, content)
}

/**
 * The same with a state of the caller. Without [content] it is only the head: the caller puts what belongs to it into the list below, so that
 * long parts are drawn only as far as they are in view.
 */
@Composable
fun Expandable(title: String, isOpen: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, subtitle: String? = null, icon: String? = null, content: @Composable (ColumnScope.() -> Unit)? = null) {
    val state = stringResource(if (isOpen) R.string.expanded else R.string.collapsed)
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).semantics { stateDescription = state }.heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (icon != null) GuideIcon(icon, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(if (isOpen) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
        if (content != null) {
            AnimatedVisibility(isOpen) {
                Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
            }
        }
    }
}

/** How much of something is done. An empty line looks empty, also without colours. */
@Composable
fun ProgressLine(done: Int, total: Int, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { if (total == 0) 0f else done.toFloat() / total },
        modifier = modifier.fillMaxWidth(),
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        drawStopIndicator = {},
    )
}

/** Shown in place of an empty list. */
@Composable
fun EmptyNote(text: String, modifier: Modifier = Modifier, icon: String = "question") {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GuideIcon(icon, size = 36.dp, tint = MaterialTheme.colorScheme.outline)
        Text(text, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A name and its value on one line. */
@Composable
fun Fact(label: String, value: String, modifier: Modifier = Modifier) = Fact(label, modifier) { Text(value, style = MaterialTheme.typography.bodyMedium) }

/** A name and what belongs to it on one line, or below each other where a line is short. */
@Composable
fun Fact(label: String, modifier: Modifier = Modifier, value: @Composable () -> Unit) {
    val name = @Composable { place: Modifier -> Text(label, place, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    val whole = modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
    if (lineWidth() < VERY_SHORT_LINE) {
        Column(whole) {
            name(Modifier)
            value()
        }
    } else {
        Row(whole, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            name(Modifier.weight(0.42f))
            Box(Modifier.weight(0.58f)) { value() }
        }
    }
}
