# Screensaver-only App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Strip the fork down to the Immich screensaver, give it its own app ID, and fix its
key handling, cropping (Fill), zoom and debuggability.

**Architecture:** Delete every feature package the screensaver doesn't use and fix the
compile, keeping surviving files at their paths so upstream cherry-picks still apply. New
behavior lives mostly in the `mediaslider` module as small pure units (key mapping, crop math,
zoom math, debug text) with JVM unit tests, wired into the existing views.

**Tech Stack:** Kotlin, Android TV (leanback, DreamService), Glide, Media3, JUnit 4 / Truth.

**Spec:** `docs/superpowers/specs/2026-10-03-screensaver-only-design.md`

## Global Constraints

- applicationId `com.arb0real.immich.screensaver`, app name "Immich Screensaver".
- Kotlin packages stay `nl.giejay.*`; surviving files are not moved or renamed.
- Fill is always on: no Fit/Fill setting, no max cut-off settings.
- Only Play/Pause pauses. Up toggles debug info. Left/Right change slides and keep playing.
- Zoom: duration = clamp(0.6 × interval, 3 s, 8 s); none when interval < 5 s;
  max scale = 1 + 0.3 × strength/100; pairs and videos never zoom.
- Pair halves crop at most 20%; everything else fills fully.
- Toolchain for Claude's shell: `export JAVA_HOME=$HOME/.local/jdk-17 ANDROID_HOME=$HOME/Android/Sdk PATH=$HOME/.local/jdk-17/bin:$HOME/Android/Sdk/platform-tools:$PATH`.
- Tests: `./gradlew testDebugUnitTest`.

## Deliberate deviation from the spec

Portrait detection stays upstream's (aspect ≤ 1.1, or EXIF orientation 6/8) and additionally
takes very tall photos (aspect ≤ 0.56, today "vertical panoramas"). So square-ish photos are
paired instead of filled (filling a square on 16:9 would cut 44% of it). Panoramas are only
wide ones (aspect > 2).

## Review Focus

1. An album containing a single portrait photo: the screensaver must still show it (an
   unpaired portrait is dropped only when other items remain). Test in Task 4.
2. Faces spread wider than the screen in Fill: the crop must center on the group, not anchor
   on the first face. Test in Task 4.
3. A photo whose face lookup times out or fails: center crop, center zoom, debug says
   "timed out"/"lookup failed". Test (crop) in Task 4, zoom in Task 5.
4. Interval below 5 s: no zoom at all, and no exception. Test in Task 5.
5. Keys while the video controller is visible: D-pad must still move focus in the controller,
   not change slides. Test in Task 2.

---

### Task 1: Strip to the screensaver and rename the app

**Files:**
- Delete: `app/src/main/java/nl/giejay/android/tv/immich/{timeline,home,homescreenchannels,people,assets}/`,
  `album/AlbumDetailsFragment.kt`, `slider/ImmichMediaSlider.kt`, `shared/donate/`,
  `settings/{AlbumDetailsSettingsFragment,GenericAssetsSettingsFragment,SettingsFragment,SettingsCard,SettingsIconPresenter}.kt`
  and anything else that only served those (found by compiling), their layouts, nav entries
  and tests, `app/src/test/kotlin/publishToPlayStore.kt`, `.github/workflows/release.yml`.
- Modify: `app/build.gradle` (applicationId, drop Firebase/billing/tvprovider/rx/cast/play
  publisher deps and plugins), `AndroidManifest.xml` (drop billing/EPG permissions, cast,
  deep links, channel receiver), `ImmichApplication.kt` (no Firebase, no channels),
  `MainActivity.kt` (start at auth or the screensaver settings), `nav_graph.xml`,
  `Preferences.kt` (one `ScreensaverPrefScreen` holding all kept settings), `strings.xml`
  (`app_name`), `scripts/sideload-shield.sh` (package), `CLAUDE.md`, `README.md`.

**Interfaces:**
- Produces: `ScreensaverPrefScreen` (key `"screensaver"`) as the app's start screen, shown by
  `SettingsDialogFragment`/`PrefSettingsFragment` with `settings_type = "screensaver"`.

- [ ] **Step 1:** Delete the feature packages listed above and their tests.
- [ ] **Step 2:** `./gradlew compileDebugKotlin`; for each error, delete the dead caller or
  replace the navigation target with the screensaver settings. Repeat until it compiles.
