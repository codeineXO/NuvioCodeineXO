package com.nuvio.app.features.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Observes whether [id]/[type] is saved in the active library source (for poster markers). */
@Composable
fun rememberIsInLibrary(id: String, type: String): Boolean {
    val flow = remember(id, type) {
        LibraryRepository.uiState
            .map { LibraryRepository.isSaved(id, type) }
            .distinctUntilChanged()
    }
    val initial = remember(id, type) { LibraryRepository.isSaved(id, type) }
    val isSaved by flow.collectAsStateWithLifecycle(initialValue = initial)
    return isSaved
}
