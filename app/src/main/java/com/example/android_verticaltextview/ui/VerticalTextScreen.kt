package com.example.android_verticaltextview.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android_verticaltextview.R
import com.example.android_verticaltextview.vertical.VerticalText
import com.example.android_verticaltextview.vertical.VerticalTextArrangement
import com.example.android_verticaltextview.vertical.VerticalTextDirection

private val YearBrush = Brush.linearGradient(listOf(Color.Green, Color.Red))

private val SampleStyle = TextStyle(
    fontSize = 28.sp,
    lineHeight = 34.sp,
    fontWeight = FontWeight.Medium,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerticalTextScreen(
    viewModel: VerticalTextViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.compat_range),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PageChip(DemoPage.BottomToTop, R.string.page_bottom_to_top, state.page, viewModel)
                PageChip(DemoPage.TopToBottom, R.string.page_top_to_bottom, state.page, viewModel)
                PageChip(DemoPage.Poem, R.string.page_poem, state.page, viewModel)
                PageChip(DemoPage.Playground, R.string.page_playground, state.page, viewModel)
            }
            when (state.page) {
                DemoPage.BottomToTop -> RotateSample(
                    caption = stringResource(R.string.caption_bottom_to_top),
                    direction = VerticalTextDirection.BottomToTop,
                )
                DemoPage.TopToBottom -> RotateSample(
                    caption = stringResource(R.string.caption_top_to_bottom),
                    direction = VerticalTextDirection.TopToBottom,
                )
                DemoPage.Poem -> PoemSample()
                DemoPage.Playground -> Playground(state, viewModel)
            }
        }
    }
}

@Composable
private fun PageChip(
    page: DemoPage,
    labelRes: Int,
    selected: DemoPage,
    viewModel: VerticalTextViewModel,
) {
    FilterChip(
        selected = selected == page,
        onClick = { viewModel.selectPage(page) },
        label = { Text(stringResource(labelRes)) },
        modifier = Modifier.testTag("page_${page.name}"),
    )
}

@Composable
private fun RotateSample(
    caption: String,
    direction: VerticalTextDirection,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.sample_label),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SampleCard {
            CenterOrScroll {
                VerticalText(
                    text = ORIGINAL_SAMPLE,
                    direction = direction,
                    arrangement = VerticalTextArrangement.Rotate,
                    style = SampleStyle,
                    brush = YearBrush,
                    softWrap = false,
                    modifier = Modifier.testTag("vertical-sample"),
                )
            }
        }
    }
}

@Composable
private fun PoemSample() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.page_poem),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.caption_poem),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SampleCard(contentAlignment = Alignment.CenterHorizontally) {
            VerticalText(
                text = POEM_SAMPLE,
                arrangement = VerticalTextArrangement.Columns,
                direction = VerticalTextDirection.TopToBottom,
                style = SampleStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.testTag("vertical-sample"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Playground(
    state: VerticalTextUiState,
    viewModel: VerticalTextViewModel,
) {
    val previewRequester = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(state.customText, state.direction, state.gradient, imeBottom) {
        if (imeBottom > 0 && state.customText.isNotEmpty()) {
            previewRequester.bringIntoView()
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.caption_playground),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = state.customText,
            onValueChange = viewModel::onCustomText,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom-text"),
            label = { Text(stringResource(R.string.custom_text_label)) },
            minLines = 2,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
        )
        Text(
            text = stringResource(R.string.direction_label),
            style = MaterialTheme.typography.labelLarge,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = state.direction == VerticalTextDirection.BottomToTop,
                onClick = { viewModel.onDirection(VerticalTextDirection.BottomToTop) },
                label = { Text(stringResource(R.string.page_bottom_to_top)) },
                modifier = Modifier.testTag("direction-bottom"),
            )
            FilterChip(
                selected = state.direction == VerticalTextDirection.TopToBottom,
                onClick = { viewModel.onDirection(VerticalTextDirection.TopToBottom) },
                label = { Text(stringResource(R.string.page_top_to_bottom)) },
                modifier = Modifier.testTag("direction-top"),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gradient-switch")
                .toggleable(
                    value = state.gradient,
                    role = Role.Switch,
                    onValueChange = viewModel::onGradient,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.gradient_label),
                style = MaterialTheme.typography.bodyLarge,
            )
            Switch(
                checked = state.gradient,
                onCheckedChange = null,
            )
        }
        SampleCard(modifier = Modifier.bringIntoViewRequester(previewRequester)) {
            if (state.customText.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_preview),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                CenterOrScroll {
                    VerticalText(
                        text = state.customText,
                        direction = state.direction,
                        arrangement = VerticalTextArrangement.Rotate,
                        style = SampleStyle,
                        brush = if (state.gradient) YearBrush else null,
                        color = MaterialTheme.colorScheme.onSurface,
                        softWrap = false,
                        modifier = Modifier.testTag("vertical-sample"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CenterOrScroll(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .widthIn(min = maxWidth),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun SampleCard(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = contentAlignment,
        ) {
            content()
        }
    }
}
