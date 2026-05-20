package com.nook.app

import android.content.Intent
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.Surface
import android.view.TextureView
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class SplashActivity : ComponentActivity(), TextureView.SurfaceTextureListener {

    private var navigated = false
    private var mediaPlayer: MediaPlayer? = null
    private lateinit var textureView: TextureView
    private var videoWidth = 0
    private var videoHeight = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupFullscreenWindow()
        setContentView(R.layout.activity_splash)

        textureView = findViewById(R.id.splashVideo)
        textureView.surfaceTextureListener = this
        textureView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            applyCenterCrop()
        }
        textureView.setOnClickListener { navigateToMain() }

        onBackPressedDispatcher.addCallback(this) { navigateToMain() }
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        startVideo(surface)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        applyCenterCrop()
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        releasePlayer()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    private fun startVideo(surfaceTexture: SurfaceTexture) {
        releasePlayer()
        val uri = Uri.parse("android.resource://$packageName/${R.raw.nook_splash}")
        mediaPlayer = MediaPlayer().apply {
            setDataSource(this@SplashActivity, uri)
            setSurface(Surface(surfaceTexture))
            isLooping = false
            setOnVideoSizeChangedListener { _, width, height ->
                this@SplashActivity.videoWidth = width
                this@SplashActivity.videoHeight = height
                applyCenterCrop()
            }
            setOnCompletionListener { navigateToMain() }
            setOnErrorListener { _, _, _ ->
                navigateToMain()
                true
            }
            setOnPreparedListener {
                it.start()
                this@SplashActivity.videoWidth = it.videoWidth
                this@SplashActivity.videoHeight = it.videoHeight
                applyCenterCrop()
            }
            prepareAsync()
        }
    }

    /**
     * Scale video to cover the full screen (center crop), avoiding VideoView letterboxing.
     */
    private fun applyCenterCrop() {
        if (videoWidth == 0 || videoHeight == 0) return
        val viewWidth = textureView.width.toFloat()
        val viewHeight = textureView.height.toFloat()
        if (viewWidth == 0f || viewHeight == 0f) return

        val videoRatio = videoWidth.toFloat() / videoHeight
        val viewRatio = viewWidth / viewHeight

        val scaleX: Float
        val scaleY: Float
        if (videoRatio > viewRatio) {
            scaleX = videoRatio / viewRatio
            scaleY = 1f
        } else {
            scaleX = 1f
            scaleY = viewRatio / videoRatio
        }

        val matrix = Matrix()
        matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
        textureView.setTransform(matrix)
    }

    private fun setupFullscreenWindow() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun navigateToMain() {
        if (navigated || isFinishing) return
        navigated = true
        releasePlayer()
        startActivity(Intent(this, MainActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun releasePlayer() {
        mediaPlayer?.run {
            try {
                if (isPlaying) stop()
            } catch (_: IllegalStateException) {
            }
            release()
        }
        mediaPlayer = null
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }
}
