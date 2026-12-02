package co.edu.ucaldas.holocron

import android.app.Application
import co.edu.ucaldas.holocron.data.remote.RetrofitClient
import co.edu.ucaldas.holocron.data.repository.StarWarsRepository

class HolocronApp : Application() {
    lateinit var repository: StarWarsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = StarWarsRepository(RetrofitClient.api)
    }
}