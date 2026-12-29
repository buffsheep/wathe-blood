package wathe_blood;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class RaycastHelper {

    public static class RaycastResult {
        public final Vec3d hitPosition;
        public final Vec3d normal;
        public final Vec3d surface;

        public RaycastResult(Vec3d hitPosition, Vec3d normal, Vec3d surface) {
            this.hitPosition = hitPosition;
            this.normal = normal;
            this.surface = surface;
        }
    }

    @Nullable
    public static RaycastResult raycastToPlayerBox(PlayerEntity player, Vec3d targetPos) {
        Box targetBox = new Box(
                targetPos.x - 0.3, targetPos.y - 0.9, targetPos.z - 0.3,
                targetPos.x + 0.3, targetPos.y + 0.9, targetPos.z + 0.3
        );

        RaycastResult result;
        if (player != null) {
            Vec3d eyePos = player.getEyePos();
            Vec3d lookVec = player.getRotationVec(1.0f);
            Vec3d endPos = eyePos.add(lookVec.multiply(100));

            result = raycastBox(eyePos, endPos, targetBox);

            if (result == null || Math.abs(result.surface.y) > 0.5) {
                double hitY = Math.max(targetBox.minY + 0.01,
                        Math.min(targetBox.maxY - 0.01, eyePos.y));

                Vec3d horizontalStart = new Vec3d(eyePos.x, hitY, eyePos.z);
                Vec3d boxCenter = new Vec3d(
                        targetBox.getCenter().x, hitY, targetBox.getCenter().z
                );

                result = raycastBox(horizontalStart, boxCenter, targetBox);
            }

            if (result != null) {
                return result;
            }

            result = raycastBox(eyePos, targetBox.getCenter(), targetBox);
        } else {
            Vec3d boxCenter = targetBox.getCenter();
            result = raycastBox(boxCenter, boxCenter, targetBox);
        }
        return result;
    }
    @Nullable
    private static RaycastResult raycastBox(Vec3d start, Vec3d end, Box box) {
        Vec3d hit = box.raycast(start, end).orElse(null);

        if (hit == null) {
            return null;
        }

        Vec3d surfaceNormal = calculateBoxNormal(hit, box);

        Vec3d incomingDir = end.subtract(start).normalize();

        double dotProduct = incomingDir.dotProduct(surfaceNormal);
        Vec3d bounceDir = incomingDir.subtract(surfaceNormal.multiply(2 * dotProduct));

        return new RaycastResult(hit, bounceDir, surfaceNormal);
    }

    private static Vec3d calculateBoxNormal(Vec3d hitPos, Box box) {
        double epsilon = 0.0001;

        if (Math.abs(hitPos.x - box.minX) < epsilon) {
            return new Vec3d(-1, 0, 0);
        }
        if (Math.abs(hitPos.x - box.maxX) < epsilon) {
            return new Vec3d(1, 0, 0);
        }
        if (Math.abs(hitPos.y - box.minY) < epsilon) {
            return new Vec3d(0, -1, 0);
        }
        if (Math.abs(hitPos.y - box.maxY) < epsilon) {
            return new Vec3d(0, 1, 0);
        }
        if (Math.abs(hitPos.z - box.minZ) < epsilon) {
            return new Vec3d(0, 0, -1);
        }
        if (Math.abs(hitPos.z - box.maxZ) < epsilon) {
            return new Vec3d(0, 0, 1);
        }

        return new Vec3d(0, 1, 0);
    }
}