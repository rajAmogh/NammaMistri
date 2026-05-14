package com.example.nammamistri

import android.app.Application
import com.example.nammamistri.data.db.NammaMistriDatabase

class NammaMistriApplication : Application() {
    val database: NammaMistriDatabase by lazy {
        NammaMistriDatabase.getInstance(this)
    }
}
