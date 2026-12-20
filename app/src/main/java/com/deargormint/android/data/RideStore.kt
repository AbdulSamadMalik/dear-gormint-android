package com.deargormint.android.data

import android.content.Context
import com.deargormint.android.model.RideSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import java.io.File

class RideStore(context: Context) {
    private val fileSystem = RideFileSystem(context.applicationContext.filesDir)

    private val _rides = MutableStateFlow<List<RideSummary>>(emptyList())
    val rides: StateFlow<List<RideSummary>> = _rides.asStateFlow()

    private val _persistenceError = MutableStateFlow<String?>(null)
    val persistenceError: StateFlow<String?> = _persistenceError.asStateFlow()

    val totalClaimed: Int
        get() = _rides.value.sumOf { it.protestTotal }

    val totalEvents: Int
        get() = _rides.value.sumOf { it.events.size }

    init {
        load()
    }

    @Synchronized
    fun add(ride: RideSummary) {
        _rides.value = listOf(ride) + _rides.value
        save()
    }

    fun ride(id: String): RideSummary? = _rides.value.firstOrNull { it.id == id }

    fun fileFor(relativePath: String): File = fileSystem.fileFor(relativePath)

    @Synchronized
    fun delete(ride: RideSummary) {
        _rides.value = _rides.value.filterNot { it.id == ride.id }
        fileSystem.fileFor("Rides/${ride.id}").deleteRecursively()
        save()
    }

    fun clearPersistenceError() {
        _persistenceError.value = null
    }

    private fun load() {
        runCatching {
            val file = summariesFile()
            if (!file.exists()) return
            val decoded = RideJson.decodeFromString<List<RideSummary>>(file.readText())
            _rides.value = decoded.sortedByDescending { it.startedAt }
        }.onFailure { error ->
            _persistenceError.value =
                "Could not load ride history: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    private fun save() {
        runCatching {
            val file = summariesFile()
            val temporary = File(file.parentFile, "rides.json.tmp")
            temporary.writeText(RideJson.encodeToString(_rides.value))
            if (!temporary.renameTo(file)) {
                file.writeText(temporary.readText())
                temporary.delete()
            }
            _persistenceError.value = null
        }.onFailure { error ->
            _persistenceError.value =
                "Could not save ride history: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    private fun summariesFile(): File = File(fileSystem.rootDirectory, "rides.json")
}
