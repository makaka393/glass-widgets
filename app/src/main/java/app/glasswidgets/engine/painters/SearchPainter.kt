package app.glasswidgets.engine.painters

import app.glasswidgets.engine.Draw
import app.glasswidgets.engine.I18n
import app.glasswidgets.engine.Painter
import app.glasswidgets.engine.Scene
import kotlin.math.min

/**
 * Search: the Pixel search pill — a magnifier, "Search", and a mic on the right in the theme colour.
 * Tap anywhere opens web search (Google app if installed). Taller cells keep it a centred pill.
 */
object SearchPainter : Painter {
    override fun paint(s: Scene) {
        val ws = s.ink()
        val h = min(s.H, 120f)
        val top = (s.H - h) / 2
        val r = android.graphics.RectF(0f, top, s.W, top + h)
        s.surface(r, ws, radius = h / 2)
        val cy = top + h / 2
        val pad = h * 0.36f
        s.d.icon(s.c, "search", pad + h * 0.12f, cy, h * 0.38f, ws.accent, fill = 0, weight = 600)
        s.d.text(s.c, I18n.t("Поиск", "Search"), pad + h * 0.42f, cy, h * 0.27f, 600, ws.fgDim,
            maxWidth = s.W - pad * 2 - h)
        // микрофон — в тональном кружке
        val mx = s.W - pad - h * 0.12f
        s.circle(mx, cy, h * 0.3f, app.glasswidgets.engine.Col.alpha(ws.accent, 0.18f))
        s.d.icon(s.c, "mic", mx, cy, h * 0.34f, ws.accent)
    }
}
