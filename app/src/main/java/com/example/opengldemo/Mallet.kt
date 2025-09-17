package com.example.opengldemo


class Mallet(
    val radius: Float,
    val height: Float,
    numPointsAroundMallet: Int
) {
    private val vertexArray: VertexArray
    private val drawList: List<ObjectBuilder.DrawCommand>

    init {
        val generatedData = ObjectBuilder.createMallet(
            Geometry.Point(0f, 0f, 0f),
            radius,
            height,
            numPointsAroundMallet
        )
        vertexArray = VertexArray(generatedData.vertexData)
        drawList = generatedData.drawList
    }

    fun bindData(colorProgram: ColorShaderProgram) {
        vertexArray.setVertexAttribPointer(
            0,
            colorProgram.getPositionAttributeLocation(),
            POSITION_COMPONENT_COUNT,
            0
        )
    }

    fun draw() {
        drawList.forEach { it.draw() }
    }

    companion object {
        private const val POSITION_COMPONENT_COUNT = 3
    }
}
