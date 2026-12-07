package com.example.reciperoulette

import android.app.Application
import com.google.firebase.database.FirebaseDatabase

class RecipeRouletteApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Keep a local copy of Firebase data so it works offline.
        // Must run once, before any other database call, which is why it's here.
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
    }
}