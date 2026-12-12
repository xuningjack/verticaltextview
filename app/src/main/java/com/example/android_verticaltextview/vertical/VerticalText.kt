package com.example.android_verticaltextview.vertical

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * How a string is turned into vertical text.
 *
 * [Rotate] is the 2014 `VerticalTextView`: the run is measured as a normal
 * horizontal line, then the whole line is rotated. [Columns] stacks one
 * Unicode code point per line and orders columns from right to left.
 */
enum class VerticalTextArrangement {
    Rotate,
    Columns,
}

/**
 * Where the first character sits.
 *
 * [BottomToTop] matches the original demo (`android:gravity="bottom"`):
 * the start of the string is at the bottom. [TopToBottom] matches the
 * original view when gravity was anything else.
 */
enum class VerticalTextDirection {
    BottomToTop,
    TopToBottom,
}

/**
 * Vertical text for Compose.
 *
 * [brush] is painted along the unrotated run, so after a -90° turn the
 * gradient still travels from the first character to the last. The original
 * view used a 100px green-to-red shader and then clamped; this brush covers
 * the whole run, so a longer string does not collapse to a solid tail color.
 */
@Composable
fun VerticalText(
    text: String,
    modifier: Modifier = Modifier,
    arrangement: VerticalTextArrangement = VerticalTextArrangement.Rotate,
    direction: VerticalTextDirection = VerticalTextDirection.BottomToTop,
    style: TextStyle = TextStyle.Default,
    color: Color = Color.Unspecified,
    brush: Brush? = null,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    columnSpacing: Dp = 12.dp,
    charSpacing: Dp = 2.dp,
) {
    val resolvedStyle = when {
        brush != null -> style.merge(TextStyle(brush = brush))
        color != Color.Unspecified -> style.merge(TextStyle(color = color))
        else -> style
    }
    when (arrangement) {
        VerticalTextArrangement.Rotate -> RotatedVerticalText(
            text = text,
            modifier = modifier,
            direction = direction,
            style = resolvedStyle,
            softWrap = softWrap,
            overflow = overflow,
        )
        VerticalTextArrangement.Columns -> ColumnVerticalText(
            text = text,
            modifier = modifier,
            direction = direction,
            style = resolvedStyle,
            columnSpacing = columnSpacing,
            charSpacing = charSpacing,
        )
    }
}

@Composable
private fun RotatedVerticalText(
    text: String,
    modifier: Modifier,
    direction: VerticalTextDirection,
    style: TextStyle,
    softWrap: Boolean,
    overflow: TextOverflow,
) {
    val rotation = when (direction) {
        VerticalTextDirection.TopToBottom -> 90f
        VerticalTextDirection.BottomToTop -> -90f
    }
    Layout(
        modifier = modifier.clearAndSetSemantics { contentDescription = text },
        content = {
            Text(
                text = text,
                style = style,
                softWrap = softWrap,
                overflow = overflow,
                modifier = Modifier.graphicsLayer { rotationZ = rotation },
            )
        },
    ) { measurables, constraints ->
        // The line is measured on its side: the vertical slot's height is the
        // line's width, and the slot's width is the line's height.
        // softWrap uses the vertical slot as the line length. With wrapping off,
        // measure the whole run, including hard line breaks, so a bounded parent
        // width cannot clip lines inside Text. Callers that pass a finite max
        // width should scroll; the reported size stays inside constraints.
        val childConstraints = if (softWrap) {
            Constraints(
                maxWidth = constraints.maxHeight,
                maxHeight = constraints.maxWidth,
            )
        } else {
            Constraints()
        }
        val placeable = measurables.first().measure(childConstraints)
        val layoutWidth = placeable.height.coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = placeable.width.coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(layoutWidth, layoutHeight) {
            // graphicsLayer rotates around the child's center. Park that center
            // on the center of the swapped box; both +90° and -90° then land
            // inside the box, with the string start at the top or the bottom.
            val x = (layoutWidth - placeable.width) / 2
            val y = (layoutHeight - placeable.height) / 2
            placeable.place(x, y)
        }
    }
}

@Composable
private fun ColumnVerticalText(
    text: String,
    modifier: Modifier,
    direction: VerticalTextDirection,
    style: TextStyle,
    columnSpacing: Dp,
    charSpacing: Dp,
) {
    val columns = remember(text, direction) {
        splitVerticalColumns(text).map { column ->
            if (direction == VerticalTextDirection.BottomToTop) column.asReversed() else column
        }
    }
    val glyphSize = if (style.fontSize == TextUnit.Unspecified) 16.sp else style.fontSize
    val glyphWidth = with(LocalDensity.current) { glyphSize.toDp() }
    if (columns.isEmpty()) {
        Box(modifier.clearAndSetSemantics { contentDescription = text })
        return
    }
    // Force LTR so asReversed() keeps the first column on the right.
    // A normal Row would mirror again when the locale is RTL.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.clearAndSetSemantics { contentDescription = text },
            horizontalArrangement = Arrangement.spacedBy(columnSpacing),
            verticalAlignment = Alignment.Top,
        ) {
            columns.asReversed().forEach { column ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(charSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    column.forEach { glyph ->
                        Text(
                            text = glyph,
                            style = style,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.width(glyphWidth),
                        )
                    }
                }
            }
        }
    }
}

/** Splits [text] on `\n`. Each line becomes code points in source order. */
internal fun splitVerticalColumns(text: String): List<List<String>> =
    text.split('\n')
        .filter { it.isNotEmpty() }
        .map { it.toCodePointStrings() }

internal fun String.toCodePointStrings(): List<String> {
    if (isEmpty()) return emptyList()
    val result = ArrayList<String>(length)
    var index = 0
    while (index < length) {
        val codePoint = codePointAt(index)
        result += String(Character.toChars(codePoint))
        index += Character.charCount(codePoint)
    }
    return result
}
