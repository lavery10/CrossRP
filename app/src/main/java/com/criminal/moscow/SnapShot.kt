package com.criminal.moscow

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.widget.ImageView
import com.criminal.moscow.core.Samp.activity
import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.min

class SnapShot {

    companion object {

        @JvmField val AUTHOR: String = "Echo Cross"

        private const val FLIP_GL_VERTICAL = false

        @JvmField val SNAP_PED        = 0
        @JvmField val SNAP_CAR        = 1
        @JvmField val SNAP_OBJ        = 2
        @JvmField val SNAP_PLATE      = 3
        @JvmField val SNAP_TEXTURE    = 4
        @JvmField val SNAP_PED_PLAYER = 5

        private const val TAG_NEEDS_FLIP = "needs_gl_flip"

        private const val PASSPORT_FLIP_NONE  = "none"
        private const val PASSPORT_FLIP_VERT  = "v"
        private const val PASSPORT_FLIP_R180  = "r180"

        // 🔹 ID для хранения skinId в ImageView
        private val SNAPSHOT_SKIN_TAG = R.id.character_img

        // JNI
        external fun nativeEntitySnapAddToQueue(
            id: Int,
            imageView: ImageView?,
            type: Int,
            modelid: Int,
            color1: Int,
            color2: Int,
            zoom: Float,
            rotX: Float,
            rotY: Float,
            rotZ: Float,
            offSetX: Float = 0f,
            offSetY: Float = 0f,
            offSetZ: Float = 0f
        )

        /* ===================== ПАСПОРТНЫЙ ПАЙПЛАЙН ===================== */

        @JvmStatic
        fun enqueuePassportHeadshot(imageView: ImageView, skinId: Int) {
            val zoom  = 0.92f
            val yaw   = 0.0f
            val pitch = -6.0f
            val roll  = 0.0f
            val vertShift = 0.95f
            val cropW = 0.60f
            val cropH = 0.55f

            // Сохраняем skinId в теге ImageView
            imageView.setTag(SNAPSHOT_SKIN_TAG, skinId)

            enqueuePassportHeadshotMapped(
                imageView, skinId,
                zoom, yaw, pitch, roll,
                offX = 0f, offY = 0f, offZ = 0f,
                vertShift = vertShift, cropW = cropW, cropH = cropH,
                flipMode = PASSPORT_FLIP_VERT
            )
        }

        @JvmStatic
        fun updateHeadshotSilently(skinId: Int) {
            try {
                // создаём временный скрытый ImageView (рендер без UI)
                val iv = ImageView(activity).apply {
                    alpha = 0f
                    visibility = ImageView.INVISIBLE
                }

                // ставим тег и просим JNI отрендерить голову заново
                enqueuePassportHeadshot(iv, skinId)

            } catch (e: Exception) {
                android.util.Log.e("SnapShot", "updateHeadshotSilently() failed", e)
            }
        }


        @JvmStatic
        fun enqueuePassportHeadshotMapped(
            imageView: ImageView,
            skinId: Int,
            zoom: Float,
            yaw: Float,
            pitch: Float,
            roll: Float,
            offX: Float,
            offY: Float,
            offZ: Float,
            vertShift: Float,
            cropW: Float = 0.60f,
            cropH: Float = 0.50f,
            flipMode: String = PASSPORT_FLIP_NONE
        ) {
            activity.runOnUiThread {
                imageView.alpha = 0f
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                imageView.tag = buildPassportTag(vertShift, cropW, cropH, flipMode)
                imageView.setTag(SNAPSHOT_SKIN_TAG, skinId) // тоже тэгируем
                nativeEntitySnapAddToQueue(
                    0, imageView, SNAP_PED, skinId,
                    0, 0,
                    zoom,
                    pitch,
                    roll,
                    yaw,
                    offX, offY, offZ
                )
            }
        }

        /* ===================== ОБЩИЕ ПЕДЫ (инвентарь/прочее) ===================== */

        @JvmStatic
        fun enqueuePed(
            imageView: ImageView,
            skinId: Int,
            zoom: Float,
            dist: Float,
            yaw: Float,
            pitch: Float,
            offX: Float,
            offY: Float,
            offZ: Float
        ) {
            activity.runOnUiThread {
                imageView.alpha = 0f
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                imageView.setTag(SNAPSHOT_SKIN_TAG, skinId)
                if (imageView.tag == "passport_crop") {
                    imageView.tag = buildPassportTag(vertShift = 0.45f, flipMode = PASSPORT_FLIP_NONE)
                }
                nativeEntitySnapAddToQueue(
                    0, imageView, SNAP_PED, skinId,
                    0, 0,
                    zoom,
                    pitch,
                    0f,
                    yaw,
                    offX, offY, offZ
                )
            }
        }

        /* ===================== ПОСТОБРАБОТКА КАДРА ===================== */

        @JvmStatic
        fun setToImageView(imageView: ImageView, bytes: ByteArray, width: Int, height: Int) {
            android.util.Log.d("SnapShot", "setToImageView: w=$width h=$height tag=${imageView.tag}")
            activity.runOnUiThread {
                var bmp = bitmapFromRgba(width, height, bytes).apply { setHasAlpha(true) }

                val tagStr = imageView.tag?.toString() ?: ""
                val cfg = parsePassportTag(tagStr)
                val needsFlipByTag = tagStr.contains(TAG_NEEDS_FLIP)

                if (cfg != null) {
                    when (cfg.flipMode) {
                        PASSPORT_FLIP_VERT -> bmp = flipVertical(bmp)
                        PASSPORT_FLIP_R180 -> bmp = rotate180(bmp)
                    }
                } else if (FLIP_GL_VERTICAL || needsFlipByTag) {
                    bmp = flipVertical(bmp)
                }

                if (cfg != null) {
                    val padTopPx = (height * (0.16f + clamp(cfg.vertShift, 0f, 1f) * 0.22f)).toInt()
                    val paddedH = height + padTopPx
                    val padded = Bitmap.createBitmap(width, paddedH, Bitmap.Config.ARGB_8888)
                    val c = Canvas(padded)
                    val srcTop = Rect(0, 0, width, 1)
                    val dstTop = Rect(0, 0, width, padTopPx)
                    c.drawBitmap(bmp, srcTop, dstTop, null)
                    c.drawBitmap(bmp, 0f, padTopPx.toFloat(), null)

                    val W = padded.width
                    val H = padded.height
                    val cropW = (W * clamp01(cfg.cropW)).toInt()
                    val cropH = (H * clamp01(max(0.46f, cfg.cropH))).toInt()
                    val x = max(0, (W - cropW) / 2)
                    val baseYTop = (H * 0.12f).toInt()
                    val extraY = (H * clamp(cfg.vertShift, -1.0f, 1.0f)).toInt()
                    var yTop = baseYTop - extraY
                    val contentTop = padTopPx
                    val guard = (H * 0.06f).toInt()
                    val minY = max(0, contentTop - guard)
                    yTop = min(max(minY, yTop), max(0, H - cropH))
                    bmp = try { Bitmap.createBitmap(padded, x, yTop, cropW, cropH) } catch (_: Throwable) { padded }
                }

                val vw = imageView.width
                val vh = imageView.height
                if (vw > 0 && vh > 0) {
                    val scaleFactor =
                        if (vw >= bmp.width * 1.2f || vh >= bmp.height * 1.2f) 3 else 0
                    if (scaleFactor >= 2) {
                        val upW = bmp.width * scaleFactor
                        val upH = bmp.height * scaleFactor
                        try {
                            bmp = Bitmap.createScaledBitmap(bmp, upW, upH, true)
                        } catch (_: Throwable) { }
                    }
                }

                val drawable = BitmapDrawable(imageView.resources, bmp).apply {
                    isFilterBitmap = true
                    setDither(true)
                }
                imageView.setImageDrawable(drawable)

                // 💾 Сохраняем последний снапшот и skinId
                val skinIdFromTag = imageView.getTag(SNAPSHOT_SKIN_TAG) as? Int ?: -1
                rememberLastSnapshot(bmp, skinIdFromTag)

                val upByReq = cfg?.let { clamp(0.06f + it.vertShift * 0.18f, 0f, 0.16f) } ?: 0f
                imageView.post { applyHeadroom(imageView, upBy = upByReq) }
                imageView.animate().alpha(1.0f).setDuration(150).start()
            }
        }

        /* ===================== КЭШ СНАПШОТА ===================== */

        private var lastSnapshot: Bitmap? = null
        private var lastSkinId: Int = -1

        @JvmStatic
        fun rememberLastSnapshot(bmp: Bitmap, skinId: Int) {
            lastSnapshot = bmp
            lastSkinId = skinId
        }

        @JvmStatic
        fun getLastSnapshot(): Bitmap? = lastSnapshot

        @JvmStatic
        fun getLastSkinId(): Int = lastSkinId

        @JvmStatic
        fun setLastSnapshotTo(imageView: ImageView) {
            activity.runOnUiThread {
                if (lastSnapshot != null) {
                    val drawable = BitmapDrawable(imageView.resources, lastSnapshot!!).apply {
                        isFilterBitmap = true
                        setDither(true)
                    }
                    imageView.setImageDrawable(drawable)
                    imageView.alpha = 1f
                } else {
                    imageView.setImageResource(android.R.color.transparent)
                }
            }
        }

        /* ===================== УТИЛИТЫ ===================== */

        @JvmStatic
        fun markNeedsFlip(imageView: ImageView) {
            val cur = imageView.tag?.toString()
            imageView.tag = if (cur.isNullOrEmpty()) TAG_NEEDS_FLIP else "$cur;$TAG_NEEDS_FLIP"
        }

        @JvmStatic
        fun bitmapFromRgba(width: Int, height: Int, bytes: ByteArray): Bitmap {
            val buffer = ByteBuffer.wrap(bytes)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(buffer)
            return bmp
        }

        private fun flipVertical(bmp: Bitmap): Bitmap {
            val m = Matrix().apply { preScale(1f, -1f) }
            return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, false)
        }

