// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.play

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import cz.homm3guide.R
import cz.homm3guide.engine.Difficulty

@Composable
fun difficultyName(difficulty: Difficulty): String = stringResource(
    when (difficulty) {
        Difficulty.EASY -> R.string.difficulty_easy
        Difficulty.NORMAL -> R.string.difficulty_normal
        Difficulty.HARD -> R.string.difficulty_hard
        Difficulty.IMPOSSIBLE -> R.string.difficulty_impossible
    },
)
