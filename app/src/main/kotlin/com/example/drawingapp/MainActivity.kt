package com.example.drawingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Stroke(
    val points: List<Point>,
    val color: Color,
    val strokeWidth: Float
)

data class Point(val x: Float, val y: Float)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DrawingApp()
        }
    }
}

@Composable
fun DrawingApp() {
    // State for strokes
    val strokes = remember { mutableStateListOf<Stroke>() }
    val history = remember { mutableStateListOf<List<Stroke>>() }
    var currentBrushColor by remember { mutableStateOf(Color.Black) }
    var currentBrushSize by remember { mutableStateOf(5f) }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                // Tool Panel
                ToolPanel(
                    brushColor = currentBrushColor,
                    onBrushColorChanged = { currentBrushColor = it },
                    brushSize = currentBrushSize,
                    onBrushSizeChanged = { currentBrushSize = it },
                    onClearCanvas = { strokes.clear(); history.clear() },
                    onUndo = {
                        if (strokes.isNotEmpty()) {
                            history.add(strokes.toList())
                            strokes.removeAt(strokes.size - 1)
                        }
                    },
                    onRedo = {
                        if (history.isNotEmpty()) {
                            strokes.addAll(history.removeAt(history.size - 1))
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Drawing Canvas
                DrawingCanvas(
                    strokes = strokes,
                    currentBrushColor = currentBrushColor,
                    currentBrushSize = currentBrushSize,
                    onStrokeAdded = { newStroke ->
                        strokes.add(newStroke)
                        history.clear()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.White)
                        .clip(shape = RoundedCornerShape(8.dp))
                )
            }
        }
    }
}

@Composable
fun ToolPanel(
    brushColor: Color,
    onBrushColorChanged: (Color) -> Unit,
    brushSize: Float,
    onBrushSizeChanged: (Float) -> Unit,
    onClearCanvas: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showColorPicker by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Brush Size Control
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Brush Size: ${brushSize.toInt()}",
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                Slider(
                    value = brushSize,
                    onValueChange = onBrushSizeChanged,
                    valueRange = 1f..50f,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Brush Color Control
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Brush Color",
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Color preview box
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(brushColor)
                    )

                    // Quick color buttons
                    ColorButton(
                        color = Color.Black,
                        isSelected = brushColor == Color.Black,
                        onClick = { onBrushColorChanged(Color.Black) }
                    )
                    ColorButton(
                        color = Color.Red,
                        isSelected = brushColor == Color.Red,
                        onClick = { onBrushColorChanged(Color.Red) }
                    )
                    ColorButton(
                        color = Color.Blue,
                        isSelected = brushColor == Color.Blue,
                        onClick = { onBrushColorChanged(Color.Blue) }
                    )
                    ColorButton(
                        color = Color.Green,
                        isSelected = brushColor == Color.Green,
                        onClick = { onBrushColorChanged(Color.Green) }
                    )

                    Button(
                        onClick = { showColorPicker = !showColorPicker },
                        modifier = Modifier.wrapContentSize()
                    ) {
                        Text("More")
                    }
                }

                if (showColorPicker) {
                    ColorPickerGrid(onColorSelected = { color ->
                        onBrushColorChanged(color)
                        showColorPicker = false
                    })
                }
            }

            // Control Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onUndo,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Undo")
                }
                Button(
                    onClick = onRedo,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Redo")
                }
                Button(
                    onClick = onClearCanvas,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear")
                }
            }
        }
    }
}

@Composable
fun ColorButton(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (isSelected) {
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Transparent)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp)
        ) {
            if (isSelected) {
                Text("✓", color = Color.White, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun ColorPickerGrid(onColorSelected: (Color) -> Unit) {
    val colors = listOf(
        Color.Black, Color.White, Color.Gray,
        Color.Red, Color.Green, Color.Blue,
        Color.Yellow, Color.Cyan, Color.Magenta,
        Color(0xFFFF6B6B), Color(0xFF4ECDC4), Color(0xFF45B7D1),
        Color(0xFFFFA07A), Color(0xFF98D8C8), Color(0xFFF7DC6F)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        for (i in colors.indices step 3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (j in 0..2) {
                    if (i + j < colors.size) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors[i + j])
                                .pointerInput(Unit) {
                                    detectDragGestures { _, _ -> }
                                }
                        ) {
                            Button(
                                onClick = { onColorSelected(colors[i + j]) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {}
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun DrawingCanvas(
    strokes: List<Stroke>,
    currentBrushColor: Color,
    currentBrushSize: Float,
    onStrokeAdded: (Stroke) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentStroke by remember { mutableStateOf<MutableList<Point>>(mutableListOf()) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(currentBrushColor, currentBrushSize) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentStroke = mutableListOf(Point(offset.x, offset.y))
                    },
                    onDrag = { change, _ ->
                        currentStroke = (currentStroke + Point(change.position.x, change.position.y)).toMutableList()
                    },
                    onDragEnd = {
                        if (currentStroke.isNotEmpty()) {
                            onStrokeAdded(
                                Stroke(
                                    points = currentStroke.toList(),
                                    color = currentBrushColor,
                                    strokeWidth = currentBrushSize
                                )
                            )
                            currentStroke = mutableListOf()
                        }
                    }
                )
            }
    ) {
        // Draw all previous strokes
        for (stroke in strokes) {
            drawStroke(stroke)
        }

        // Draw current stroke being drawn
        if (currentStroke.isNotEmpty()) {
            drawStroke(
                Stroke(
                    points = currentStroke,
                    color = currentBrushColor,
                    strokeWidth = currentBrushSize
                )
            )
        }
    }
}

fun DrawScope.drawStroke(stroke: Stroke) {
    if (stroke.points.size < 2) return

    for (i in 0 until stroke.points.size - 1) {
        val start = stroke.points[i]
        val end = stroke.points[i + 1]

        drawLine(
            color = stroke.color,
            start = androidx.compose.ui.geometry.Offset(start.x, start.y),
            end = androidx.compose.ui.geometry.Offset(end.x, end.y),
            strokeWidth = stroke.strokeWidth,
            cap = StrokeCap.Round
        )
    }
}
