package app.glasswidgets.engine.painters

import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.graphics.RectF
import android.os.BatteryManager
import app.glasswidgets.engine.Col
import app.glasswidgets.engine.Draw
import app.glasswidgets.engine.I18n
import app.glasswidgets.engine.Painter
import app.glasswidgets.engine.Scene
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Battery: the charge as a ring around a soft M3 "cookie", percent in the middle and a bolt while
 * charging; a wide cell turns it into a pill bar. Read from the sticky battery broadcast — no
 * receiver, no wake-ups: it refreshes with the minute tick and on power plug / unplug.
 */
object BatteryPainter : Painter {
    data class State(val level: Int, val charging: Boolean)

    fun state(s: Scene): State {
        val i: Intent? = s.ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val lvl = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val st = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (lvl >= 0 && scale > 0) lvl * 100 / scale else 0
        return State(pct, st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL)
    }

    override fun paint(s: Scene) {
        val b = state(s)
        val ws = s.ink()
        val low = b.level <= 15 && !b.charging
        val accent = if (low) Col.legible(0xFFF2B8B5.toInt(), ws.seen, 4.5) else ws.accent      // мало заряда — цвет ошибки M3
        if (s.W > s.H * 1.7f) wide(s, ws, b, accent) else ring(s, ws, b, accent)
    }

    private fun ring(s: Scene, ws: app.glasswidgets.engine.Ink, b: State, accent: Int) {
        s.surface(s.full, ws, radius = 44f)
        val cx = s.W / 2
        val cy = s.H / 2
        val r = min(s.W, s.H) * 0.36f
        val sw = r * 0.16f
        // дорожка — волной по кругу, как «печенька» M3; заряд — та же волна, залитая accent
        val track = wavyRing(cx, cy, r, 1f)
        s.stroke(track, Col.alpha(ws.fg, 0.14f), sw)
        if (b.level > 0) s.stroke(wavyRing(cx, cy, r, b.level / 100f), accent, sw)
        val z = r * 0.62f
        s.d.text(s.c, "${b.level}", cx, cy - (if (b.charging) r * 0.12f else 0f), z, 700, ws.fg, Draw.Align.CENTER)
        if (b.charging) s.d.icon(s.c, "bolt", cx, cy + r * 0.42f, r * 0.42f, accent)
        else s.d.text(s.c, "%", cx, cy + r * 0.45f, r * 0.26f, 600, ws.fgDim, Draw.Align.CENTER)
    }

    private fun wide(s: Scene, ws: app.glasswidgets.engine.Ink, b: State, accent: Int) {
        s.surface(s.full, ws, radius = min(44f, s.H / 2))
        val pad = s.H * 0.26f
        val left = pad
        s.d.icon(s.c, if (b.charging) "battery_charging_full" else "battery_full", left + s.H * 0.18f, s.H / 2, s.H * 0.38f, accent)
        val tx = left + s.H * 0.44f
        val label = "${b.level}%"
        val z = s.H * 0.34f
        val tw = s.d.text(s.c, label, tx, s.H / 2, z, 700, ws.fg)
        val bx = tx + tw + pad * 0.7f
        val bw = s.W - bx - pad
        if (bw > 30) {
            val bh = s.H * 0.22f
            val r = RectF(bx, s.H / 2 - bh / 2, bx + bw, s.H / 2 + bh / 2)
            s.roundRect(r, bh / 2, Col.alpha(ws.fg, 0.14f))
            s.roundRect(RectF(bx, r.top, bx + maxOf(bh, bw * b.level / 100f), r.bottom), bh / 2, accent)
        }
        if (s.H >= 120) {
            val sub = if (b.charging) I18n.t("заряжается", "charging") else I18n.t("от батареи", "on battery")
            s.d.text(s.c, sub, tx, s.H / 2 + z * 0.95f, s.H * 0.12f, 600, ws.fgDim)
        }
    }

    /** Wavy ring r(θ) = r·(1 + 0.05·cos 9θ) from 12 o'clock clockwise, [frac] of the way round. */
    private fun wavyRing(cx: Float, cy: Float, r: Float, frac: Float): Path {
        val p = Path()
        val steps = (180 * frac).toInt().coerceAtLeast(2)
        for (i in 0..steps) {
            val a = -Math.PI / 2 + 2 * Math.PI * frac * i / steps
            val rr = r * (1 + 0.05 * cos(9 * a))
            val x = cx + (rr * cos(a)).toFloat()
            val y = cy + (rr * sin(a)).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        if (frac >= 1f) p.close()
        return p
    }
}
