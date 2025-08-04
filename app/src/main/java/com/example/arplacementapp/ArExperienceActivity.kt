package com.example.arplacementapp // Your package name

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.arplacementapp.rendering.BackgroundRenderer
import com.example.arplacementapp.rendering.ObjectRenderer
import com.example.arplacementapp.rendering.PlaneRenderer
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.ar.core.Anchor
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.UnavailableApkTooOldException
import com.google.ar.core.exceptions.UnavailableArcoreNotInstalledException
import com.google.ar.core.exceptions.UnavailableSdkTooOldException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import java.io.IOException
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10


class ArExperienceActivity : AppCompatActivity(), GLSurfaceView.Renderer, View.OnTouchListener {

    private val TAG = ArExperienceActivity::class.java.simpleName

    private lateinit var surfaceView: GLSurfaceView
    private lateinit var tvInstructions: TextView
    private lateinit var fabClearObject: FloatingActionButton


    private var installRequested = false
    private var session: Session? = null

    // Input handling
    private lateinit var gestureDetector: GestureDetector

    // Renderers (You need to implement these based on ARCore samples or custom)
    // These are just stubs for now.
    private val backgroundRenderer = BackgroundRenderer() // Placeholder
    private val planeRenderer = PlaneRenderer()           // Placeholder
    private val virtualObject = ObjectRenderer()          // Placeholder for your cube/cone