- [ ] **Step 3:** Rewrite `MainActivity.loadStartingPage`: not logged in → `authFragment`,
  else → a new nav destination `screensaverSettingsFragment` (a `PrefSettingsFragment` with
  argument `settings_type = "screensaver"`). Make login success navigate there too.
- [ ] **Step 4:** Build `ScreensaverPrefScreen` with categories Screensaver (start now, set),
  Photos (type, albums, exclude albums), Slideshow (interval, slide transition, animation
  speed, zoom on/off, zoom strength), Videos (include, sound, original quality), Info (date top
  left, metadata customizer), Account (log out / change server, debug mode, disable SSL).
  The in-app slideshow prefs that only fed the deleted viewer go.
- [ ] **Step 5:** applicationId `com.arb0real.immich.screensaver`, app name, drop Firebase
  plugins and `google-services.json` requirement, drop unused deps; update the dream label.
- [ ] **Step 6:** `./gradlew testDebugUnitTest assembleDebug` → BUILD SUCCESSFUL.
- [ ] **Step 7:** Install on the Shield (`scripts/sideload-shield.sh --local`), launch, and
  start the screensaver preview by adb; screenshot shows photos.
- [ ] **Step 8:** Commit "Strip the app down to the screensaver".

### Task 2: Remote keys

**Files:**
- Create: `mediaslider/mediaslider/src/main/kotlin/nl/giejay/mediaslider/view/SlideshowKeys.kt`
- Modify: `mediaslider/.../view/MediaSliderController.kt` (dispatch), `MediaSliderView.kt`
- Test: `mediaslider/mediaslider/src/test/kotlin/nl/giejay/mediaslider/view/SlideshowKeysTest.kt`

**Interfaces:**
- Produces: `enum class SlideshowKeyAction { TOGGLE_PAUSE, NEXT, PREVIOUS, TOGGLE_DEBUG, DEFAULT, IGNORE }`
  and `fun slideshowKeyAction(keyCode: Int, controllerVisible: Boolean): SlideshowKeyAction`.
  `DEFAULT` = keep today's handling (Select, Back, Down, seek keys, and everything while the
  controller is visible). `MediaSliderView.onToggleDebug: (() -> Unit)?` hook for Task 3.

- [ ] **Step 1: Write the failing test**

```kotlin
class SlideshowKeysTest {
    @Test fun playPausePauses() {
        assertEquals(SlideshowKeyAction.TOGGLE_PAUSE, slideshowKeyAction(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, false))
        assertEquals(SlideshowKeyAction.TOGGLE_PAUSE, slideshowKeyAction(KeyEvent.KEYCODE_MEDIA_PLAY, false))
        assertEquals(SlideshowKeyAction.TOGGLE_PAUSE, slideshowKeyAction(KeyEvent.KEYCODE_MEDIA_PAUSE, false))
    }
    @Test fun leftRightChangeSlides() {
        assertEquals(SlideshowKeyAction.NEXT, slideshowKeyAction(KeyEvent.KEYCODE_DPAD_RIGHT, false))
        assertEquals(SlideshowKeyAction.PREVIOUS, slideshowKeyAction(KeyEvent.KEYCODE_DPAD_LEFT, false))
    }
    @Test fun upTogglesDebug() =
        assertEquals(SlideshowKeyAction.TOGGLE_DEBUG, slideshowKeyAction(KeyEvent.KEYCODE_DPAD_UP, false))
    @Test fun selectBackDownAndSeekKeepDefault() {
        listOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BACK,
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, KeyEvent.KEYCODE_MEDIA_REWIND)
            .forEach { assertEquals(SlideshowKeyAction.DEFAULT, slideshowKeyAction(it, false)) }
    }
    @Test fun otherKeysAreIgnored() {
        listOf(KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_SETTINGS)
            .forEach { assertEquals(SlideshowKeyAction.IGNORE, slideshowKeyAction(it, false)) }
    }
    @Test fun controllerVisibleKeepsDefaultForDpad() {
        listOf(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_UP)
            .forEach { assertEquals(SlideshowKeyAction.DEFAULT, slideshowKeyAction(it, true)) }
    }
}
```

