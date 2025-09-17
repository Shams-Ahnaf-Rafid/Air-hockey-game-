package com.example.opengldemo

import android.content.Context
import android.opengl.GLES20.*
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.opengldemo.Geometry.minus
import com.example.opengldemo.Geometry.vectorBetween
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class AirHockeyRenderer(private val context: Context) : GLSurfaceView.Renderer {

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val viewProjectionMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val modelViewProjectionMatrix = FloatArray(16)

    private val leftBound : Float = -0.5f
    private val rightBound : Float = 0.5f
    private val nearBound : Float = -0.8f
    private val farBound : Float = 0.8f

    private lateinit var table: Table
    private lateinit var mallet: Mallet
    private lateinit var mallet2: Mallet
    private lateinit var puck: Puck

    private lateinit var textureProgram: TextureShaderProgram
    private lateinit var colorProgram: ColorShaderProgram

    private var texture = 0

    private var malletPosition = Geometry.Point(0f, 0.075f, 0.6f)
    private var malletPosition2 = Geometry.Point (0f, 0.075f, -0.6f)
    private var puckPosition = Geometry.Point(0f, 0.01f, 0f)
    private var puckVelocity = Geometry.Vector(0f, 0f, 0f)

    private var previousMalletPosition = malletPosition
    private var previousMalletPosition2 = malletPosition2
    private var malletPressed = false
    private var malletPressed2 = false
    private var malletHitPuckLastFrame = false
    private var malletHitPuckLastFrame2 = false

    override fun onSurfaceCreated(glUnused: GL10?, config: EGLConfig?) {
        glClearColor(0f, 0f, 0f, 1f)

        table = Table()
        mallet = Mallet(0.08f, 0.15f, 32)
        mallet2 = Mallet(0.08f, 0.15f, 32)
        puck = Puck(0.06f, 0.02f, 32)

        textureProgram = TextureShaderProgram(context)
        colorProgram = ColorShaderProgram(context)

        texture = TextureHelper.loadTexture(context, R.drawable.air_hockey_surface)
    }

    override fun onSurfaceChanged(glUnused: GL10?, width: Int, height: Int) {
        glViewport(0, 0, width, height)
        MatrixHelper.perspectiveM(projectionMatrix, 60f, width.toFloat() / height, 1f, 10f)

        Matrix.setLookAtM(
            viewMatrix, 0,
            0f, 1.2f, 2.2f,
            0f, 0f, 0f,
            0f, 1f, 0f
        )
    }



    override fun onDrawFrame(glUnused: GL10?) {
        glClear(GL_COLOR_BUFFER_BIT)
        Matrix.multiplyMM(viewProjectionMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        positionTableInScene()
        textureProgram.useProgram()
        textureProgram.setUniforms(modelViewProjectionMatrix, texture)
        table.bindData(textureProgram)
        table.draw()

        positionObjectInScene(malletPosition.x, mallet.height / 2f, malletPosition.z)
        colorProgram.useProgram()
        colorProgram.setUniforms(modelViewProjectionMatrix, 0f, 0f, 1f)
        mallet.bindData(colorProgram)
        mallet.draw()

        positionObjectInScene(malletPosition2.x, mallet2.height / 2f, malletPosition2.z)
        colorProgram.useProgram()
        colorProgram.setUniforms(modelViewProjectionMatrix, 1f, 0f, 0f)
        mallet2.bindData(colorProgram)
        mallet2.draw()

        puckPosition = puckPosition.translate(puckVelocity)
        puckVelocity = puckVelocity.scale(0.99f)


        if (puckPosition.x < leftBound + puck.radius || puckPosition.x > rightBound - puck.radius) {
            puckVelocity = Geometry.Vector(-puckVelocity.x, puckVelocity.y, puckVelocity.z).scale(0.99f)
        }
        if (puckPosition.z < nearBound + puck.radius || puckPosition.z > farBound - puck.radius) {
            puckVelocity = Geometry.Vector(puckVelocity.x, puckVelocity.y, -puckVelocity.z).scale(0.99f)
        }

        puckPosition = Geometry.Point(
            clamp(puckPosition.x, leftBound + puck.radius, rightBound - puck.radius),
            puck.height / 2f,
            clamp(puckPosition.z, nearBound + puck.radius, farBound - puck.radius)
        )

//        val distance = vectorBetween(malletPosition, puckPosition).length()
//        val malletMovement = vectorBetween(previousMalletPosition, malletPosition)
//
//        if (distance <= puck.radius + mallet.radius) {
//            puckVelocity = malletMovement.scale(1.2f)
//        }
//
//
//
//        val distance2 = vectorBetween(malletPosition2, puckPosition).length()
//        val malletMovement2 = vectorBetween(previousMalletPosition2, malletPosition2)
//
//        if (distance2 <= puck.radius + mallet2.radius) {
//            puckVelocity = malletMovement2.scale(1.2f)
//        }

        // --- Mallet 1 reflection
        val distance = vectorBetween(malletPosition, puckPosition).length()
        val malletMovement = vectorBetween(previousMalletPosition, malletPosition)

        if (distance <= puck.radius + mallet.radius) {
            if (malletMovement.length() > 0.001f) {
                puckVelocity = malletMovement.scale(1f)
            } else {
                val toMallet = vectorBetween(puckPosition, malletPosition).normalize()
                val dot = puckVelocity.normalize().dotProduct(toMallet)

                if (dot > 0f) {
                    val normal = vectorBetween(puckPosition, malletPosition).normalize()
                    puckVelocity = reflectVector(puckVelocity, normal).scale(1f)
                }
            }
        }

// --- Mallet 2 reflection
        val distance2 = vectorBetween(malletPosition2, puckPosition).length()
        val malletMovement2 = vectorBetween(previousMalletPosition2, malletPosition2)

        if (distance2 <= puck.radius + mallet2.radius) {
            if (malletMovement2.length() > 0.001f) {
                puckVelocity = malletMovement2.scale(1f)
            } else {
                val toMallet = vectorBetween(puckPosition, malletPosition2).normalize()
                val dot = puckVelocity.normalize().dotProduct(toMallet)

                if (dot > 0f) {
                    val normal = vectorBetween(puckPosition, malletPosition2).normalize()
                    puckVelocity = reflectVector(puckVelocity, normal).scale(1f)
                }
            }
        }

        // Draw puck
        positionObjectInScene(puckPosition.x, puck.height / 2f, puckPosition.z)
        colorProgram.setUniforms(modelViewProjectionMatrix, 1f, 1f, 1f)
        puck.bindData(colorProgram)
        puck.draw()

        previousMalletPosition = malletPosition
        previousMalletPosition2 = malletPosition2
    }

    fun handleTouchPress(normalizedX: Float, normalizedY: Float) {
        val ray = convertNormalized2DPointToRay(normalizedX, normalizedY)
        val plane = Geometry.Plane(Geometry.Point(0f, 0f, 0f), Geometry.Vector(0f, 1f, 0f))
        val touchedPoint = plane.intersectionPoint(ray)
        val malletBoundingSphere = Geometry.Sphere(Geometry.Point(
            malletPosition.x,
            malletPosition.y,
            malletPosition.z),
            mallet.height/2f)

        malletPressed = Geometry.intersects(malletBoundingSphere, ray)

        val malletBoundingSphere2 = Geometry.Sphere(Geometry.Point(
            malletPosition2.x,
            malletPosition2.y,
            malletPosition2.z),
            mallet2.height/2f)

        malletPressed2 = Geometry.intersects(malletBoundingSphere2, ray)

        if (touchedPoint != null) {
            val distance = vectorBetween(
                Geometry.Point(malletPosition.x, 0f, malletPosition.z),
                touchedPoint
            ).length()
            if (distance <= mallet.radius) {
                malletPressed = true
            }
            val distance2 = vectorBetween(
                Geometry.Point(malletPosition2.x, 0f, malletPosition2.z),
                touchedPoint
            ).length()
            if (distance2 <= mallet2.radius) {
                malletPressed2 = true
            }
        }
    }

    fun handleTouchDrag(normalizedX: Float, normalizedY: Float) {
        if (malletPressed) {
            val ray = convertNormalized2DPointToRay(normalizedX, normalizedY)
            val plane = Geometry.Plane(Geometry.Point(0f, 0f, 0f), Geometry.Vector(0f, 1f, 0f))
            val touchedPoint = plane.intersectionPoint(ray) ?: return

            val newMalletPosition = Geometry.Point(
                clamp(touchedPoint.x, leftBound + mallet.radius, rightBound - mallet.radius),
                mallet.height / 2f,
                clamp(touchedPoint.z, mallet.radius, farBound - mallet.radius)
            )

            val distance = vectorBetween(newMalletPosition, puckPosition).length()

            if (distance <= (puck.radius + mallet.radius)) {
                if (!malletHitPuckLastFrame) {
                    puckVelocity = vectorBetween(previousMalletPosition, newMalletPosition)
                    malletHitPuckLastFrame = true
                }
            } else {
                malletHitPuckLastFrame = false
            }

            previousMalletPosition = malletPosition
            malletPosition = newMalletPosition

        }
        else if (malletPressed2){

            val ray = convertNormalized2DPointToRay(normalizedX, normalizedY)
            val plane = Geometry.Plane(Geometry.Point(0f, 0f, 0f), Geometry.Vector(0f, 1f, 0f))
            val touchedPoint = plane.intersectionPoint(ray) ?: return

            val newMalletPosition = Geometry.Point(
                clamp(touchedPoint.x, leftBound + mallet2.radius, rightBound - mallet2.radius),
                mallet2.height / 2f,
                clamp(touchedPoint.z, nearBound+mallet2.radius, 0f)
            )

            val distance = vectorBetween(newMalletPosition, puckPosition).length()

            if (distance <= (puck.radius + mallet2.radius)) {
                if (!malletHitPuckLastFrame2) {
                    puckVelocity = vectorBetween(previousMalletPosition2, newMalletPosition)
                    malletHitPuckLastFrame2 = true
                }
            } else {
                malletHitPuckLastFrame2 = false
            }

            previousMalletPosition2 = malletPosition2
            malletPosition2 = newMalletPosition
        }
        else return
    }


    private fun positionTableInScene() {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, -90f, 1f, 0f, 0f)
        Matrix.multiplyMM(modelViewProjectionMatrix, 0, viewProjectionMatrix, 0, modelMatrix, 0)
    }

    private fun positionObjectInScene(x: Float, y: Float, z: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.multiplyMM(modelViewProjectionMatrix, 0, viewProjectionMatrix, 0, modelMatrix, 0)
    }

    private fun convertNormalized2DPointToRay(normalizedX: Float, normalizedY: Float): Geometry.Ray {
        val nearPointNdc = floatArrayOf(normalizedX, normalizedY, -1f, 1f)
        val farPointNdc = floatArrayOf(normalizedX, normalizedY, 1f, 1f)

        val invertedMatrix = FloatArray(16)
        Matrix.invertM(invertedMatrix, 0, viewProjectionMatrix, 0)

        val nearPointWorld = FloatArray(4)
        val farPointWorld = FloatArray(4)
        Matrix.multiplyMV(nearPointWorld, 0, invertedMatrix, 0, nearPointNdc, 0)
        Matrix.multiplyMV(farPointWorld, 0, invertedMatrix, 0, farPointNdc, 0)

        divideByW(nearPointWorld)
        divideByW(farPointWorld)

        val nearPoint = Geometry.Point(nearPointWorld[0], nearPointWorld[1], nearPointWorld[2])
        val farPoint = Geometry.Point(farPointWorld[0], farPointWorld[1], farPointWorld[2])
        val direction = vectorBetween(nearPoint, farPoint).normalize()

        return Geometry.Ray(nearPoint, direction)
    }

    private fun divideByW(vector: FloatArray) {
        vector[0] /= vector[3]
        vector[1] /= vector[3]
        vector[2] /= vector[3]
    }

    private fun clamp(value: Float, min: Float, max: Float): Float {
        return kotlin.math.max(min, kotlin.math.min(value, max))
    }

    private fun reflectVector(velocity: Geometry.Vector, normal: Geometry.Vector): Geometry.Vector {
        val dot = velocity.dotProduct(normal)
        return minus(velocity,normal.scale(2f * dot))
    }
}


