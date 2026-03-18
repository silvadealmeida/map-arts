package manoellribeiro.dev.martp.core.data.network.maplibre.models

sealed class MaplibreMapStyle(val id: String) {
    object DarkV2: MaplibreMapStyle("streets-v2-dark")
}

