package com.example.opengldemo

import android.opengl.GLES20.*
import kotlin.math.cos
import kotlin.math.sin

class ObjectBuilder private constructor(sizeInVertices: Int) {

    private val vertexData = FloatArray(sizeInVertices * FLOATS_PER_VERTEX)
    private var offset = 0
    private val drawList = mutableListOf<DrawCommand>()

    fun appendCircle(circle: Geometry.Circle, numPoints: Int) {
        val startVertex = offset / FLOATS_PER_VERTEX
        val numVertices = sizeOfCircleInVertices(numPoints)

        vertexData[offset++] = circle.center.x
        vertexData[offset++] = circle.center.y
        vertexData[offset++] = circle.center.z

        for (i in 0..numPoints) {
            val angle = (i.toFloat() / numPoints.toFloat()) * (Math.PI * 2f).toFloat()
            vertexData[offset++] = circle.center.x + circle.radius * cos(angle)
            vertexData[offset++] = circle.center.y
            vertexData[offset++] = circle.center.z + circle.radius * sin(angle)
        }

        drawList.add {
            glDrawArrays(GL_TRIANGLE_FAN, startVertex, numVertices)
        }
    }

    fun appendOpenCylinder(cylinder: Geometry.Cylinder, numPoints: Int) {
        val startVertex = offset / FLOATS_PER_VERTEX
        val numVertices = sizeOfOpenCylinderInVertices(numPoints)

        val yStart = cylinder.center.y - cylinder.height / 2f
        val yEnd = cylinder.center.y + cylinder.height / 2f

        for (i in 0..numPoints) {
            val angle = (i.toFloat() / numPoints.toFloat()) * (Math.PI * 2f).toFloat()
            val x = cylinder.center.x + cylinder.radius * cos(angle)
            val z = cylinder.center.z + cylinder.radius * sin(angle)

            vertexData[offset++] = x
            vertexData[offset++] = yStart
            vertexData[offset++] = z

            vertexData[offset++] = x
            vertexData[offset++] = yEnd
            vertexData[offset++] = z
        }

        drawList.add {
            glDrawArrays(GL_TRIANGLE_STRIP, startVertex, numVertices)
        }
    }

    fun build(): GeneratedData {
        return GeneratedData(vertexData, drawList)
    }

    data class GeneratedData(val vertexData: FloatArray, val drawList: List<DrawCommand>)

    fun interface DrawCommand {
        fun draw()
    }

    companion object {
        private const val FLOATS_PER_VERTEX = 3

        private fun sizeOfCircleInVertices(numPoints: Int) = 1 + (numPoints + 1)
        private fun sizeOfOpenCylinderInVertices(numPoints: Int) = (numPoints + 1) * 2

        fun createPuck(puck: Geometry.Cylinder, numPoints: Int): GeneratedData {
            val size = sizeOfCircleInVertices(numPoints) + sizeOfOpenCylinderInVertices(numPoints)
            val builder = ObjectBuilder(size)

            builder.appendCircle(
                Geometry.Circle(
                    puck.center.translateY(puck.height / 2f),
                    puck.radius
                ), numPoints)
            builder.appendOpenCylinder(puck, numPoints)

            return builder.build()
        }

        fun createMallet(center: Geometry.Point, radius: Float, height: Float, numPoints: Int): GeneratedData {
            val size = sizeOfCircleInVertices(numPoints) * 2 + sizeOfOpenCylinderInVertices(numPoints) * 2
            val builder = ObjectBuilder(size)

            val baseHeight = height * 0.25f
            val baseCircle = Geometry.Circle(center.translateY(-baseHeight), radius)
            val baseCylinder = Geometry.Cylinder(
                baseCircle.center.translateY(-baseHeight / 2f),
                radius,
                baseHeight
            )

            builder.appendCircle(baseCircle, numPoints)
            builder.appendOpenCylinder(baseCylinder, numPoints)

            val handleHeight = height * 0.75f
            val handleRadius = radius / 3f
            val handleCircle = Geometry.Circle(center.translateY(height * 0.5f), handleRadius)
            val handleCylinder = Geometry.Cylinder(
                handleCircle.center.translateY(-handleHeight / 2f),
                handleRadius,
                handleHeight
            )

            builder.appendCircle(handleCircle, numPoints)
            builder.appendOpenCylinder(handleCylinder, numPoints)

            return builder.build()
        }
    }
}
