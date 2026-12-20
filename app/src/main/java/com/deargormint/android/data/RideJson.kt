package com.deargormint.android.data

import kotlinx.serialization.json.Json

internal val RideJson = Json {
    prettyPrint = true
    encodeDefaults = true
    ignoreUnknownKeys = true
    explicitNulls = false
}
