package com.example.android_verticaltextview.vertical

import org.junit.Assert.assertEquals
import org.junit.Test

class VerticalTextLayoutTest {
    @Test
    fun codePointsKeepEmojiIntact() {
        assertEquals(listOf("a", "😀", "b"), "a😀b".toCodePointStrings())
    }

    @Test
    fun columnsSplitOnNewlinesAndDropEmptyLines() {
        val columns = splitVerticalColumns("床前\n\n明月")
        assertEquals(listOf(listOf("床", "前"), listOf("明", "月")), columns)
    }

    @Test
    fun poemKeepsFourColumnsInSourceOrder() {
        val poem = "床前明月光\n疑是地上霜\n举头望明月\n低头思故乡"
        val columns = splitVerticalColumns(poem)
        assertEquals(4, columns.size)
        assertEquals(listOf("床", "前", "明", "月", "光"), columns.first())
        assertEquals(listOf("低", "头", "思", "故", "乡"), columns.last())
    }
}
