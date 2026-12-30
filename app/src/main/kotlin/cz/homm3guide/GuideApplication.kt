// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.app.Application

class GuideApplication : Application() {
    val guide: Guide by lazy { Guide(this) }
}
