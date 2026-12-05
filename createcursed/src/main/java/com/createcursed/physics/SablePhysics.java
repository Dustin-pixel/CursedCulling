package com.createcursed.physics;

import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.physics.mass.MassData;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import org.joml.Vector3d;
import org.joml.Vector3dc;

/**
 * Small helpers around Sable's rigid-body API.
 *
 * Frames: a block on a ship lives in the ship's "plot" (its own block grid), so a block
 * entity's position is already in plot space, and plot axes are the body's local axes.
 * Impulses passed to {@link RigidBodyHandle} are local; velocities it returns are global.
 */
public final class SablePhysics {
    private SablePhysics() {}

    /** Sable's default gravity, m/s² (dimension_physics base_gravity). */
    public static final double GRAVITY = 11.0;

    public static Vector3d plotCenter(BlockPos pos) {
        return new Vector3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    /**
     * Applies a local-frame impulse at a plot-space point, including the torque it causes
     * about the ship's centre of mass, so off-centre thrusters turn the ship.
     */
    public static void applyLocalImpulseAtPoint(ServerSubLevel subLevel, RigidBodyHandle handle,
                                                Vector3dc plotPoint, Vector3dc localImpulse) {
        Vector3d torque = new Vector3d();
        MassData mass = subLevel.getMassTracker();
        Vector3dc centerOfMass = mass == null ? null : mass.getCenterOfMass();
        if (centerOfMass != null) {
            new Vector3d(plotPoint).sub(centerOfMass).cross(localImpulse, torque);
        }
        handle.applyLinearAndAngularImpulse(localImpulse, torque);
    }

    /** Converts a world-space vector (e.g. straight up) into the ship's local frame. */
    public static Vector3d worldToLocal(ServerSubLevel subLevel, Vector3d worldVector) {
        return subLevel.logicalPose().transformNormalInverse(worldVector);
    }

    public static double mass(ServerSubLevel subLevel) {
        MassData mass = subLevel.getMassTracker();
        return mass == null ? 0 : mass.getMass();
    }
}
