package com.icecream.diy.scene3d

import android.content.Context
import android.graphics.PixelFormat
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.icecream.diy.scene3d.camera.SceneLighting
import com.icecream.diy.scene3d.procedural.ConeMesh
import com.icecream.diy.scene3d.procedural.CustomerGenerator
import com.icecream.diy.scene3d.procedural.SoftServeGenerator
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

@Composable
fun HomeCustomerSceneView(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val glView = remember { HomeCustomerGLSurfaceView(context) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView.onPause()
        }
    }

    AndroidView(
        factory = { glView },
        modifier = modifier.fillMaxSize()
    )
}

class HomeCustomerGLSurfaceView(context: Context) : GLSurfaceView(context) {
    private val renderer = HomeCustomerRenderer()

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        preserveEGLContextOnPause = true
        holder.setFormat(PixelFormat.TRANSLUCENT)
        setZOrderOnTop(true)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }
}

class HomeCustomerRenderer : GLSurfaceView.Renderer {
    private var programId = 0
    private var uMVPMatrixHandle = 0
    private var uModelMatrixHandle = 0
    private var uColorHandle = 0
    private var uLightDirHandle = 0

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private lateinit var sphereMesh: ConeMesh
    private lateinit var capsuleMesh: ConeMesh
    private lateinit var shadowMesh: ConeMesh

    private var startTime = System.currentTimeMillis()
    private val sunglassesColor = floatArrayOf(0.14f, 0.14f, 0.18f, 1.0f)
    private val cheekBlushColor = floatArrayOf(1.0f, 0.58f, 0.68f, 1.0f)
    private val smileColor = floatArrayOf(0.85f, 0.34f, 0.44f, 1.0f)
    private val collarColor = floatArrayOf(0.98f, 0.98f, 0.98f, 1.0f)
    private val lightDir = floatArrayOf(0.35f, 0.80f, 0.55f)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.0f, 0.0f, 0.0f, 0.0f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthFunc(GLES30.GL_LEQUAL)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        initShader()

        sphereMesh = CustomerGenerator.createEllipsoidMesh(0.5f, 0.5f, 0.5f, stacks = 16, slices = 22)
        capsuleMesh = CustomerGenerator.createCapsuleMesh(radius = 0.5f, cylinderHeight = 1.0f, slices = 20, capRings = 7)
        shadowMesh = SoftServeGenerator.generateShadowPlane(radius = 0.55f, segments = 24)
        startTime = System.currentTimeMillis()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        GLES30.glViewport(0, 0, w, h)
        val aspect = w.toFloat() / h.toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 42.0f, aspect, 0.1f, 50.0f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val elapsed = (System.currentTimeMillis() - startTime) / 1000f
        val waveAngle = sin(elapsed * 4.2f) * 20.0f
        val idleBobY = sin(elapsed * 2.4f) * 0.02f

        Matrix.setLookAtM(
            viewMatrix, 0,
            0.0f, 0.25f, 3.15f,
            0.0f, 0.10f, 0.0f,
            0.0f, 1.0f, 0.0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        // 1. Soft Shadow
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0.0f, -0.65f, 0.0f)
        drawMesh(shadowMesh, SceneLighting.shadowColor, 8)

        // 2. Smooth Rounded Low-Poly Pastel Character (Cool Girl)
        val variant = CustomerGenerator.VARIANTS[0]
        val cx = 0.0f
        val cy = idleBobY
        val cz = 0.0f

