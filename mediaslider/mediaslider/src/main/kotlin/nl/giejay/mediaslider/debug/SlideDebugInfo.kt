package nl.giejay.mediaslider.debug

import nl.giejay.mediaslider.model.SliderItem

/** Whether the debug info (face boxes and the info panel) is shown. Toggled with Up. */
object SliderDebug {
    @Volatile
    var enabled = false
}

/** The lines of the debug panel for the photo on screen. */
fun slideDebugLines(item: SliderItem, zoom: String, playing: Boolean, nextInSeconds: Int?, position: Int, loaded: Int): List<String> {
    return item.debugDetails.map { (key, value) -> "$key: $value" } +
        listOf(
            "Faces: ${item.faceStatus.describe()}",
            "Crop: ${item.crop?.describe() ?: "not cropped"}",
            "Zoom: $zoom",
            "${if (playing) "Playing, next in ${nextInSeconds ?: "?"} s" else "Paused"} · ${position + 1}/$loaded"
        )
}

/** The same details as [slideDebugLines], as one logcat line. */
fun slideLogLine(item: SliderItem, zoom: String, playing: Boolean, nextInSeconds: Int?, position: Int, loaded: Int): String {
    val lines = slideDebugLines(item, zoom, playing, nextInSeconds, position, loaded)
    return "Slide ${position + 1}/$loaded id=${item.id} | " + lines.dropLast(1).joinToString(" | ")
}
