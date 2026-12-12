package com.example.android_verticaltextview.ui

import androidx.lifecycle.ViewModel
import com.example.android_verticaltextview.vertical.VerticalTextDirection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class DemoPage {
    BottomToTop,
    TopToBottom,
    Poem,
    Playground,
}

data class VerticalTextUiState(
    val page: DemoPage = DemoPage.BottomToTop,
    val customText: String = ORIGINAL_SAMPLE,
    val direction: VerticalTextDirection = VerticalTextDirection.BottomToTop,
    val gradient: Boolean = true,
)

class VerticalTextViewModel : ViewModel() {
    private val _state = MutableStateFlow(VerticalTextUiState())
    val state: StateFlow<VerticalTextUiState> = _state.asStateFlow()

    fun selectPage(page: DemoPage) {
        _state.update { it.copy(page = page) }
    }

    fun onCustomText(text: String) {
        _state.update { it.copy(customText = text) }
    }

    fun onDirection(direction: VerticalTextDirection) {
        _state.update { it.copy(direction = direction) }
    }

    fun onGradient(enabled: Boolean) {
        _state.update { it.copy(gradient = enabled) }
    }
}

/** Same string the 2014 activity built: each year plus two spaces. */
internal const val ORIGINAL_SAMPLE = "2011  2012  2013  2014"

internal const val POEM_SAMPLE = "床前明月光\n疑是地上霜\n举头望明月\n低头思故乡"
