package com.example.arplacementapp.rendering

import com.google.ar.core.Plane

class PlaneRenderer {
    companion object {
        fun calculateDistanceToPlane(
            pose: com.google.ar.core.Pose,
            centerPose: com.google.ar.core.Pose
        ): Float = 0f // Placeholder
    }

    fun createOnGlThread(context: android.content.Context?, gridTextureName: String?) {}
    fun drawPlanes(
        allPlanes: Collection<Plane>?,
        cameraPose: com.google.ar.core.Pose?,
        cameraProjection: FloatArray?
    ) {
    }
}