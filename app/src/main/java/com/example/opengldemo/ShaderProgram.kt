package com.example.opengldemo

import android.content.Context
import android.opengl.GLES20.*


open class ShaderProgram(
    context: Context,
    vertexShaderResourceId: Int,
    fragmentShaderResourceId: Int
) {
    companion object {
        protected const val U_MATRIX = "u_Matrix"
        protected const val U_TEXTURE_UNIT = "u_TextureUnit"
        protected const val A_POSITION = "a_Position"
        protected const val A_COLOR = "a_Color"
        protected const val A_TEXTURE_COORDINATES = "a_TextureCoordinates"
        protected const val U_COLOR = "u_Color"
    }

    protected val program: Int = ShaderHelper.buildProgram(
        TextResourceReader.readTextFileFromRawResource(context, vertexShaderResourceId),
        TextResourceReader.readTextFileFromRawResource(context, fragmentShaderResourceId)
    )

    fun useProgram() {
        glUseProgram(program)
    }
}