    // Anchors for placed objects
    private val anchors = ArrayList<Anchor>() // To store placed object's anchor
    private var drillId: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ar_experience) // Your XML layout

        surfaceView = findViewById(R.id.surfaceView)
        tvInstructions = findViewById(R.id.tvInstructions)
        fabClearObject = findViewById(R.id.fabClearObject)


        drillId = intent.getStringExtra("DRILL_ID_EXTRA")
        Log.d(TAG, "AR View started for Drill ID: $drillId")

        // Set up tap listener
        gestureDetector = GestureDetector(
            this,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    onSurfaceTap(e)
                    return true
                }

                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }
            }
        )
        surfaceView.setOnTouchListener(this)



        surfaceView.preserveEGLContextOnPause = true
        surfaceView.setEGLContextClientVersion(3) // Use OpenGL ES 3.0
        surfaceView.setEGLConfigChooser(8, 8, 8, 8, 16, 0) // Alpha used for plane blending.
        surfaceView.setRenderer(this)
        surfaceView.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        surfaceView.setWillNotDraw(false)

        installRequested = false

        fabClearObject.setOnClickListener {
            clearLastPlacedObject()
        }
    }

    override fun onResume() {
        super.onResume()
        if (session == null) {
            var exception: Exception? = null
            var message: String? = null
            try {
                when (ArCoreApk.getInstance().requestInstall(this, !installRequested)) {
                    ArCoreApk.InstallStatus.INSTALL_REQUESTED -> {
                        installRequested = true
                        return
                    }

                    ArCoreApk.InstallStatus.INSTALLED -> {}
                }

                // ARCore requires camera permission to operate.
                if (!CameraPermissionHelper.hasCameraPermission(this)) {
                    CameraPermissionHelper.requestCameraPermission(this)
                    return
                }

                // Create the ARCore session.
                session = Session(this)
            } catch (e: UnavailableArcoreNotInstalledException) {
                message = "Please install ARCore"
                exception = e
            } catch (e: UnavailableUserDeclinedInstallationException) {
                message = "Please install ARCore"
                exception = e
            } catch (e: UnavailableApkTooOldException) {
                message = "Please update ARCore"
                exception = e
            } catch (e: UnavailableSdkTooOldException) {
                message = "Please update this app"
                exception = e
            } catch (e: Exception) {
                message = "This device does not support AR"
                exception = e
            }

            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                Log.e(TAG, "Exception creating session", exception)
                finish() // Close AR activity if session creation fails
                return
            }
        }

        // Configure session
        try {
            val config = Config(session)
            config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL // Detect horizontal planes
            session!!.configure(config)
            session!!.resume()
        } catch (e: CameraNotAvailableException) {
            Log.e(TAG, "Camera not available during onResume", e)
            Toast.makeText(this, "Camera not available. Try restarting the app.", Toast.LENGTH_LONG)
                .show()
            session = null
            finish()
            return
        }
        surfaceView.onResume()
    }

    override fun onPause() {
        super.onPause()
        if (session != null) {
            surfaceView.onPause()
            session!!.pause()
        }
    }

    override fun onDestroy() {
        if (session != null) {
            session!!.close()
            session = null
        }
        super.onDestroy()
    }



    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.1f, 0.1f, 0.1f, 1.0f)
        try {
            backgroundRenderer.createOnGlThread(this) // Uses shaders like "shaders/screenquad.vert"
            planeRenderer.createOnGlThread(this, "models/trigrid.png")
            virtualObject.createOnGlThread(
                this,
                "models/your_object.obj", // Replace with your actual OBJ file name
                "models/your_object_texture.png" // Replace with your actual texture file name
            )
            virtualObject.setMaterialProperties(0.0f, 2.0f, 0.5f, 6.0f)

        } catch (e: IOException) {
            Log.e(TAG, "Failed to read asset file. Check paths in onSurfaceCreated!", e)
            Toast.makeText(this, "Failed to load rendering assets", Toast.LENGTH_LONG).show()
            // You might want to finish the activity if assets can't load
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        // Notify ARCore session that the display geometry changed.
        session?.setDisplayGeometry(resources.configuration.orientation, width, height)
    }


    override fun onDrawFrame(gl: GL10?) {
        // Clear screen to notify driver it should not load any pixels from previous frame.
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        session ?: return

        try {
            session!!.setCameraTextureName(backgroundRenderer.textureId)

            // Obtain the current frame from ARSession. When the configuration is set to
            // UpdateMode.BLOCKING (it is by default), this will throttle the rendering to the
            // camera framerate.
            val frame = session!!.update()
            val camera = frame.camera

            // Handle camera AR tracking state
            if (camera.trackingState == TrackingState.PAUSED) {
                // Handle paused state, e.g., show a message
                return
            }

            // Draw background.
            backgroundRenderer.draw(frame)

            // Get projection matrix.
            val projmtx = FloatArray(16)
            camera.getProjectionMatrix(projmtx, 0, 0.1f, 100.0f)

            // Get camera matrix and draw.
            val viewmtx = FloatArray(16)
            camera.getViewMatrix(viewmtx, 0)

            // Compute lighting from average intensity of the image.
            val colorCorrectionRgba = FloatArray(4)
            frame.lightEstimate.getColorCorrection(colorCorrectionRgba, 0)


            // Visualize detected planes.
            var hasDetectedPlanes = false
            val allPlanes = session!!.getAllTrackables(Plane::class.java)
            for (plane in allPlanes) {
                if (plane.trackingState == TrackingState.TRACKING && plane.subsumedBy == null) {
                    hasDetectedPlanes = true
                    break // Found at least one trackable plane
                }
            }

            runOnUiThread {
                if (hasDetectedPlanes) {
                    if (anchors.isEmpty()) {
                        tvInstructions.text = "Tap on a detected plane to place the drill."
                    } else {
                        tvInstructions.text = "Drill placed. Tap clear button to remove."
                    }
                } else {
                    tvInstructions.text = "Detecting planes... Move phone slowly."
                }
            }
            // Visualize planes if needed (often disabled after object placement)
            // planeRenderer.drawPlanes(allPlanes, camera.displayOrientedPose, projmtx)


            // Visualize anchors created by touch.
            val scaleFactor = 0.15f // Adjust as needed for your object's size
            for (anchor in anchors) {
                if (anchor.trackingState != TrackingState.TRACKING) {
                    continue
                }
                // Get the current pose of an Anchor in world space. The Anchor pose is updated
                // during calls to session.update() as ARCore refines its estimate of the world.
                val anchorMatrix = FloatArray(16)
                anchor.pose.toMatrix(anchorMatrix, 0)

                // Update and draw the model and its shadow.
                virtualObject.updateModelMatrix(anchorMatrix, scaleFactor)
                virtualObject.draw(
                    viewmtx,
                    projmtx,
                    colorCorrectionRgba, /*_Color(this, R.color.your_object_color)*/
                ) // Pass color if not textured
            }


        } catch (t: Throwable) {
            // Avoid crashing the application due to unhandled exceptions.
            Log.e(TAG, "Exception on ЕGL thread", t)
        }
    }

    // --- Touch Listener and Placement Logic ---
    override fun onTouch(view: View, event: MotionEvent): Boolean {
        return gestureDetector.onTouchEvent(event)
    }

    private fun onSurfaceTap(motionEvent: MotionEvent) {
        val frame = session?.update() ?: return // Get the latest frame

        // Perform hit test only if no object is placed yet (or if you want to allow multiple)
        if (anchors.isEmpty() && frame.camera.trackingState == TrackingState.TRACKING) {
            val hitTestResults = frame.hitTest(motionEvent)
            handleHitTestResults(hitTestResults)
        }
    }

    private fun handleHitTestResults(hitTestResults: List<HitResult>) {
        for (hit in hitTestResults) {
            val trackable = hit.trackable
            // Check if the hit was within the bounds of a detected horizontal plane
            // and if it was flat面向 up.
            if (trackable is Plane &&
                trackable.isPoseInPolygon(hit.hitPose) &&
                PlaneRenderer.calculateDistanceToPlane(
                    hit.hitPose,
                    trackable.centerPose
                ) == 0f /* on plane */ &&
                trackable.type == Plane.Type.HORIZONTAL_UPWARD_FACING
            ) {

                // If we've hit a plane, create an anchor
                if (anchors.size < 1) { // Only allow one object
                    // Create an anchor at the hit pose.
                    val newAnchor = trackable.createAnchor(hit.hitPose)
                    anchors.add(newAnchor)

                    runOnUiThread {
                        fabClearObject.visibility = View.VISIBLE
                        Toast.makeText(this, "Drill marker placed!", Toast.LENGTH_SHORT).show()
                    }
                    // Stop searching for other planes after placing the object.
                    break
                }
            }
        }
    }

    private fun clearLastPlacedObject() {
        if (anchors.isNotEmpty()) {
            val lastAnchor = anchors.removeAt(anchors.size - 1)
            lastAnchor.detach() // Detach the anchor from ARCore's tracking
            runOnUiThread {
                fabClearObject.visibility = View.GONE
                tvInstructions.text = "Tap on a detected plane to place the drill."
                Toast.makeText(this, "Drill marker removed.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- Helper for Camera Permission ---
    object CameraPermissionHelper {
        private const val CAMERA_PERMISSION_CODE = 0
        private const val CAMERA_PERMISSION = android.Manifest.permission.CAMERA

        fun hasCameraPermission(activity: AppCompatActivity): Boolean {
            return activity.checkSelfPermission(CAMERA_PERMISSION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }

        fun requestCameraPermission(activity: AppCompatActivity) {
            activity.requestPermissions(arrayOf(CAMERA_PERMISSION), CAMERA_PERMISSION_CODE)
        }

        fun shouldShowRequestPermissionRationale(activity: AppCompatActivity): Boolean {
            return activity.shouldShowRequestPermissionRationale(CAMERA_PERMISSION)
        }

        fun launchPermissionSettings(activity: AppCompatActivity) {
            val intent = android.content.Intent()
            intent.action = android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            intent.data = android.net.Uri.fromParts("package", activity.packageName, null)
            activity.startActivity(intent)
        }
    }




    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (!CameraPermissionHelper.hasCameraPermission(this)) {
            Toast.makeText(
                this,
                "Camera permission is needed to run this application",
                Toast.LENGTH_LONG
            ).show()
            if (!CameraPermissionHelper.shouldShowRequestPermissionRationale(this)) {
                // Permission denied with "Don't ask again".
                CameraPermissionHelper.launchPermissionSettings(this)
            }
            finish()
        }
    }
}
    