// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.engine

import cz.homm3guide.content.Block
import cz.homm3guide.content.Confidence
import cz.homm3guide.content.LText
import cz.homm3guide.content.StorageBox
import cz.homm3guide.content.StorageProfile
import cz.homm3guide.content.StorageUnit

/** One thing to sort from the table before the boxes are packed. */
data class SweepItem(val id: String, val family: LText, val recognise: LText?, val box: LText?, val units: List<LText>, val confidence: Confidence)

data class PackItem(val id: String, val text: LText, val units: List<StorageUnit>)

data class PackList(val box: StorageBox, val confidence: Confidence, val items: List<PackItem>, val notes: List<Block>)

data class PutAwayPlan(val sweep: List<SweepItem>, val boxes: List<PackList>) {
    val ids: List<String> get() = sweep.map { it.id } + boxes.flatMap { box -> box.items.map { it.id } }
}

/** The reverse of the setup: first sort what is on the table, then pack the boxes from the bottom to the top. */
class PutAwayPlanner(private val profile: StorageProfile) {

    /** With a [setup] only its components and boxes are listed, otherwise everything. */
    fun plan(setup: SetupPlan?): PutAwayPlan {
        val used = setup?.parts?.flatMap { it.take }?.flatMap { it.places }?.map { it.family }?.distinct()
        val families = used ?: profile.families.filter { it.box != null }
        val sweep = families.map { family ->
            SweepItem(
                id = "sweep/${family.box ?: "-"}/${family.family}",
                family = family.title,
                recognise = family.recognise,
                box = profile.box(family.box)?.title,
                units = family.units.mapNotNull { profile.unit(it)?.title },
                confidence = family.confidence,
            )
        }.sortedBy { item -> profile.boxes.indexOfFirst { it.title == item.box }.let { if (it < 0) Int.MAX_VALUE else it } }
        val boxes = profile.packing.filter { order -> used == null || used.any { it.box == order.box } }.mapNotNull { order ->
            val box = profile.box(order.box) ?: return@mapNotNull null
            PackList(
                box = box,
                confidence = order.confidence,
                items = order.steps.mapIndexed { index, step -> PackItem("pack/${order.box}/$index", step.t, step.units.mapNotNull(profile::unit)) },
                notes = order.blocks,
            )
        }
        return PutAwayPlan(sweep, boxes)
    }
}
