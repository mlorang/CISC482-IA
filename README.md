# CISC482-IA

Individual Assignment repo for CISC482: a simple finger-drawing app for Android built with Kotlin and Jetpack Compose.

## What the app does

Draw on a white canvas by dragging your finger (or mouse in the emulator). A tool panel above the canvas lets you change the brush and fix mistakes.

| Control | What it does |
|---|---|
| **Brush Size** slider | Sets the stroke width from 1 to 50. The current value is shown in the label. |
| **Color circles** (black, red, blue, green) | Picks a quick brush color. The selected color shows a check mark, and the large circle on the left previews the current color. |
| **More** button | Opens a grid of 15 additional colors. Tapping one selects it and closes the grid. |
| **Undo** | Removes the most recent stroke. |
| **Redo** | Brings back the stroke(s) removed by Undo. |
| **Clear** | Erases the whole canvas and clears the undo/redo history. |

Drawing a new stroke after an Undo discards the Redo history.

## How to run it

### Requirements
- [Android Studio](https://developer.android.com/studio) (a recent release)
- Android SDK 34 (installed through Android Studio's SDK Manager)
- JDK 17, which Android Studio bundles (the project uses Android Gradle Plugin 8.1.0)
- An Android emulator, or a physical device running Android 7.0 (API 24) or newer

### Steps
1. Clone the repository:
   ```
   git clone https://github.com/mlorang/CISC482-IA.git
   ```
2. In Android Studio choose **File → Open** and select the cloned folder.
3. Wait for the Gradle sync to finish. Android Studio generates `local.properties` with your SDK path automatically.
4. Pick a device in the toolbar: create one in **Tools → Device Manager**, or plug in a phone with USB debugging on.
5. Click **Run ▶** (or press Shift+F10 / Ctrl+R). The app installs and opens as **Drawing App**.

To build from the command line instead, run `./gradlew installDebug` with a device or emulator connected (use `gradlew.bat` on Windows).

### Using the app
1. Drag a finger across the white area to draw.
2. Move the **Brush Size** slider to make lines thinner or thicker.
3. Tap a color circle, or tap **More** for the full palette.
4. Use **Undo**, **Redo**, and **Clear** to correct mistakes or start over.

## Project structure

```
app/src/main/kotlin/com/example/drawingapp/MainActivity.kt   # all UI and drawing logic
app/src/main/AndroidManifest.xml                             # app and launcher activity declaration
app/src/main/res/values/                                     # strings and theme
app/build.gradle.kts                                         # module config and dependencies
```

Main pieces in `MainActivity.kt`:
- `DrawingApp` holds the app state (stroke list, undo history, brush color and size).
- `ToolPanel`, `ColorButton`, and `ColorPickerGrid` make up the control panel.
- `DrawingCanvas` captures drag gestures and records each stroke as a list of points.
- `drawStroke` renders a stroke as round-capped line segments on a Compose `Canvas`.

## Known limitations
- Tapping without dragging does not draw a dot (a stroke needs at least two points).
- Redo can duplicate strokes after an Undo, because the undo step saves the whole stroke list rather than only the removed stroke.
- Drawings cannot be saved or exported, and are lost when the app is closed.

## References

- Android Developers. *Jetpack Compose.* https://developer.android.com/compose
- Android Developers. *Graphics in Compose: drawing on a Canvas.* https://developer.android.com/develop/ui/compose/graphics/draw/overview
- Android Developers. *Compose touch input: pointer input and drag gestures.* https://developer.android.com/develop/ui/compose/touch-input/pointer-input/drag-swipe-fling
- Android Developers. *State and Jetpack Compose.* https://developer.android.com/develop/ui/compose/state
- Android Developers. *Compose Bill of Materials (BOM).* https://developer.android.com/develop/ui/compose/bom
- Android Developers. *Run apps on the Android Emulator / a hardware device.* https://developer.android.com/studio/run
- Material Design. *Material Design 3.* https://m3.material.io
- Kotlin Foundation. *Kotlin documentation.* https://kotlinlang.org/docs/home.html