- [ ] **Step 2:** Run `./gradlew :mediaslider:mediaslider:testDebugUnitTest` → FAIL (unresolved).
- [ ] **Step 3: Implement**

```kotlin
enum class SlideshowKeyAction { TOGGLE_PAUSE, NEXT, PREVIOUS, TOGGLE_DEBUG, DEFAULT, IGNORE }

private val DEFAULT_KEYS = setOf(
    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_DPAD_DOWN,
    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD, KeyEvent.KEYCODE_FORWARD,
    KeyEvent.KEYCODE_MEDIA_REWIND, KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD,
    KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN, KeyEvent.KEYCODE_VOLUME_MUTE
)

/** What a remote key does while the slideshow runs. Only Play/Pause pauses. */
fun slideshowKeyAction(keyCode: Int, controllerVisible: Boolean): SlideshowKeyAction = when {
    keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || keyCode == KeyEvent.KEYCODE_MEDIA_PLAY ||
        keyCode == KeyEvent.KEYCODE_MEDIA_PAUSE -> SlideshowKeyAction.TOGGLE_PAUSE
    controllerVisible -> SlideshowKeyAction.DEFAULT
    keyCode == KeyEvent.KEYCODE_DPAD_RIGHT -> SlideshowKeyAction.NEXT
    keyCode == KeyEvent.KEYCODE_DPAD_LEFT -> SlideshowKeyAction.PREVIOUS
    keyCode == KeyEvent.KEYCODE_DPAD_UP -> SlideshowKeyAction.TOGGLE_DEBUG
    keyCode in DEFAULT_KEYS -> SlideshowKeyAction.DEFAULT
    else -> SlideshowKeyAction.IGNORE
}
```

- [ ] **Step 4:** In `MediaSliderController.dispatchKeyEvent` (ACTION_DOWN, after key plugins,
  before `onButtonPressed`): map with `slideshowKeyAction`; TOGGLE_PAUSE → `toggleSlideshow(true)`;
  NEXT → `skipToNextAndRestartTimer()` when playing else `goToNextAsset()`; PREVIOUS → previous
  + `startTimerNextAsset()` when playing; TOGGLE_DEBUG → `onToggleDebug?.invoke()`; IGNORE →
  consume; DEFAULT → existing code minus the "any other key pauses" branch. Log every key:
  `Timber.i("Key %s -> %s", KeyEvent.keyCodeToString(code), action)`. Remove the D-pad
  video-seek setting from config, plugin and prefs.
- [ ] **Step 5:** Tests pass; on the Shield press Left via adb while the screensaver runs and
  confirm in logcat that slides keep advancing.
- [ ] **Step 6:** Commit "Only Play/Pause pauses the screensaver".

### Task 3: Debug info, slide logging and shield-debug.sh

**Files:**
- Create: `mediaslider/.../model/CropRecord.kt`, `mediaslider/.../debug/SlideDebugInfo.kt`,
  `scripts/shield-debug.sh`
- Modify: `SliderItem.kt` (debug fields), `SafeCenterCrop.kt` (record crop),
  `ScreenSlidePagerAdapter.kt` (face status, attach item to view), `TouchImageView.kt` (draw
  face boxes), `MediaSliderView.kt` + layout (panel, toggle), `MediaSliderController.kt`
  (next-slide time), app `AssetUtil.toSliderItem` (debug details)
- Test: `mediaslider/src/test/kotlin/nl/giejay/mediaslider/debug/SlideDebugInfoTest.kt`

**Interfaces:**
- Produces:
  - `data class CropRecord(val left: Float, val top: Float, val right: Float, val bottom: Float, val cutOffPercent: Int, val axis: Axis, val placedOnFaces: Boolean)` (fractions of the source image; `enum Axis { NONE, WIDTH, HEIGHT }`), with `fun describe(): String`.
  - `SliderItem`: `@Volatile var crop: CropRecord?`, `@Volatile var faceStatus: FaceStatus`
    (`sealed`: `NotLoaded`, `Found(n)`, `TimedOut`, `Failed`), `val debugDetails: List<Pair<String, String>>`,
    `fun cachedFocusAreas(): List<FocusArea>?`.
  - `SafeCenterCrop(..., onCrop: ((CropRecord) -> Unit)? = null)` (not part of equals/key).
  - `object SliderDebug { @Volatile var enabled = false }`.
  - `fun slideDebugLines(item: SliderItem, zoom: String, playing: Boolean, nextInSeconds: Int?, position: Int, loaded: Int): List<String>`
    and `fun slideLogLine(...)` (same inputs, one line).

