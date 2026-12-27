package com.breathingroom.app.ui

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3

private const val EMPTY_RADIUS_METERS = 0.07f
private const val FULL_SCALE = 1.7f

/** The floating sphere that grows as you breathe in and shrinks as you breathe out. */
class Orb {
    val entity: Entity =
        ModelEntity(
            MeshResource.createSphere(radius = EMPTY_RADIUS_METERS),
            PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(0.36f, 0.66f, 0.78f, 1f))
                setEmissiveColor(Color4(0.08f, 0.18f, 0.22f, 1f))
                setMetallic(0f)
                setRoughness(0.45f)
            }
        )

    fun setFullness(fullness: Float) {
        val scale = 1f + (FULL_SCALE - 1f) * fullness
        entity.components[TransformComponent::class.java]?.setScaleVector(Vector3(scale))
    }
}
