package com.rupoque.wallpaper

import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class RupoqueWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = RupoqueEngine()

    private class Spark(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var life: Float,
        val color: Int,
        val casing: Boolean
    )

    inner class RupoqueEngine : Engine() {

        private val letters = "RUPOQUE"
        private val revealParts = arrayOf("Rupoque", " + ", "Jamee")

        private val designW = 300f
        private val designH = 540f
        private val nameY = 100f
        private val revealX = 165f
        private val revealY = 162f

        private val groundY = 470f
        private val cx = 70f
        private val charK = 0.55f
        private val charFeetY = 262f
        private val charX = 36f
        private val trX = charX - cx * charK
        private val trY = charFeetY - groundY * charK

        private val cEdge = Color.parseColor("#3D3D4C")
        private val cBody = Color.parseColor("#121218")
        private val cLeg = Color.parseColor("#0D0D12")
        private val cBoot = Color.parseColor("#07070A")
        private val cHood = Color.parseColor("#0B0B0F")
        private val cSkin = Color.parseColor("#C79F82")
        private val cMask = Color.parseColor("#07070A")
        private val cMaskEdge = Color.parseColor("#2C2C38")
        private val cGunSlide = Color.parseColor("#2D3039")
        private val cGunSlideEdge = Color.parseColor("#8A90A0")
        private val cGunFrame = Color.parseColor("#23252C")
        private val cGunFrameEdge = Color.parseColor("#5A5D6B")
        private val cGunGrip = Color.parseColor("#17181D")
        private val cGunGripEdge = Color.parseColor("#4A4C58")
        private val cFlash = Color.parseColor("#FFD84A")
        private val cEye = Color.parseColor("#FF2338")
        private val cBrass = Color.parseColor("#D6A63A")
        private val cCyan = Color.parseColor("#00E5FF")
        private val cMagenta = Color.parseColor("#FF2DD6")
        private val cGold = Color.parseColor("#FFC400")

        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var w = 0
        private var h = 0
        private var sc = 1f

        private var start = 0L
        private var last = 0L
        private var cycle = 4200L
        private var hit = 3
        private var sparked = false
        private var cased = false
        private val sparks = ArrayList<Spark>()

        private var neon = Color.parseColor("#FF2D55")
        private var glitch = cCyan
        private var plusColor = cGold
        private var jameeColor = cCyan

        private var pos = FloatArray(letters.length)
        private var total = 0f
        private var sx0 = 0f

        private var photo: Bitmap? = null
        private val photoSrc = Rect()
        private val photoDst = RectF()
        private val photoPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        private val fadePaint = Paint()

        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        private val revealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        private val path = Path()
        private val rect = RectF()

        private val ticker = object : Runnable {
            override fun run() {
                if (visible) {
                    drawFrame()
                    handler.postDelayed(this, 33L)
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            loadPhoto()
            loadPrefs()
            restart()
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(ticker)
            photo?.recycle()
            photo = null
            super.onDestroy()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(ticker)
            if (visible) {
                loadPrefs()
                restart()
                handler.post(ticker)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            w = width
            h = height
            drawFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            visible = false
            handler.removeCallbacks(ticker)
            super.onSurfaceDestroyed(holder)
        }

        override fun onTouchEvent(event: MotionEvent?) {
            if (event != null && event.action == MotionEvent.ACTION_DOWN) fire()
        }

        override fun onCommand(
            action: String?,
            x: Int,
            y: Int,
            z: Int,
            extras: Bundle?,
            resultRequested: Boolean
        ): Bundle? {
            if (action == WallpaperManager.COMMAND_TAP) fire()
            return null
        }

        private fun loadPhoto() {
            try {
                val bmp = BitmapFactory.decodeResource(
                    this@RupoqueWallpaperService.resources,
                    R.drawable.couple
                )
                if (bmp != null) {
                    photo = bmp
                    photoSrc.set(0, 0, bmp.width, bmp.height)
                    val dh = designW * bmp.height / bmp.width
                    val top = designH - dh
                    photoDst.set(0f, top, designW, designH)
                    fadePaint.shader = LinearGradient(
                        0f, top, 0f, top + 70f,
                        Color.BLACK, Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
            } catch (e: Exception) {
                photo = null
            } catch (e: OutOfMemoryError) {
                photo = null
            }
        }

        private fun restart() {
            start = SystemClock.uptimeMillis() - 300L
            last = 0L
            pick()
        }

        private fun fire() {
            start = SystemClock.uptimeMillis()
            pick()
        }

        private fun pick() {
            hit = Random.nextInt(letters.length)
            sparked = false
            cased = false
        }

        private fun loadPrefs() {
            val ctx = this@RupoqueWallpaperService
            neon = Prefs.COLOR_VALUES[Prefs.color(ctx)]
            glitch = if (neon == Prefs.COLOR_VALUES[1]) cMagenta else cCyan
            jameeColor = glitch
            plusColor = if (neon == cGold) Color.WHITE else cGold
            cycle = Prefs.SPEED_VALUES[Prefs.speed(ctx)]

            val style = Prefs.style(ctx)
            var size = 42f
            when (style) {
                0 -> {
                    textPaint.typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
                    size = 42f
                }
                1 -> {
                    textPaint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    size = 36f
                }
                2 -> {
                    textPaint.typeface = Typeface.create("cursive", Typeface.BOLD)
                    size = 46f
                }
                else -> {
                    textPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                    size = 42f
                }
            }
            revealPaint.typeface = textPaint.typeface
            layoutName(size)
        }

        private fun layoutName(baseSize: Float) {
            var size = baseSize
            textPaint.textSize = size
            var widths = FloatArray(letters.length) { textPaint.measureText(letters[it].toString()) }
            var t = widths.sum() + 5f * (letters.length - 1)
            if (t > 256f) {
                size = size * 256f / t
                textPaint.textSize = size
                widths = FloatArray(letters.length) { textPaint.measureText(letters[it].toString()) }
                t = widths.sum() + 5f * (letters.length - 1)
            }
            total = t
            sx0 = (designW - t) / 2f
            var cur = sx0
            val p = FloatArray(letters.length)
            for (i in widths.indices) {
                p[i] = cur + widths[i] / 2f
                cur += widths[i] + 5f
            }
            pos = p
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            val canvas: Canvas? = try {
                holder.lockCanvas()
            } catch (e: Exception) {
                null
            }
            if (canvas == null) return
            try {
                render(canvas)
            } finally {
                try {
                    holder.unlockCanvasAndPost(canvas)
                } catch (e: Exception) {
                }
            }
        }

        private fun clamp(v: Float, a: Float, b: Float) = max(a, min(b, v))
        private fun ease(v: Float) = v * v * (3f - 2f * v)

        private fun oval(c: Canvas, ocx: Float, ocy: Float, rx: Float, ry: Float, f: Int, s: Int?) {
            rect.set(ocx - rx, ocy - ry, ocx + rx, ocy + ry)
            fill.color = f
            c.drawOval(rect, fill)
            if (s != null) {
                stroke.color = s
                stroke.strokeWidth = 1.5f
                c.drawOval(rect, stroke)
            }
        }

        private fun poly(c: Canvas, f: Int, s: Int?, vararg p: Float) {
            path.reset()
            path.moveTo(p[0], p[1])
            var i = 2
            while (i < p.size) {
                path.lineTo(p[i], p[i + 1])
                i += 2
            }
            path.close()
            fill.color = f
            c.drawPath(path, fill)
            if (s != null) {
                stroke.color = s
                stroke.strokeWidth = 1.5f
                c.drawPath(path, stroke)
            }
        }

        private fun limb(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, width: Float) {
            stroke.color = cEdge
            stroke.strokeWidth = width + 3f
            c.drawLine(x1, y1, x2, y2, stroke)
            stroke.color = cBody
            stroke.strokeWidth = width
            c.drawLine(x1, y1, x2, y2, stroke)
        }

        private fun drawReveal(c: Canvas, ct: Float, tm: Float) {
            val inT = clamp((ct - 830f) / 220f, 0f, 1f)
            val outT = clamp((ct - (cycle - 700f)) / 500f, 0f, 1f)
            val a = ease(inT) * (1f - ease(outT))
            if (a <= 0.01f) return
            val pop = 1f + 0.25f * (1f - ease(inT))

            var size = 26f
            revealPaint.textSize = size
            var ws = FloatArray(3) { revealPaint.measureText(revealParts[it]) }
            var tot = ws.sum()
            if (tot > 230f) {
                size = size * 230f / tot
                revealPaint.textSize = size
                ws = FloatArray(3) { revealPaint.measureText(revealParts[it]) }
                tot = ws.sum()
            }
            val colors = intArrayOf(neon, plusColor, jameeColor)

            c.save()
            c.translate(revealX, revealY)
            c.scale(pop, pop)
            var x0 = -tot / 2f
            for (i in 0 until 3) {
                revealPaint.color = colors[i]
                revealPaint.alpha = (a * 255f).toInt().coerceIn(0, 255)
                revealPaint.setShadowLayer(12f * sc, 0f, 0f, colors[i])
                val bob = sin(tm / 200f + i * 1.7f) * 1.5f
                c.drawText(revealParts[i], x0 + ws[i] / 2f, bob, revealPaint)
                x0 += ws[i]
            }
            revealPaint.clearShadowLayer()
            c.restore()
        }

        private fun render(c: Canvas) {
            val now = SystemClock.uptimeMillis()
            var ctL = now - start
            if (ctL > cycle) {
                start = now
                ctL = 0L
                pick()
            }
            val ct = ctL.toFloat()
            val tm = (now % 100000L).toFloat()
            val dtf = if (last == 0L) 1f else min(3f, (now - last) / 16.67f)
            last = now

            c.drawColor(Color.BLACK)
            if (w == 0 || h == 0) return

            sc = min(w / designW, h / designH)
            val ox = (w - designW * sc) / 2f
            val oy = h - designH * sc
            c.save()
            c.translate(ox, oy)
            c.scale(sc, sc)

            val ht = ct - 830f
            if (ht >= 0f && ht < 250f) {
                val s = (1f - ht / 250f) * 3f
                c.translate((Random.nextFloat() - 0.5f) * s, (Random.nextFloat() - 0.5f) * s)
            }

            val bmp = photo
            if (bmp != null) {
                c.drawBitmap(bmp, photoSrc, photoDst, photoPaint)
                c.drawRect(0f, photoDst.top, designW, photoDst.top + 70f, fadePaint)
            }

            stroke.color = Color.parseColor("#2A2A36")
            stroke.strokeWidth = 1f
            c.drawLine(4f, charFeetY + 1f, 78f, charFeetY + 1f, stroke)

            val tx = pos[hit]
            val ty = nameY - 14f

            if (ht >= 0f && !sparked) {
                sparked = true
                for (i in 0 until 18) {
                    val a = Random.nextFloat() * 2f * PI.toFloat()
                    val sp = 1f + Random.nextFloat() * 3.5f
                    sparks.add(
                        Spark(tx, ty, cos(a) * sp, sin(a) * sp, 1f, if (Random.nextBoolean()) cFlash else neon, false)
                    )
                }
            }

            var maxE = 0f
            for (i in letters.indices) {
                val dd = abs(i - hit)
                val t2 = ht - dd * 70f
                var e = if (t2 > 0f) clamp(1f - t2 / 900f, 0f, 1f) else 0f
                e *= if (i == hit) 1f else 0.75f
                maxE = max(maxE, e)
                val dx = sin(tm * 0.07f + i * 2f) * e * 5f
                val dy = cos(tm * 0.05f + i) * e * 4f - (if (i == hit) e * 8f else 0f)
                var al = 0.86f + 0.14f * sin(tm / 300f + i)
                if (sin(tm * 0.003f + i * 7.3f) > 0.975f) al = 0.35f
                val px = pos[i] + dx
                val py = nameY + dy
                val ch = letters[i].toString()

                if (e > 0.25f) {
                    textPaint.clearShadowLayer()
                    textPaint.color = glitch
                    textPaint.alpha = 204
                    c.drawText(ch, px + 4f, py, textPaint)
                    textPaint.color = neon
                    textPaint.alpha = 204
                    c.drawText(ch, px - 4f, py, textPaint)
                }
                val hot = e > 0.55f
                textPaint.setShadowLayer((14f + e * 22f) * sc, 0f, 0f, if (hot) Color.WHITE else neon)
                textPaint.color = if (hot) Color.WHITE else neon
                textPaint.alpha = (al * 255f).toInt().coerceIn(0, 255)
                c.drawText(ch, px, py, textPaint)
                textPaint.clearShadowLayer()
            }

            fill.color = neon
            fill.alpha = ((0.3f + 0.6f * maxE) * 255f).toInt().coerceIn(0, 255)
            c.drawRect(sx0, nameY + 22f, sx0 + total, nameY + 24f, fill)
            fill.alpha = 255

            drawReveal(c, ct, tm)

            val aim = when {
                ct < 700f -> ease(clamp(ct / 600f, 0f, 1f))
                ct < 1600f -> 1f
                else -> 1f - ease(clamp((ct - 1600f) / 500f, 0f, 1f))
            }
            val rc = if (ct >= 700f) exp(-(ct - 700f) / 120f) else 0f
            val by = sin(tm / 450f) * 1.2f

            val tlx = (tx - trX) / charK
            val tly = (ty - trY) / charK

            c.save()
            c.translate(trX, trY)
            c.scale(charK, charK)

            poly(c, cLeg, cEdge, cx - 12f, groundY - 92f, cx - 1f, groundY - 92f, cx - 3f, groundY - 8f, cx - 13f, groundY - 8f)
            poly(c, cLeg, cEdge, cx + 1f, groundY - 92f, cx + 13f, groundY - 92f, cx + 17f, groundY - 8f, cx + 6f, groundY - 8f)
            poly(c, cBoot, cEdge, cx - 17f, groundY - 8f, cx - 3f, groundY - 8f, cx - 3f, groundY, cx - 19f, groundY)
            poly(c, cBoot, cEdge, cx + 5f, groundY - 8f, cx + 18f, groundY - 8f, cx + 25f, groundY, cx + 5f, groundY)

            c.save()
            c.translate(0f, by)

            oval(c, cx - 6f, groundY - 158f, 17f, 10f, cBody, cEdge)
            poly(
                c, cBody, cEdge,
                cx - 16f, groundY - 152f, cx + 14f, groundY - 152f, cx + 18f, groundY - 120f,
                cx + 14f, groundY - 86f, cx - 14f, groundY - 86f, cx - 19f, groundY - 120f
            )
            stroke.color = cEdge
            stroke.strokeWidth = 1f
            c.drawLine(cx - 10f, groundY - 104f, cx + 10f, groundY - 104f, stroke)
            smallPaint.color = neon
            smallPaint.alpha = 217
            c.drawText("R", cx + 1f, groundY - 116f, smallPaint)

            val s1x = cx + 10f
            val s1y = groundY - 148f
            val s2x = cx - 8f
            val s2y = groundY - 148f
            val aimA = atan2(tly - s1y, tlx - s1x)
            val a = 1.2f + (aimA - 1.2f) * aim - rc * 0.22f
            val gx = s1x + 34f * cos(a)
            val gy = s1y + 34f * sin(a)

            limb(c, s2x, s2y, gx, gy + 2f, 9f)
            limb(c, s1x, s1y, gx, gy, 10f)

            val sl = rc * 4f
            c.save()
            c.translate(gx, gy)
            c.rotate(a * 180f / PI.toFloat())
            poly(c, cGunGrip, cGunGripEdge, -9f, 1f, 3f, 1f, 0f, 19f, -12f, 17f)
            rect.set(3f, 3f, 13f, 13f)
            stroke.color = cGunGripEdge
            stroke.strokeWidth = 1.5f
            c.drawArc(rect, 0f, 180f, false, stroke)
            poly(c, cGunFrame, cGunFrameEdge, -2f, 1f, 24f, 1f, 24f, 6f, -2f, 6f)
            poly(
                c, cGunSlide, cGunSlideEdge,
                -8f - sl, -7f, 32f - sl, -7f, 34f - sl, -4f, 34f - sl, 1f, -8f - sl, 1f
            )
            stroke.color = cGunSlideEdge
            stroke.strokeWidth = 0.8f
            for (k in 0 until 4) {
                val lx = -5f - sl + k * 2.2f
                c.drawLine(lx, -6f, lx, 0f, stroke)
            }
            fill.color = cGunSlideEdge
            c.drawRect(-8f - sl, -9f, -5f - sl, -7f, fill)
            c.drawRect(29f - sl, -9f, 31f - sl, -7f, fill)
            c.restore()

            oval(c, gx, gy + 1f, 4.5f, 4.5f, Color.parseColor("#0A0A0E"), cEdge)

            val mx = gx + (34f - sl) * cos(a)
            val my = gy + (34f - sl) * sin(a)

            val hx = cx + 3f
            val hy = groundY - 172f
            oval(c, hx, hy, 19f, 19f, cHood, cEdge)
            oval(c, hx + 4f, hy + 1f, 12f, 13f, cSkin, null)

            path.reset()
            path.moveTo(hx - 12f, hy - 6f)
            path.quadTo(hx + 4f, hy - 11f, hx + 20f, hy - 5f)
            path.lineTo(hx + 20f, hy - 24f)
            path.lineTo(hx - 12f, hy - 24f)
            path.close()
            fill.color = cHood
            c.drawPath(path, fill)

            path.reset()
            path.moveTo(hx - 9f, hy + 3f)
            path.quadTo(hx + 6f, hy, hx + 17f, hy + 3f)
            path.lineTo(hx + 16f, hy + 13f)
            path.quadTo(hx + 4f, hy + 19f, hx - 9f, hy + 11f)
            path.close()
            fill.color = cMask
            c.drawPath(path, fill)
            stroke.color = cMaskEdge
            stroke.strokeWidth = 1f
            c.drawPath(path, stroke)

            val off = aim * 1.5f
            val glow = 5f + 2f * sin(tm / 260f)
            fill.color = cEye
            fill.alpha = 70
            c.drawCircle(hx + 5f + off, hy - 3f, 3.4f + glow, fill)
            c.drawCircle(hx + 14f + off, hy - 3f, 3.4f + glow, fill)
            fill.alpha = 255
            oval(c, hx + 5f + off, hy - 3f, 3.4f, 2.2f, cEye, null)
            oval(c, hx + 14f + off, hy - 3f, 3.4f, 2.2f, cEye, null)
            fill.color = Color.WHITE
            fill.alpha = 204
            c.drawRect(hx + 5f + off, hy - 4f, hx + 6.4f + off, hy - 2.6f, fill)
            c.drawRect(hx + 14f + off, hy - 4f, hx + 15.4f + off, hy - 2.6f, fill)
            fill.alpha = 255
            stroke.color = cMask
            stroke.strokeWidth = 2.2f
            c.drawLine(hx + 1f + off, hy - 8f, hx + 9f + off, hy - 5.5f, stroke)
            c.drawLine(hx + 19f + off, hy - 8f, hx + 11f + off, hy - 5.5f, stroke)

            c.restore()

            if (ct >= 700f && !cased) {
                cased = true
                sparks.add(
                    Spark(trX + charK * gx, trY + charK * (gy + by - 4f), -1.2f, -2.2f, 1.4f, cBrass, true)
                )
            }

            if (ct >= 700f && ct < 790f) {
                c.save()
                c.translate(mx, my + by)
                c.rotate(ct * 0.05f * 180f / PI.toFloat())
                path.reset()
                for (i in 0 until 16) {
                    val r = if (i % 2 == 1) 12f else 30f
                    val ang = i * PI.toFloat() / 8f
                    val px = cos(ang) * r
                    val py = sin(ang) * r
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                fill.color = cFlash
                c.drawPath(path, fill)
                fill.color = Color.WHITE
                c.drawCircle(0f, 0f, 9f, fill)
                c.restore()
            }

            if (ct >= 700f && ct < 835f) {
                val p = clamp((ct - 700f) / 130f, 0f, 1f)
                val q = max(0f, p - 0.35f)
                val sy = my + by
                val hxp = mx + (tlx - mx) * p
                val hyp = sy + (tly - sy) * p
                val txp = mx + (tlx - mx) * q
                val typ = sy + (tly - sy) * q
                stroke.color = neon
                stroke.alpha = 128
                stroke.strokeWidth = 12f
                c.drawLine(txp, typ, hxp, hyp, stroke)
                stroke.color = Color.WHITE
                stroke.alpha = 255
                stroke.strokeWidth = 4.5f
                c.drawLine(txp, typ, hxp, hyp, stroke)
            }

            c.restore()

            val it = sparks.iterator()
            while (it.hasNext()) {
                val s = it.next()
                s.x += s.vx * dtf
                s.y += s.vy * dtf
                s.vy += 0.14f * dtf
                s.life -= (if (s.casing) 0.025f else 0.03f) * dtf
                if (s.life <= 0f) {
                    it.remove()
                    continue
                }
                fill.color = s.color
                fill.alpha = (clamp(s.life, 0f, 1f) * 255f).toInt()
                if (s.casing) c.drawRect(s.x, s.y, s.x + 3f, s.y + 1.5f, fill)
                else c.drawRect(s.x, s.y, s.x + 3f, s.y + 3f, fill)
                fill.alpha = 255
            }

            c.restore()
        }
    }
}
