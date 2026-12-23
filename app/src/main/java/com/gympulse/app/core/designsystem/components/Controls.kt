package com.gympulse.app.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Motion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Main call to action, sized for gloved / sweaty hands during a workout. Without an explicit
 * [containerColor] it is painted with the heat gradient and a soft top sheen: the one button of the
 * screen that the eye should find first.
 */
@Composable
fun BigActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
) {
    val haptics = rememberEvoHaptics()
    val extended = GymPulseTheme.extendedColors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.965f else 1f, Motion.snappy(), label = "button-scale")
    val shape = RoundedCornerShape(22.dp)
    val background: Modifier = when {
        !enabled -> Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
        containerColor == Color.Unspecified -> Modifier.background(Brush.horizontalGradient(extended.heat))
        else -> Modifier.background(containerColor)
    }
    val foreground = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        contentColor != Color.Unspecified -> contentColor
        containerColor == Color.Unspecified -> extended.onHeat
        else -> MaterialTheme.colorScheme.onPrimary
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .scale(scale)
            .clip(shape)
            .then(background)
            .drawWithContent {
                drawContent()
                if (enabled) {
                    drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent), endY = size.height * 0.55f))
                }
            }
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = foreground),
                enabled = enabled,
                role = Role.Button,
            ) {
                haptics.confirm()
                onClick()
            }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = foreground, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.titleLarge.copy(fontStyle = FontStyle.Italic, fontWeight = FontWeight.ExtraBold),
                color = foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Icon button that repeats its action while pressed, for fast value changes. */
@Composable
fun RepeatingIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val scope = rememberCoroutineScope()
    val haptics = rememberEvoHaptics()
    var repeatJob by remember { mutableStateOf<Job?>(null) }
    Box(
        modifier = modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.4f))
            .border(1.dp, GymPulseTheme.extendedColors.hairline, CircleShape)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
                onClick(label = contentDescription) { currentOnClick(); true }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        // Nothing fires on touch-down so that a scroll starting on the button changes no value.
                        var repeated = false
                        repeatJob = scope.launch {
                            delay(450)
                            repeated = true
                            while (true) {
                                currentOnClick()
                                haptics.tick()
                                delay(90)
                            }
                        }
                        val released = tryAwaitRelease()
                        repeatJob?.cancel()
                        if (released && !repeated) {
                            haptics.tick()
                            currentOnClick()
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.4f))
    }
}

/**
 * Value with -/+ controls; tapping the value opens a keyboard entry. With [onScrub], sliding a finger
 * sideways on the value changes it step by step with a haptic tick, like turning a dial.
 */
@Composable
fun NumberStepper(
    label: String,
    value: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onValueClick: () -> Unit,
    modifier: Modifier = Modifier,
    unit: String? = null,
    enabled: Boolean = true,
    onScrub: ((Int) -> Unit)? = null,
) {
    val haptics = rememberEvoHaptics()
    val currentScrub by rememberUpdatedState(onScrub)
    val density = LocalDensity.current
    val stepPx = with(density) { 22.dp.toPx() }
    var scrubbing by remember { mutableStateOf(false) }
    val valueScale by animateFloatAsState(if (scrubbing) 1.12f else 1f, Motion.bouncy(), label = "scrub-scale")
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label.uppercase(), style = GymPulseTextStyles.Eyebrow, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RepeatingIconButton(Icons.Rounded.Remove, "Diminuer $label", onDecrement, enabled = enabled)
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .then(
                        if (onScrub != null && enabled) {
                            Modifier.pointerInput(Unit) {
                                var accumulated = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        accumulated = 0f
                                        scrubbing = true
                                    },
                                    onDragEnd = { scrubbing = false },
                                    onDragCancel = { scrubbing = false },
                                ) { change, amount ->
                                    change.consume()
                                    accumulated += amount
                                    while (accumulated >= stepPx) {
                                        accumulated -= stepPx
                                        currentScrub?.invoke(1)
                                        haptics.scrub()
                                    }
                                    while (accumulated <= -stepPx) {
                                        accumulated += stepPx
                                        currentScrub?.invoke(-1)
                                        haptics.scrub()
                                    }
                                }
                            }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(enabled = enabled, role = Role.Button, onClickLabel = "Saisir $label", onClick = onValueClick)
                    .padding(vertical = 4.dp)
                    .semantics(mergeDescendants = true) { stateDescription = "$value ${unit.orEmpty()}" },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    value,
                    style = MaterialTheme.typography.displaySmall.merge(TabularNumbers),
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.scale(valueScale),
                    color = if (scrubbing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                if (unit != null || onScrub != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onScrub != null) {
                            Icon(Icons.Rounded.ChevronLeft, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        }
                        if (unit != null) {
                            Text(unit, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (onScrub != null) {
                            Icon(Icons.Rounded.ChevronRight, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
            RepeatingIconButton(Icons.Rounded.Add, "Augmenter $label", onIncrement, enabled = enabled)
        }
    }
}

/** Keyboard entry for a numeric value. Returns null input as empty text. */
@Composable
fun NumberInputDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    decimal: Boolean = true,
    suffix: String? = null,
    supportingText: String? = null,
    validate: (String) -> Boolean = { true },
) {
    var field by remember { mutableStateOf(TextFieldValue(initialValue, TextRange(0, initialValue.length))) }
    val focusRequester = remember { FocusRequester() }
    val valid = validate(field.text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = field,
                onValueChange = { field = it },
                singleLine = true,
                isError = !valid,
                suffix = suffix?.let { { Text(it) } },
                supportingText = supportingText?.let { { Text(it) } },
                textStyle = MaterialTheme.typography.headlineMedium.merge(TabularNumbers),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (valid) onConfirm(field.text) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(field.text) }, enabled = valid) { Text("Valider") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    dismissLabel: String = "Annuler",
    icon: ImageVector? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = icon?.let { { Icon(it, contentDescription = null) } },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel) } },
    )
}

/** Top bar for secondary screens, with a back arrow. */
@Composable
fun EvoTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleLarge)
                if (subtitle != null) {
                    Text(subtitle, maxLines = 1, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        navigationIcon = { if (onBack != null) BackButton(onBack) },
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

/** Round back button with a tonal background, easier to spot than a bare arrow. */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier.padding(start = 4.dp),
        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour") }
}

@Composable
fun CenteredTopBar(title: String, onBack: (() -> Unit)?, actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {}) {
    CenterAlignedTopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { if (onBack != null) BackButton(onBack) },
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    // The text lives here: when it round-trips through an asynchronous state holder, a stale echo
    // resets the field and makes the cursor jump while typing.
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(query)) }
    TextField(
        value = text,
        onValueChange = {
            text = it
            if (it.text != query) onQueryChange(it.text)
        },
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
            if (text.text.isNotEmpty()) {
                IconButton(onClick = {
                    text = TextFieldValue("")
                    onQueryChange("")
                }) { Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche") }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Horizontal single choice selector with pill-shaped options. */
@Composable
fun <T> PillSelector(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 0.dp),
) {
    val haptics = rememberEvoHaptics()
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                onClick = {
                    if (!isSelected) haptics.tick()
                    onSelect(option)
                },
                shape = CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (isSelected) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                border = if (isSelected) null else BorderStroke(1.dp, GymPulseTheme.extendedColors.hairline),
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .semantics { stateDescription = if (isSelected) "Sélectionné" else "Non sélectionné" },
            ) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(label(option), style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}
