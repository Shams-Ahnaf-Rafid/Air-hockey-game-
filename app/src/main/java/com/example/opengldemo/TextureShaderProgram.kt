package com.example.opengldemo

import android.content.Context
import android.opengl.GLES20.*

class TextureShaderProgram(context: Context) :
    ShaderProgram(context, R.raw.texture_vertex_shader, R.raw.texture_fragment_shader) {

    private val uMatrixLocation: Int = glGetUniformLocation(program, "u_Matrix")
    private val uTextureUnitLocation: Int = glGetUniformLocation(program, "u_TextureUnit")
    private val aPositionLocation: Int = glGetAttribLocation(program, "a_Position")
    private val aTextureCoordinatesLocation: Int = glGetAttribLocation(program, "a_TextureCoordinates")

    fun setUniforms(matrix: FloatArray, textureId: Int) {

        glUniformMatrix4fv(uMatrixLocation, 1, false, matrix, 0)
        glActiveTexture(GL_TEXTURE0)
        glBindTexture(GL_TEXTURE_2D, textureId)
        glUniform1i(uTextureUnitLocation, 0)
    }

    fun getPositionAttributeLocation() = aPositionLocation
    fun getTextureCoordinatesAttributeLocation() = aTextureCoordinatesLocation
}
