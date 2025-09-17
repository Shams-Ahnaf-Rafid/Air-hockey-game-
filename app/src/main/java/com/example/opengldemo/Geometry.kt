package com.example.opengldemo

import kotlin.math.sqrt

object Geometry {

    data class Point(val x: Float, val y: Float, val z: Float) {
        fun translateY(distance: Float) = copy(y = y + distance)
        fun translate(vector: Vector) = Point(x + vector.x, y + vector.y, z + vector.z)
    }

    data class Vector(val x: Float, val y: Float, val z: Float) {
        fun length(): Float = sqrt(x * x + y * y + z * z)

        fun normalize(): Vector {
            val len = length()
            return if (len != 0f) Vector(x / len, y / len, z / len) else this
        }

        fun scale(factor: Float): Vector = Vector(x * factor, y * factor, z * factor)

        fun dotProduct(other: Vector): Float = x * other.x + y * other.y + z * other.z

        fun cross(other: Vector): Vector = Vector(
            (y * other.z) - (z * other.y),
            (z * other.x) - (x * other.z),
            (x * other.y) - (y * other.x)
        )

    }

    data class Ray(val point: Point, val vector: Vector)

    data class Plane(val point: Point, val normal: Vector) {
        // Returns intersection point of ray with this plane
        fun intersectionPoint(ray: Ray): Point? {
            val rayToPlane = vectorBetween(ray.point, point)
            val denominator = ray.vector.dotProduct(normal)
            if (denominator == 0f) return null // Parallel, no intersection
            val scaleFactor = rayToPlane.dotProduct(normal) / denominator
            return ray.point.translate(ray.vector.scale(scaleFactor))
        }
    }

    data class Sphere(val center: Point, val radius: Float)
    data class Circle(val center: Point, val radius: Float)
    data class Cylinder(val center: Point, val radius: Float, val height: Float)

    fun vectorBetween(from: Point, to: Point): Vector {
        return Vector(to.x - from.x, to.y - from.y, to.z - from.z)
    }

    fun minus(from: Vector, to: Vector): Vector {
        return Vector(to.x - from.x, to.y - from.y, to.z - from.z)
    }

    fun intersects(sphere: Sphere, ray: Ray): Boolean {
        return distanceBetween(sphere.center, ray) < sphere.radius
    }

    fun distanceBetween(point: Point, ray: Ray): Float {
        val p1ToPoint = vectorBetween(ray.point, point)
        val p2ToPoint = vectorBetween(ray.point.translate(ray.vector), point)

        val areaOfTriangleTimesTwo = p1ToPoint.cross(p2ToPoint).length()
        val lengthOfBase = ray.vector.length()
        return areaOfTriangleTimesTwo / lengthOfBase
    }

}
