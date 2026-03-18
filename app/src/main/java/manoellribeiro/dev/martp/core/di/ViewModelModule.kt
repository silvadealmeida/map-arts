package manoellribeiro.dev.martp.core.di

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Binds
import dagger.Component.Factory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ActivityContext
import manoellribeiro.dev.martp.core.data.local.daos.MapArtsDao
import manoellribeiro.dev.martp.core.data.network.maplibre.MaplibreApiService
import manoellribeiro.dev.martp.core.data.repositories.MartpRepository
import manoellribeiro.dev.martp.core.services.ConnectivityService
import manoellribeiro.dev.martp.core.services.LocationService

@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {

    @Provides
    fun bindsMartpRepository(
        mapArtsDao: MapArtsDao,
        maplibreApiService: MaplibreApiService,
        connectivityService: ConnectivityService
    ): MartpRepository {
        return MartpRepository(
            mapArtDao = mapArtsDao,
            connectivityService = connectivityService,
            maplibreApiService = maplibreApiService
        )
    }

    @Provides
    fun providesLocationService(fusedLocationProviderClient: FusedLocationProviderClient): LocationService {
        return LocationService(fusedLocationProviderClient)
    }

}