package com.addonstudio.ai.preview

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.addonstudio.ai.domain.model.BlueprintMob
import com.addonstudio.ai.generator.PixelArtGenerator
import com.addonstudio.ai.generator.PixelArtSpec
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

@Composable
fun VoxelPreviewView(
    mob: BlueprintMob?,
    modifier: Modifier = Modifier
) {
    val previewMob = mob ?: BlueprintMob(
        id = "mymod:preview_golem",
        name = "Preview",
        behavior = "Idle",
        health = 20,
        archetype = "golem",
        primaryColor = "#22C55E",
        secondaryColor = "#192920"
    )
    key(previewMob.id) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                GLSurfaceView(context).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(VoxelRenderer(context, previewMob))
                    renderMode = 1
                }
            }
        )
    }
}

private class VoxelRenderer(
    context: Context,
    private val mob: BlueprintMob
) : GLSurfaceView.Renderer {
    private val cubes = createCubes(mob)
    private val vertices = createVertices(cubes)
    private val bitmap = PixelArtGenerator().generate(
        PixelArtSpec(mob.archetype, mob.primaryColor, mob.secondaryColor, size = 32)
    )
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val temporary = FloatArray(16)
    private val mvp = FloatArray(16)
    private var program = 0
    private var texture = 0
    private var angle = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.055f, 0.09f, 0.07f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        program = createProgram()
        texture = createTexture()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projection, 0, 45f, aspect, 0.1f, 100f)
        Matrix.setLookAtM(view, 0, 0f, 9f, 24f, 0f, 8f, 0f, 0f, 1f, 0f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, 0f, 8f, 0f)
        Matrix.rotateM(model, 0, angle, 0f, 1f, 0f)
        Matrix.translateM(model, 0, 0f, -8f, 0f)
        Matrix.multiplyMM(temporary, 0, projection, 0, view, 0)
        Matrix.multiplyMM(mvp, 0, temporary, 0, model, 0)
        angle = (angle + 0.7f) % 360f

        GLES20.glUseProgram(program)
        val positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        val uvHandle = GLES20.glGetAttribLocation(program, "aTexCoord")
        val matrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvp, 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "uTexture"), 0)
        vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 20, vertexBuffer)
        vertexBuffer.position(3)
        GLES20.glEnableVertexAttribArray(uvHandle)
        GLES20.glVertexAttribPointer(uvHandle, 2, GLES20.GL_FLOAT, false, 20, vertexBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertices.size / 5)
        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(uvHandle)
    }

    private val vertexBuffer: java.nio.FloatBuffer by lazy {
        java.nio.ByteBuffer.allocateDirect(vertices.size * 4)
            .order(java.nio.ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(vertices)
                position(0)
            }
    }

    private fun createTexture(): Int {
        val handle = IntArray(1)
        GLES20.glGenTextures(1, handle, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, handle[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        return handle[0]
    }

    private fun createProgram(): Int {
        val vertex = compileShader(
            GLES20.GL_VERTEX_SHADER,
            """
            attribute vec3 aPosition;
            attribute vec2 aTexCoord;
            uniform mat4 uMVPMatrix;
            varying vec2 vTexCoord;
            void main() {
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
                vTexCoord = aTexCoord;
            }
            """.trimIndent()
        )
        val fragment = compileShader(
            GLES20.GL_FRAGMENT_SHADER,
            """
            precision mediump float;
            varying vec2 vTexCoord;
            uniform sampler2D uTexture;
            void main() {
                gl_FragColor = texture2D(uTexture, vTexCoord);
            }
            """.trimIndent()
        )
        return GLES20.glCreateProgram().also { handle ->
            GLES20.glAttachShader(handle, vertex)
            GLES20.glAttachShader(handle, fragment)
            GLES20.glLinkProgram(handle)
            GLES20.glDeleteShader(vertex)
            GLES20.glDeleteShader(fragment)
        }
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        check(status[0] != 0) { "Shader compilation failed" }
        return shader
    }

    private data class Cube(val origin: FloatArray, val size: FloatArray)

    private fun createCubes(mob: BlueprintMob): List<Cube> {
        val bodyHeight = if (mob.archetype == "dragon") 10f else 8f
        return listOf(
            Cube(floatArrayOf(-4f, 4f, -2f), floatArrayOf(8f, bodyHeight, 4f)),
            Cube(floatArrayOf(-4f, bodyHeight + 4f, -4f), floatArrayOf(8f, 8f, 8f)),
            Cube(floatArrayOf(-4f, 0f, -2f), floatArrayOf(3f, 4f, 4f)),
            Cube(floatArrayOf(1f, 0f, -2f), floatArrayOf(3f, 4f, 4f)),
            Cube(floatArrayOf(-7f, 4f, -2f), floatArrayOf(3f, 8f, 4f)),
            Cube(floatArrayOf(4f, 4f, -2f), floatArrayOf(3f, 8f, 4f))
        )
    }

    private fun createVertices(cubes: List<Cube>): FloatArray {
        val output = mutableListOf<Float>()
        val faces = listOf(
            intArrayOf(0, 1, 2, 0, 2, 3),
            intArrayOf(4, 6, 5, 4, 7, 6),
            intArrayOf(0, 4, 5, 0, 5, 1),
            intArrayOf(2, 3, 7, 2, 7, 6),
            intArrayOf(0, 2, 6, 0, 6, 4),
            intArrayOf(1, 5, 7, 1, 7, 3)
        )
        val uv = arrayOf(0f to 0f, 1f to 0f, 1f to 1f, 0f to 1f)
        cubes.forEach { cube ->
            val x = cube.origin[0]
            val y = cube.origin[1]
            val z = cube.origin[2]
            val w = cube.size[0]
            val h = cube.size[1]
            val d = cube.size[2]
            val corners = arrayOf(
                floatArrayOf(x, y, z), floatArrayOf(x + w, y, z),
                floatArrayOf(x + w, y + h, z), floatArrayOf(x, y + h, z),
                floatArrayOf(x, y, z + d), floatArrayOf(x + w, y, z + d),
                floatArrayOf(x + w, y + h, z + d), floatArrayOf(x, y + h, z + d)
            )
            faces.forEach { face ->
                face.forEach { corner ->
                    val point = corners[corner]
                    output += point[0]
                    output += point[1]
                    output += point[2]
                    output += uv[corner % 4].first
                    output += uv[corner % 4].second
                }
            }
        }
        return output.toFloatArray()
    }
}
