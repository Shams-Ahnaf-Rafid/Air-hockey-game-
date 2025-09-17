package com.example.opengldemo

import android.os.Bundle
import android.opengl.GLSurfaceView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OpenGLContent()
        }
    }

    @Composable
    fun OpenGLContent() {
        AndroidView(factory = { context ->
            val glView = GLSurfaceView(context)
            glView.setEGLContextClientVersion(2)

            val renderer = AirHockeyRenderer(context)
            glView.setRenderer(renderer)
            glView.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY

            // Handle touch input
            glView.setOnTouchListener { v, event ->
                val normalizedX = (event.x / v.width.toFloat()) * 2 - 1
                val normalizedY = -((event.y / v.height.toFloat()) * 2 - 1) // flip Y

                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        glView.queueEvent {
                            renderer.handleTouchPress(normalizedX, normalizedY)
                            glView.requestRender()
                        }
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        glView.queueEvent {
                            renderer.handleTouchDrag(normalizedX, normalizedY)
                            glView.requestRender()
                        }
                    }
                }
                true
            }

            glView
        })
    }
}