- [ ] **Step 1: Write the failing test**

```kotlin
class SlideDebugInfoTest {
    private fun item(status: FaceStatus, crop: CropRecord?) = SliderItem(
        "id1", "u", SliderItemType.IMAGE, 1, emptyMap(), "t", false,
        debugDetails = listOf("Date" to "2026-04-11 10:00", "File" to "IMG_1.jpg", "Size" to "4032×3024")
    ).also { it.faceStatus = status; it.crop = crop }

    @Test fun linesContainDetailsFacesCropAndState() {
        val lines = slideDebugLines(item(FaceStatus.Found(2),
            CropRecord(0f, 0.1f, 1f, 0.85f, 25, Axis.HEIGHT, true)), "1.12× toward faces", true, 7, 3, 40)
        assertTrue(lines.contains("Date: 2026-04-11 10:00"))
        assertTrue(lines.contains("Faces: 2"))
        assertTrue(lines.contains("Crop: cut 25% of height, placed on faces"))
        assertTrue(lines.contains("Zoom: 1.12× toward faces"))
        assertTrue(lines.contains("Playing, next in 7 s · 4/40"))
    }
    @Test fun timedOutAndCenteredCrop() {
        val lines = slideDebugLines(item(FaceStatus.TimedOut,
            CropRecord(0.1f, 0f, 0.9f, 1f, 16, Axis.WIDTH, false)), "none", false, null, 0, 1)
        assertTrue(lines.contains("Faces: timed out"))
        assertTrue(lines.contains("Crop: cut 16% of width, centered"))
        assertTrue(lines.contains("Paused · 1/1"))
    }
    @Test fun uncroppedSaysSo() {
        val lines = slideDebugLines(item(FaceStatus.Failed, null), "none", true, 3, 0, 1)
        assertTrue(lines.contains("Faces: lookup failed"))
        assertTrue(lines.contains("Crop: not cropped"))
    }
    @Test fun logLineIsOneLine() {
        val line = slideLogLine(item(FaceStatus.Found(1), null), "none", true, 5, 0, 2)
        assertFalse(line.contains("\n")); assertTrue(line.startsWith("Slide 1/2 id=id1"))
    }
}
```

- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3: Implement** `CropRecord.describe()`:
  `null → "not cropped"`, `axis NONE → "not cropped"`, else
  `"cut ${cutOffPercent}% of ${if (axis == WIDTH) "width" else "height"}, ${if (placedOnFaces) "placed on faces" else "centered"}"`;
  `FaceStatus` text: `NotLoaded → "not loaded"`, `Found(n) → "$n"`, `TimedOut → "timed out"`,
  `Failed → "lookup failed"`; `slideDebugLines` = `debugDetails` as `"$k: $v"`, then
  `"Faces: …"`, `"Crop: …"`, `"Zoom: $zoom"`, then
  `"${if (playing) "Playing, next in $nextInSeconds s" else "Paused"} · ${position + 1}/$loaded"`.
  `slideLogLine` = `"Slide ${position + 1}/$loaded id=${item.id} " + details/faces/crop/zoom/state joined by " | "`.
- [ ] **Step 4:** Wire it:
  - `SafeCenterCrop.transform` computes the crop and calls `onCrop(CropRecord(...))` with
    fractions of `toTransform`; the adapter passes `onCrop = { model.crop = it }`.
  - Adapter: set `faceStatus` from the focus fetch (`withTimeoutOrNull` null → `TimedOut`,
    exception → `Failed`, else `Found(size)`), set `imageView.sliderItem = model`.
  - `FaceFocusAreaProvider` errors become exceptions so the adapter can tell `Failed` apart
    (return value stays `List<FocusArea>`; throw `IOException(error)` instead of returning empty).
  - `TouchImageView.onDraw`: when `SliderDebug.enabled`, map each cached focus area through
    `crop` (fraction → crop-relative) → bitmap px → `imageMatrix` and stroke it (2 dp, yellow).
  - `MediaSliderView`: add a top-left `TextView` panel (monospace, 60% black background).
    `onToggleDebug` flips `SliderDebug.enabled`, shows/hides the panel, invalidates the pager's
    image views, and refreshes the panel every second while visible.
  - `MediaSliderController`: store `nextAssetAtMillis` in `startTimerNextAsset`, clear it when
    paused; expose `secondsToNextAsset(): Int?`.
  - Log `slideLogLine` once per settled slide (after the zoom decision in Task 5; until then
    with zoom "none").
  - App `toSliderItem`: `debugDetails` = Date (`exifInfo.dateTimeOriginal` or
    `fileCreatedAt`), File (`originalFileName`), Size (`exifImageWidth × exifImageHeight`),
    Source (screensaver type and album names when Albums).
  - `SliderDebug.enabled = false` when a `MediaSliderView` is created.
