# DMA12 – 2D Graphics

Companion app for the **2D Graphics** lecture. One screen, one chip per topic; every demo is a
custom `View` that overrides `onDraw(Canvas)`.

| Chip | Class | Lecture slides | What to look at |
|---|---|---|---|
| Bitmap | `views/BitmapView` | Images, `BitmapFactory` | `decodeResource`, `inSampleSize`, `createScaledBitmap`, `createBitmap` + `Canvas(bitmap)`, `compress` (JPEG vs PNG size) |
| Colors | `views/ColorsView` | Colors | `Color.RED`, `Color.argb`, `parseColor("#AARRGGBB")`, `ContextCompat.getColor`, alpha overlap |
| Shaders | `views/ShadersView` | Gradients | `BitmapShader`, `LinearGradient`, `RadialGradient`, `SweepGradient`, `ComposeShader`; **tap** = next `TileMode` |
| Paint | `views/PaintView` | Paint class | `Style`, `Cap`, `Join`, `DashPathEffect`, `CornerPathEffect`, anti-alias off/on |
| Canvas | `views/CanvasView` | Drawing geometric figures, background, text | every `drawXxx()` method, `drawPicture` |
| Path | `views/PathView` | Drawing shapes, text on a path | `addCircle`, `addRect`, `addArc`, `addPath`, `FillType`, `quadTo`, `drawTextOnPath` |
| Clip & transform | `views/TransformView` | Cutting, Transformations | `save`/`restore`, `translate`, `rotate`, `scale`, `skew`, `clipPath` |
| Clock thread | `views/ClockView` | Drawing inside controls | `postInvalidate()` from a background thread vs `postInvalidateOnAnimation()`; **tap** to switch |
| ShapeDrawable | `views/ShapesView` | Geometrical figures | `RectShape`, `OvalShape`, `ArcShape`, `RoundRectShape`, `PathShape`, `setBounds` + `draw` |
| XML shapes | `layout/demo_xml_shapes.xml` | Shapes (XML), Animation | `res/drawable/shape_*.xml`, `@drawable/…` vs `R.drawable.…`, `anim_pulse.xml` + `AnimationDrawable` |
| Finger paint | `views/FingerPaintView` | everything together | `onTouchEvent` → `Path` → `Canvas(bitmap)` → `compress(PNG)` on a background thread |

## Demo script (10 minutes)
1. **Bitmap**: compare the memory of the 512×512 bitmap with the `inSampleSize = 4` one (16× less).
2. **Shaders**: tap three times; watch the short gradients clamp, repeat, then mirror.
3. **Paint**: the red guides show that `ROUND` and `SQUARE` caps extend past the end points.
4. **Clip & transform**: grey outline = the shape before the transformation.
5. **Clock thread**: count the `onDraw()` calls: 1 per second, then ~60 per second after a tap.
6. **Finger paint**: draw, press *Save PNG*; the file is in `Android/data/ro.ase.ie.dma12/files/Pictures`.

## Rules shown in the code
- Create `Paint`, `Path`, `Bitmap` and shader objects **once** (constructor or `onSizeChanged`), not in `onDraw()`.
- Wrap every transformation or clip in `canvas.save()` / `canvas.restore()`.
- `invalidate()` only on the UI thread; `postInvalidate()` from any thread.
- Stop your threads in `onDetachedFromWindow()`.

## Ideas to extend (for students)
- Add an eraser to *Finger paint* (`Paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR))`).
- Pick a photo with the Photo Picker and draw on top of it (`BitmapFactory.decodeStream`).
- Draw a bar chart from a list of numbers with `drawRect` and `drawText`.
