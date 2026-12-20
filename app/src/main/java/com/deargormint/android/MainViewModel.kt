package com.deargormint.android

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.deargormint.android.data.RideStore
import com.deargormint.android.data.SettingsStore
import com.deargormint.android.service.RideSessionController

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val store = RideStore(application)
    val settings = SettingsStore(application)
    val session = RideSessionController(application, store)

    override fun onCleared() {
        session.release()
        super.onCleared()
    }
}
