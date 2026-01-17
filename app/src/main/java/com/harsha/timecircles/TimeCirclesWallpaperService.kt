package com.harsha.timecircles

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import java.util.*

class TimeCirclesWallpaperService : WallpaperService() {

    enum class Mode { WEEK, MONTH, YEAR }

    override fun onCreateEngine(): Engine {
        return TimeCirclesEngine()
    }

    inner class TimeCirclesEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val drawRunnable = Runnable { draw() }
        private var visible = false

        private val backgroundPaint = Paint().apply { color = Color.BLACK }
        private val pastPaint = Paint().apply {
            color = Color.RED
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        private val futurePaint = Paint().apply {
            color = Color.DKGRAY
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        private val todayPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        private val textPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 100f
        }
        private val subTextPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 40f
        }

        private var mode = Mode.MONTH
        private var pulseValue = 0f
        private var pulseDirection = 1

        private val prefs = getSharedPreferences("wallpaper_prefs", Context.MODE_PRIVATE)

        init {
            setTouchEventsEnabled(true)
            // Load the saved mode on startup
            val savedMode = prefs.getString("selected_mode", Mode.MONTH.name)
            mode = try { Mode.valueOf(savedMode!!) } catch (e: Exception) { Mode.MONTH }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                draw()
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            this.visible = false
            handler.removeCallbacks(drawRunnable)
        }

        override fun onTouchEvent(event: MotionEvent) {
            if (event.action == MotionEvent.ACTION_DOWN) {
                val x = event.x
                val y = event.y
                
                // Get display width for coordinate calculation
                val width = surfaceHolder.surfaceFrame.width()
                val centerX = width / 2f
                val spacing = 200f
                
                // Increased touch area for easier tapping
                if (y < 400) { 
                    val newMode = when {
                        x < centerX - (spacing / 2) -> Mode.WEEK
                        x > centerX + (spacing / 2) -> Mode.YEAR
                        else -> Mode.MONTH
                    }
                    
                    if (newMode != mode) {
                        mode = newMode
                        prefs.edit().putString("selected_mode", mode.name).apply()
                        draw()
                    }
                }
            }
            super.onTouchEvent(event)
        }

        private fun draw() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    drawContent(canvas)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            handler.removeCallbacks(drawRunnable)
            if (visible) {
                updatePulse()
                handler.postDelayed(drawRunnable, 50)
            }
        }

        private fun updatePulse() {
            pulseValue += 0.05f * pulseDirection
            if (pulseValue > 1f || pulseValue < 0f) {
                pulseDirection *= -1
            }
        }

        private fun drawContent(canvas: Canvas) {
            canvas.drawRect(0f, 0f, canvas.width.toFloat(), canvas.height.toFloat(), backgroundPaint)

            val calendar = Calendar.getInstance()
            val currentDayInPeriod: Int
            val totalInPeriod: Int
            
            when (mode) {
                Mode.WEEK -> {
                    totalInPeriod = 7
                    currentDayInPeriod = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
                }
                Mode.MONTH -> {
                    totalInPeriod = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                    currentDayInPeriod = calendar.get(Calendar.DAY_OF_MONTH)
                }
                Mode.YEAR -> {
                    totalInPeriod = calendar.getActualMaximum(Calendar.DAY_OF_YEAR)
                    currentDayInPeriod = calendar.get(Calendar.DAY_OF_YEAR)
                }
            }

            val passedDaysCount = currentDayInPeriod - 1
            val percentage = (currentDayInPeriod.toFloat() / totalInPeriod * 100).toInt()
            
            val displayModeText = when(mode) {
                Mode.WEEK -> "of the week completed"
                Mode.MONTH -> "of the month completed"
                Mode.YEAR -> "of the year completed"
            }

            // Draw Circles
            val cols = when (mode) {
                Mode.WEEK -> 7
                Mode.MONTH -> 7
                Mode.YEAR -> 20 // Increased columns for Year mode to keep it compact
            }
            
            val margin = 40f
            val availableWidth = canvas.width - 2 * margin
            val circleSpacing = availableWidth / cols
            val radius = circleSpacing * 0.4f
            
            val startY = canvas.height * 0.22f // Moved grid slightly up
            
            for (i in 0 until totalInPeriod) {
                val row = i / cols
                val col = i % cols
                val cx = margin + col * circleSpacing + circleSpacing / 2
                val cy = startY + row * circleSpacing
                
                when {
                    i < passedDaysCount -> canvas.drawCircle(cx, cy, radius, pastPaint)
                    i == passedDaysCount -> {
                        val pulseRadius = radius + (5f * pulseValue)
                        canvas.drawCircle(cx, cy, pulseRadius, todayPaint)
                    }
                    else -> canvas.drawCircle(cx, cy, radius, futurePaint)
                }
            }

            // Draw Text - Moved up as requested
            val centerX = canvas.width / 2f
            val bottomY = canvas.height * 0.78f // Changed from 0.85f to move it up ~1.5cm
            canvas.drawText("$percentage%", centerX, bottomY, textPaint)
            canvas.drawText(displayModeText, centerX, bottomY + 60f, subTextPaint)
            
            // Mode buttons at top
            drawModeButtons(canvas)
        }

        private fun drawModeButtons(canvas: Canvas) {
            val centerX = canvas.width / 2f
            val topY = 150f
            val spacing = 200f
            
            val activePaint = Paint(subTextPaint).apply { 
                color = Color.WHITE
                isFakeBoldText = true 
                textSize = 50f 
            }
            val inactivePaint = Paint(subTextPaint).apply { 
                color = Color.GRAY 
                textSize = 40f
            }

            canvas.drawText("WEEK", centerX - spacing, topY, if (mode == Mode.WEEK) activePaint else inactivePaint)
            canvas.drawText("MONTH", centerX, topY, if (mode == Mode.MONTH) activePaint else inactivePaint)
            canvas.drawText("YEAR", centerX + spacing, topY, if (mode == Mode.YEAR) activePaint else inactivePaint)
        }
    }
}