        private fun rotate180(bmp: Bitmap): Bitmap {
            val m = Matrix().apply { postRotate(180f, bmp.width / 2f, bmp.height / 2f) }
            return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        }

        private fun applyHeadroom(imageView: ImageView, upBy: Float = 0.0f) {
            if (upBy <= 0f) return
            val d = imageView.drawable ?: return
            val vw = imageView.width.toFloat()
            val vh = imageView.height.toFloat()
            if (vw <= 0f || vh <= 0f) return
            val bw = max(1, d.intrinsicWidth).toFloat()
            val bh = max(1, d.intrinsicHeight).toFloat()
            val baseScale = max(vw / bw, vh / bh)
            val verticalMarginPx = (bh * baseScale - vh) / 2f
            val maxUpBy = if (verticalMarginPx > 0) verticalMarginPx / vh else 0f
            val useUpBy = clamp(upBy, 0f, maxUpBy)
            val tx = (vw - bw * baseScale) / 2f
            val tyCenter = (vh - bh * baseScale) / 2f
            val ty = tyCenter - useUpBy * vh
            val m = Matrix()
            m.setScale(baseScale, baseScale)
            m.postTranslate(tx, ty)
            imageView.scaleType = ImageView.ScaleType.MATRIX
            imageView.imageMatrix = m
        }

