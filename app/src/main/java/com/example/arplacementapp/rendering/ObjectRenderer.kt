package com.example.arplacementapp.rendering

import android.content.Context

class ObjectRenderer {
    fun createOnGlThread(
        context: Context?,
        objAssetName: String?,
        diffuseTextureAssetName: String?
    ) {
    }

    fun setMaterialProperties(
        ambient: Float,
        diffuse: Float,
        specular: Float,
        specularPower: Float
    ) {
    }

    fun updateModelMatrix(modelMatrix: FloatArray?, scaleFactor: Float) {}
    fun draw(
        cameraView: FloatArray?,
        cameraPerspective: FloatArray?,
        lightIntensity: FloatArray?,
        color: Int? = null
    ) {
    } // Add color param if not textured
    // fun createCubeOnGlThread(color: FloatArray) {} // For a simple colored cube
}