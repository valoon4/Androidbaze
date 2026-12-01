package com.lernova.app

import android.app.Application
import com.lernova.app.data.LernovaDatabase

class LernovaApplication : Application() {
    val database by lazy { LernovaDatabase.open(this) }
}
