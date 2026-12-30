// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import cz.homm3guide.data.AppLanguage
import cz.homm3guide.ui.GuideApp

/** The only activity. Everything else is drawn by Compose. */
class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(AppLanguage.applyTo(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val guide = (application as GuideApplication).guide
        setContent { GuideApp(guide) }
    }
}
