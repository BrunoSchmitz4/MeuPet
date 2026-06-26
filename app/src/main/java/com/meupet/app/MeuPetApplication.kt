package com.meupet.app
import android.app.Application
import com.google.firebase.FirebaseApp
import com.meupet.app.database.AppDatabase
class MeuPetApplication : Application() {
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
