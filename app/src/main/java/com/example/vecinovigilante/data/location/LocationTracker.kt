package com.example.vecinovigilante.data.location

interface LocationTracker {
    suspend fun getCurrentLocation(): Pair<Double, Double>?
}
