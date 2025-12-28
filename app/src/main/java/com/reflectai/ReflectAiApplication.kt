package com.reflectai

import android.app.Application

/**
 * ReflectAI Application Class
 * Local-first, privacy-focused reflection app
 */
class ReflectAiApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Worker scheduling requires DI - deferred to Phase 3
    }
}