- [ ] **Step 5:** `scripts/shield-debug.sh` with subcommands `screenshot [file]`, `logs [-f]`
  (filtered to the app pid), `key <KEYCODE_NAME>`, `dream`, reading `.shield` / `SHIELD_IP`
  like `sideload-shield.sh`.
- [ ] **Step 6:** Tests pass; on the Shield: `dream`, `key KEYCODE_DPAD_UP`, `screenshot`, view
  it: panel and face boxes visible.
- [ ] **Step 7:** Commit "Add debug info on Up and per-slide logging".

### Task 4: Fill

**Files:**
- Modify: `SafeCenterCrop.kt` (`calculateCrop(..., allowWiden: Boolean)`),
  `GlideTransformations.kt` (`FILL` and a half-pair variant), `ScreenSlidePagerAdapter.kt`
  (choose per slide), app `AssetUtil.kt` (`toSliderItems`, `isPortraitImage`,
  `isPanoramaImage`), `ScreenSaverAssetLoader.kt` (always Fill; drop cut-off prefs),
  `Preferences.kt`, `arrays.xml`, `strings.xml`.
- Test: `SafeCenterCropTest.kt` (extend), app `shared/util/AssetUtilPairingTest.kt` (new)

**Interfaces:**
- Consumes: `CropRecord`, `onCrop` from Task 3.
- Produces: `SafeCenterCrop(maxCutOffHeight, maxCutOffWidth, focusAreas, allowWiden = true, onCrop)`;
  Fill = `SafeCenterCrop(100, 100, faces, allowWiden = false)`; half = `SafeCenterCrop(20, 20, faces, allowWiden = true)`.

- [ ] **Step 1: Write failing tests** (add to `SafeCenterCropTest`):

```kotlin
@Test fun fillAlwaysCropsFourThreeFully() {
    val crop = SafeCenterCrop.calculateCrop(4000, 3000, 1920, 1080, 100, 100, emptyList(), allowWiden = false)
    assertTrue(crop.isFullCrop); assertEquals(2250, crop.height); assertEquals(375, crop.y)
}
@Test fun fillCentersOnFaceGroupWhenFacesDontFit() {
    // faces at the very top and very bottom of a 4:3 photo: window 2250 of 3000 can't hold both
    val faces = listOf(FocusArea(0.4f, 0.0f, 0.5f, 0.1f), FocusArea(0.4f, 0.9f, 0.5f, 1.0f))
    val crop = SafeCenterCrop.calculateCrop(4000, 3000, 1920, 1080, 100, 100, faces, allowWiden = false)
    assertEquals(2250, crop.height); assertEquals(600, crop.y) // group center 0.5 placed at 40% of the window
}
@Test fun fillPlacesSingleFaceSlightlyAboveMiddle() {
    val faces = listOf(FocusArea(0.45f, 0.70f, 0.55f, 0.80f))
    val crop = SafeCenterCrop.calculateCrop(4000, 3000, 1920, 1080, 100, 100, faces, allowWiden = false)
    assertEquals(2250, crop.height); assertEquals(750, crop.y) // clamped to the bottom edge
}
@Test fun halfStillWidensForFaces() {
    val faces = listOf(FocusArea(0.0f, 0.4f, 0.1f, 0.5f), FocusArea(0.9f, 0.4f, 1.0f, 0.5f))
    val crop = SafeCenterCrop.calculateCrop(3000, 3000, 960, 1080, 20, 20, faces, allowWiden = true)
    assertEquals(3000, crop.width)
}
```

