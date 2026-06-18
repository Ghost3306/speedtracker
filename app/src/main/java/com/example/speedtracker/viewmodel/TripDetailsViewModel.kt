package com.example.speedtracker.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.speedtracker.data.entity.TripWithPoints
import com.example.speedtracker.data.repository.TripRepository
import com.example.speedtracker.util.TripExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripDetailsUiState(
    val tripWithPoints: TripWithPoints? = null,
    val playbackIndex: Int = 0,
    val isPlaying: Boolean = false,
    val playbackSpeed: Int = 1,
    val errorMessage: String? = null
)

@HiltViewModel
class TripDetailsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val repository: TripRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val tripId: Long = checkNotNull(savedStateHandle["tripId"])
    private val playbackState = MutableStateFlow(PlaybackState())
    private var playbackJob: Job? = null

    val uiState: StateFlow<TripDetailsUiState> = repository.observeTripWithPoints(tripId)
        .combine(playbackState) { trip, playback ->
            val lastIndex = (trip?.points?.lastIndex ?: 0).coerceAtLeast(0)
            TripDetailsUiState(
                tripWithPoints = trip,
                playbackIndex = playback.index.coerceIn(0, lastIndex),
                isPlaying = playback.isPlaying,
                playbackSpeed = playback.speed
            )
        }
        .catch { emit(TripDetailsUiState(errorMessage = it.message ?: "Unable to load trip")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripDetailsUiState())

    fun playOrPause(pointCount: Int) {
        if (pointCount <= 1) return
        if (playbackState.value.isPlaying) {
            pausePlayback()
        } else {
            startPlayback(pointCount)
        }
    }

    fun fastForward(pointCount: Int) {
        val nextSpeed = when (playbackState.value.speed) {
            1 -> 2
            2 -> 4
            else -> 8
        }
        playbackState.value = playbackState.value.copy(speed = nextSpeed)
        if (playbackState.value.isPlaying) startPlayback(pointCount)
    }

    fun restartPlayback(pointCount: Int) {
        pausePlayback()
        playbackState.value = playbackState.value.copy(index = 0)
        if (pointCount > 1) startPlayback(pointCount)
    }

    fun shareCsv(onIntentReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val trip = repository.getTripWithPoints(tripId) ?: return@launch
            val file = TripExporter.createCsv(context, trip)
            onIntentReady(Intent.createChooser(TripExporter.shareIntent(context, file), "Share trip CSV"))
        }
    }

    override fun onCleared() {
        playbackJob?.cancel()
        super.onCleared()
    }

    private fun startPlayback(pointCount: Int) {
        playbackJob?.cancel()
        val current = playbackState.value
        val startIndex = if (current.index >= pointCount - 1) 0 else current.index
        playbackState.value = current.copy(index = startIndex, isPlaying = true)

        playbackJob = viewModelScope.launch {
            while (playbackState.value.index < pointCount - 1) {
                delay((1_000L / playbackState.value.speed).coerceAtLeast(125L))
                playbackState.value = playbackState.value.copy(index = playbackState.value.index + 1)
            }
            playbackState.value = playbackState.value.copy(isPlaying = false)
        }
    }

    private fun pausePlayback() {
        playbackJob?.cancel()
        playbackState.value = playbackState.value.copy(isPlaying = false)
    }

    private data class PlaybackState(
        val index: Int = 0,
        val isPlaying: Boolean = false,
        val speed: Int = 1
    )
}
