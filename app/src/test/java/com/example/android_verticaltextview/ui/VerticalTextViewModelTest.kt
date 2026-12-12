package com.example.android_verticaltextview.ui

import com.example.android_verticaltextview.vertical.VerticalTextDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class VerticalTextViewModelTest {
    @Test
    fun editsStayInState() {
        val viewModel = VerticalTextViewModel()
        viewModel.selectPage(DemoPage.Playground)
        viewModel.onCustomText("甲乙")
        viewModel.onDirection(VerticalTextDirection.TopToBottom)
        viewModel.onGradient(false)

        val state = viewModel.state.value
        assertEquals(DemoPage.Playground, state.page)
        assertEquals("甲乙", state.customText)
        assertEquals(VerticalTextDirection.TopToBottom, state.direction)
        assertFalse(state.gradient)
    }

    @Test
    fun startsOnTheOriginalBottomToTopSample() {
        val state = VerticalTextViewModel().state.value
        assertEquals(DemoPage.BottomToTop, state.page)
        assertEquals(ORIGINAL_SAMPLE, state.customText)
        assertEquals(VerticalTextDirection.BottomToTop, state.direction)
    }
}
