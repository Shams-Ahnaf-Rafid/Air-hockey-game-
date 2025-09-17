package com.example.opengldemo

import android.content.Context
import android.opengl.GLES20.glGetAttribLocation
import android.opengl.GLES20.glGetUniformLocation
import android.opengl.GLES20.glUniform4f
import android.opengl.GLES20.glUniformMatrix4fv

class ColorShaderProgram(context: Context) :
    ShaderProgram(context, R.raw.simple_vertex_shader, R.raw.simple_fragment_shader) {


    private val uMatrixLocation: Int = glGetUniformLocation(program, "u_Matrix")
    private val uColorLocation: Int = glGetUniformLocation(program, "u_Color")

    val aPositionLocation: Int = glGetAttribLocation(program, "a_Position")

    fun setUniforms(matrix: FloatArray, r: Float, g: Float, b: Float) {
        glUniformMatrix4fv(uMatrixLocation, 1, false, matrix, 0)
        glUniform4f(uColorLocation, r, g, b, 1f)
    }
    fun getPositionAttributeLocation() = aPositionLocation
}
