package com.addonstudio.ai

import android.app.Application
import com.addonstudio.ai.di.AppContainer

class AddonStudioApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