and `AssetUtilPairingTest` (Robolectric not needed if `toSliderItem` is bypassed: test a new
pure `pairPortraits(items: List<T>, isPortrait: (T) -> Boolean, pick: …)`; simplest: extract
`fun <T> dropUnpairedPortrait(singles: List<T>, pairs: List<Pair<T, T?>>): List<Pair<T, T?>>`):

```kotlin
@Test fun unpairedPortraitIsDropped() {
    assertEquals(listOf("a" to "b"), dropUnpairedPortrait(listOf("x"), listOf("a" to "b", "c" to null)))
}
@Test fun loneportraitIsKeptWhenNothingElse() {
    assertEquals(listOf("c" to null), dropUnpairedPortrait(emptyList<String>(), listOf("c" to null)))
}
```

- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3: Implement**: in `calculateWindow` add `allowWiden`; when false, keep
  `size = fillLength` and set `start = (focusCenter - windowSize * focusPosition)` clamped only to
  the image (skip the "keep required part inside" clamp). Pass through `calculateCrop`.
  `dropUnpairedPortrait` = if `singles.isEmpty() && pairs.size == 1` return `pairs`, else
  `pairs.filter { it.second != null }`; use it in `toSliderItems(keepOrder = false)`.
  `isPortraitImage`: drop the `> 0.56` lower bound. `isPanoramaImage`: only `> 2.0`.
- [ ] **Step 4:** Adapter: pairs → half transform; wide panoramas with zoom on and interval ≥ 10
  → `CenterInside` (they scroll); everything else → Fill. Remove `SLIDER_GLIDE_TRANSFORMATION`,
  `SLIDER_MAX_CUT_OFF_*`, their strings/arrays and config fields' app usage.
- [ ] **Step 5:** Tests pass; on the Shield, screenshots of a few slides show no bars on
  landscape photos.
- [ ] **Step 6:** Commit "Fill the screen: no bars except on portrait pairs".

### Task 5: Calm zoom toward faces

**Files:**
- Create: `mediaslider/.../view/ZoomPlan.kt`
- Modify: `TouchImageView.kt` (replace `zoomAndPanEffect`), `MediaSliderView.kt` (call, cancel
  on slide change, skip pairs/videos), `MediaSliderConfiguration.kt` (drop `panEffectPercent`),
  app `Preferences.kt`/`strings.xml` (drop pan pref, rename zoom strength), screensaver config.
- Test: `mediaslider/src/test/kotlin/nl/giejay/mediaslider/view/ZoomPlanTest.kt`

**Interfaces:**
- Consumes: `SliderItem.crop`, `cachedFocusAreas()`, `SliderDebug` (Task 3).
- Produces: `data class Box(val left: Float, val top: Float, val right: Float, val bottom: Float)`,
  `data class ZoomPlan(val scale: Float, val translationX: Float, val translationY: Float, val durationMs: Long, val towardFaces: Boolean)`
  with `fun describe(): String` (e.g. `"1.12× toward faces"`), and
  `fun planZoom(viewWidth: Float, viewHeight: Float, faces: List<Box>, strengthPercent: Int, intervalSeconds: Int): ZoomPlan?`.

- [ ] **Step 1: Write the failing test**

```kotlin
class ZoomPlanTest {
    @Test fun noZoomBelowFiveSeconds() = assertNull(planZoom(1920f, 1080f, emptyList(), 50, 4))
    @Test fun durationIsSixtyPercentClamped() {
        assertEquals(3000L, planZoom(1920f, 1080f, emptyList(), 50, 5)!!.durationMs)
        assertEquals(6000L, planZoom(1920f, 1080f, emptyList(), 50, 10)!!.durationMs)
        assertEquals(8000L, planZoom(1920f, 1080f, emptyList(), 50, 30)!!.durationMs)
    }
    @Test fun noFacesZoomsToCenter() {
        val p = planZoom(1920f, 1080f, emptyList(), 50, 10)!!
        assertEquals(1.15f, p.scale, 0.001f); assertEquals(0f, p.translationX); assertEquals(0f, p.translationY)
        assertFalse(p.towardFaces)
    }
    @Test fun movesFaceTowardCenterWithoutShowingEdges() {
        // face near the right edge: wants a big shift, clamped to (scale-1)*W/2
        val p = planZoom(1920f, 1080f, listOf(Box(1700f, 500f, 1800f, 600f)), 50, 10)!!
        assertEquals(-(0.15f * 1920f / 2), p.translationX, 0.5f)
        assertTrue(p.towardFaces)
    }
    @Test fun scaleIsReducedToKeepAllFacesOnScreen() {
        val faces = listOf(Box(50f, 400f, 150f, 500f), Box(1770f, 400f, 1870f, 500f))
        val p = planZoom(1920f, 1080f, faces, 100, 10)!!
        assertTrue(p.scale < 1.3f); assertTrue(p.scale >= 1f)
    }
    @Test fun strengthZeroMeansNoMovement() = assertNull(planZoom(1920f, 1080f, emptyList(), 0, 10))
}
```

- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3: Implement**

```kotlin
data class Box(val left: Float, val top: Float, val right: Float, val bottom: Float)

data class ZoomPlan(val scale: Float, val translationX: Float, val translationY: Float,
                    val durationMs: Long, val towardFaces: Boolean) {
    fun describe() = "%.2f× toward %s".format(scale, if (towardFaces) "faces" else "center")
}

/** Extra room kept around the faces when limiting the zoom. */
private const val FACE_MARGIN = 0.15f

fun planZoom(viewWidth: Float, viewHeight: Float, faces: List<Box>, strengthPercent: Int, intervalSeconds: Int): ZoomPlan? {
    if (intervalSeconds < 5 || strengthPercent <= 0 || viewWidth <= 0 || viewHeight <= 0) return null
    val duration = (intervalSeconds * 600L).coerceIn(3000L, 8000L)
    var scale = 1f + 0.3f * strengthPercent.coerceAtMost(100) / 100f
    if (faces.isEmpty()) return ZoomPlan(scale, 0f, 0f, duration, false)
    val left = faces.minOf { it.left }; val right = faces.maxOf { it.right }
    val top = faces.minOf { it.top }; val bottom = faces.maxOf { it.bottom }
    val groupWidth = (right - left) * (1 + 2 * FACE_MARGIN)
    val groupHeight = (bottom - top) * (1 + 2 * FACE_MARGIN)
    scale = minOf(scale, viewWidth / groupWidth, viewHeight / groupHeight).coerceAtLeast(1f)
    // the view scales around its center: a point p moves to c + s(p - c) + t
    val maxX = (scale - 1) * viewWidth / 2; val maxY = (scale - 1) * viewHeight / 2
    val tx = (-scale * ((left + right) / 2 - viewWidth / 2)).coerceIn(-maxX, maxX)
    val ty = (-scale * ((top + bottom) / 2 - viewHeight / 2)).coerceIn(-maxY, maxY)
    return ZoomPlan(scale, tx, ty, duration, true)
}
```

- [ ] **Step 4:** `TouchImageView.zoomTowardFaces(config)`: reset (`animate().cancel()`,
  scale 1, translation 0); wait (post, up to 3 s in 250 ms steps) until the drawable is set and
  the face fetch finished (`faceStatus != NotLoaded`); map faces to view coordinates with the
  same mapping as the debug boxes; `planZoom(...)`; if non-null animate `scaleX/scaleY/
  translationX/translationY` with `AccelerateDecelerateInterpolator` and hold. Store
  `zoomDescription` for the debug panel/log, then log `slideLogLine`.
  `MediaSliderView.onPageSettled`: reset zoom on all image views in the pager, then call
  `zoomTowardFaces` for single images when zoom is on; keep `zoomAndScrollPanorama` for wide
  panoramas; pairs and videos get `"none"`. Delete `zoomAndPanEffect` and `panEffectPercent`.
- [ ] **Step 5:** Tests pass; on the Shield, two screenshots 1 s and 8 s into a slide show the
  zoom progressing then holding (with debug info on: "Zoom: 1.1x× toward faces").
- [ ] **Step 6:** Commit "Zoom slowly toward faces, then hold".

### Task 6: Wrap up

- [ ] Full `./gradlew testDebugUnitTest assembleDebug`; install on the living-room Shield,
  run the screensaver for a few minutes with debug info, check logcat for errors.
- [ ] Update `STATUS.md` (main checkout), `CLAUDE.md` build notes, README.
- [ ] Commit; leave the branch for kyle to review before merging to `main`.