        private data class PassportCropConfig(
            val vertShift: Float,
            val cropW: Float,
            val cropH: Float,
            val flipMode: String = PASSPORT_FLIP_NONE
        )

        private fun buildPassportTag(
            vertShift: Float,
            cropW: Float = 0.60f,
            cropH: Float = 0.50f,
            flipMode: String = PASSPORT_FLIP_NONE
        ): String {
            return "passport_crop;v=$vertShift;w=$cropW;h=$cropH;f=$flipMode"
        }

        private fun parsePassportTag(tag: Any?): PassportCropConfig? {
            val s = tag as? String ?: return null
            if (!s.startsWith("passport_crop")) return null
            var v = 0f; var w = 0.60f; var h = 0.50f; var f = PASSPORT_FLIP_NONE
            s.split(';').drop(1).forEach {
                when {
                    it.startsWith("v=") -> v = it.substringAfter("v=").toFloatOrNull() ?: v
                    it.startsWith("w=") -> w = it.substringAfter("w=").toFloatOrNull() ?: w
                    it.startsWith("h=") -> h = it.substringAfter("h=").toFloatOrNull() ?: h
                    it.startsWith("f=") -> {
                        val raw = it.substringAfter("f=").lowercase()
                        f = when (raw) {
                            PASSPORT_FLIP_VERT, PASSPORT_FLIP_R180 -> raw
                            else -> PASSPORT_FLIP_NONE
                        }
                    }
                }
            }
            return PassportCropConfig(v, w, h, f)
        }

        private fun clamp(x: Float, a: Float, b: Float): Float = max(a, min(b, x))
        private fun clamp01(x: Float): Float = clamp(x, 0f, 1f)
    }
}