        // Rounded Capsule Torso
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy - 0.04f, cz)
        Matrix.scaleM(modelMatrix, 0, 0.56f, 0.38f, 0.34f)
        drawMesh(capsuleMesh, variant.shirtColor, 6)

        // White Collar Rim
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy + 0.26f, cz + 0.01f)
        Matrix.scaleM(modelMatrix, 0, 0.26f, 0.09f, 0.22f)
        drawMesh(sphereMesh, collarColor, 6)

        // Smooth Cylinder/Capsule Neck
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy + 0.35f, cz)
        Matrix.scaleM(modelMatrix, 0, 0.14f, 0.14f, 0.14f)
        drawMesh(capsuleMesh, variant.skinColor, 6)

        // Smooth Rounded Head
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy + 0.59f, cz)
        Matrix.scaleM(modelMatrix, 0, 0.42f, 0.44f, 0.38f)
        drawMesh(sphereMesh, variant.skinColor, 6)

        // Rosy Pastel Cheeks
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx - 0.12f, cy + 0.53f, cz + 0.16f)
        Matrix.scaleM(modelMatrix, 0, 0.08f, 0.05f, 0.03f)
        drawMesh(sphereMesh, cheekBlushColor, 6)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx + 0.12f, cy + 0.53f, cz + 0.16f)
        Matrix.scaleM(modelMatrix, 0, 0.08f, 0.05f, 0.03f)
        drawMesh(sphereMesh, cheekBlushColor, 6)

        // Cute Smile
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy + 0.49f, cz + 0.175f)
        Matrix.scaleM(modelMatrix, 0, 0.09f, 0.035f, 0.03f)
        drawMesh(sphereMesh, smileColor, 6)

        // Smooth Rounded Hair Dome
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy + 0.67f, cz - 0.02f)
        Matrix.scaleM(modelMatrix, 0, 0.45f, 0.36f, 0.41f)
        drawMesh(sphereMesh, variant.hairColor, 6)

        // Cute Side Bangs
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx - 0.10f, cy + 0.72f, cz + 0.12f)
        Matrix.rotateM(modelMatrix, 0, 18f, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, 0.22f, 0.12f, 0.16f)
        drawMesh(sphereMesh, variant.hairColor, 6)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx + 0.10f, cy + 0.72f, cz + 0.12f)
        Matrix.rotateM(modelMatrix, 0, -18f, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, 0.22f, 0.12f, 0.16f)
        drawMesh(sphereMesh, variant.hairColor, 6)

        // Smooth Capsule Side Hair Locks
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx - 0.21f, cy + 0.45f, cz - 0.02f)
        Matrix.rotateM(modelMatrix, 0, 8f, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, 0.11f, 0.24f, 0.14f)
        drawMesh(capsuleMesh, variant.hairColor, 6)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx + 0.21f, cy + 0.45f, cz - 0.02f)
        Matrix.rotateM(modelMatrix, 0, -8f, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, 0.11f, 0.24f, 0.14f)
        drawMesh(capsuleMesh, variant.hairColor, 6)

        // Stylish Rounded Sunglasses (Left + Right lenses + Bridge)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx - 0.085f, cy + 0.60f, cz + 0.175f)
        Matrix.scaleM(modelMatrix, 0, 0.14f, 0.095f, 0.05f)
        drawMesh(sphereMesh, sunglassesColor, 6)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx + 0.085f, cy + 0.60f, cz + 0.175f)
        Matrix.scaleM(modelMatrix, 0, 0.14f, 0.095f, 0.05f)
        drawMesh(sphereMesh, sunglassesColor, 6)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy + 0.61f, cz + 0.18f)
        Matrix.scaleM(modelMatrix, 0, 0.06f, 0.025f, 0.03f)
        drawMesh(capsuleMesh, sunglassesColor, 6)

        // Left Arm (Smooth Capsule + Rounded Hand)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx - 0.34f, cy - 0.06f, cz + 0.04f)
        Matrix.rotateM(modelMatrix, 0, -14f, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, 0.12f, 0.22f, 0.12f)
        drawMesh(capsuleMesh, variant.skinColor, 6)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx - 0.38f, cy - 0.24f, cz + 0.05f)
        Matrix.scaleM(modelMatrix, 0, 0.12f, 0.12f, 0.12f)
        drawMesh(sphereMesh, variant.skinColor, 6)

        // Right Arm (WAVING Smooth Capsule + Rounded Hand)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx + 0.34f, cy + 0.14f, cz + 0.06f)
        Matrix.rotateM(modelMatrix, 0, 62f + waveAngle, 0f, 0f, 1f)
        Matrix.rotateM(modelMatrix, 0, 18f, 1f, 0f, 0f)
        Matrix.scaleM(modelMatrix, 0, 0.12f, 0.22f, 0.12f)
        drawMesh(capsuleMesh, variant.skinColor, 6)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx + 0.34f, cy + 0.14f, cz + 0.06f)
        Matrix.rotateM(modelMatrix, 0, 62f + waveAngle, 0f, 0f, 1f)
        Matrix.rotateM(modelMatrix, 0, 18f, 1f, 0f, 0f)
        Matrix.translateM(modelMatrix, 0, 0f, -0.20f, 0f)
        Matrix.scaleM(modelMatrix, 0, 0.13f, 0.13f, 0.13f)
        drawMesh(sphereMesh, variant.skinColor, 6)
    }

    private fun drawMesh(mesh: ConeMesh, color: FloatArray, strideFloats: Int) {
        GLES30.glUseProgram(programId)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES30.glUniformMatrix4fv(uMVPMatrixHandle, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix4fv(uModelMatrixHandle, 1, false, modelMatrix, 0)
        GLES30.glUniform4fv(uColorHandle, 1, color, 0)
        GLES30.glUniform3fv(uLightDirHandle, 1, lightDir, 0)

        mesh.vertexBuffer.position(0)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, strideFloats * 4, mesh.vertexBuffer)

        mesh.vertexBuffer.position(3)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, strideFloats * 4, mesh.vertexBuffer)

        mesh.indexBuffer.position(0)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, mesh.indexCount, GLES30.GL_UNSIGNED_SHORT, mesh.indexBuffer)

        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
    }

    private fun initShader() {
        val vShaderCode = """#version 300 es
            layout(location = 0) in vec4 aPosition;
            layout(location = 1) in vec3 aNormal;
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            out vec3 vNormal;
            void main() {
                gl_Position = uMVPMatrix * aPosition;
                vNormal = mat3(uModelMatrix) * aNormal;
            }
        """.trimIndent()

        val fShaderCode = """#version 300 es
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            in vec3 vNormal;
            out vec4 fragColor;
            void main() {
                vec3 norm = normalize(vNormal);
                vec3 lDir = normalize(uLightDir);
                float halfLambert = dot(norm, lDir) * 0.5 + 0.5;
                float diffuse = 0.56 + 0.44 * halfLambert;
                vec3 viewDir = vec3(0.0, 0.15, 1.0);
                vec3 halfVec = normalize(lDir + normalize(viewDir));
                float spec = pow(max(dot(norm, halfVec), 0.0), 28.0) * 0.18;
                float rim = pow(1.0 - max(dot(norm, normalize(viewDir)), 0.0), 3.0) * 0.16;
                vec3 finalRgb = uColor.rgb * diffuse + vec3(1.0, 0.96, 0.98) * (spec + rim);
                fragColor = vec4(clamp(finalRgb, 0.0, 1.0), uColor.a);
            }
        """.trimIndent()

        val vShader = GLES30.glCreateShader(GLES30.GL_VERTEX_SHADER).apply {
            GLES30.glShaderSource(this, vShaderCode)
            GLES30.glCompileShader(this)
        }
        val fShader = GLES30.glCreateShader(GLES30.GL_FRAGMENT_SHADER).apply {
            GLES30.glShaderSource(this, fShaderCode)
            GLES30.glCompileShader(this)
        }

        programId = GLES30.glCreateProgram().apply {
            GLES30.glAttachShader(this, vShader)
            GLES30.glAttachShader(this, fShader)
            GLES30.glLinkProgram(this)
        }

        uMVPMatrixHandle = GLES30.glGetUniformLocation(programId, "uMVPMatrix")
        uModelMatrixHandle = GLES30.glGetUniformLocation(programId, "uModelMatrix")
        uColorHandle = GLES30.glGetUniformLocation(programId, "uColor")
        uLightDirHandle = GLES30.glGetUniformLocation(programId, "uLightDir")
    }
}
