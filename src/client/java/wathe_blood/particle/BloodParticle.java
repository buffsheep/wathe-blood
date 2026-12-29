package wathe_blood.particle;

import net.minecraft.client.particle.*;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

public class BloodParticle extends SpriteBillboardParticle {
    private static final float GRAVITY = 0.04f;
    private int state;
    private int wallDirection = 0;
    private float impactScale = 1.5f;

    protected BloodParticle(ClientWorld world, double x, double y, double z,
                            double vx, double vy, double vz, float scale) {
        super(world, x, y, z, vx, vy, vz);

        this.maxAge = (20 * 60 * 20); // 20 minutes

        this.scale = scale;
        this.setVelocity(vx, vy, vz);

        this.red = 0.5f;
        this.green = 0f;
        this.blue = 0f;
        this.alpha = 1;
        this.state = 0;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getBrightness(float tint) {
        return 0xF000F0;
    }

    @Override
    public void buildGeometry(VertexConsumer vertexConsumer, Camera camera, float tickDelta) {
        if (this.state == 0) {
            super.buildGeometry(vertexConsumer, camera, tickDelta);
            return;
        }

        Vec3d cameraPos = camera.getPos();
        float x = (float)(MathHelper.lerp(tickDelta, this.prevPosX, this.x) - cameraPos.getX());
        float y = (float)(MathHelper.lerp(tickDelta, this.prevPosY, this.y) - cameraPos.getY());
        float z = (float)(MathHelper.lerp(tickDelta, this.prevPosZ, this.z) - cameraPos.getZ());

        Quaternionf quaternion = new Quaternionf();

        if (this.state == 1) {
            quaternion.rotationX((float)Math.toRadians(90));
            y += 0.001f;
        } else if (this.state == 2) {
            switch (wallDirection) {
                case 1:
                    quaternion.rotationY((float)Math.toRadians(180));
                    z -= 0.0635f;
                    break;
                case 2:
                    quaternion.rotationY((float)Math.toRadians(0));
                    z += 0.0635f;
                    break;
                case 3:
                    quaternion.rotationY((float)Math.toRadians(-90));
                    x -= 0.0635f;
                    break;
                case 4:
                    quaternion.rotationY((float)Math.toRadians(90));
                    x += 0.0635f;
                    break;
            }
        }

        Vector3f[] vertices = new Vector3f[]{
                new Vector3f(-1.0F, -1.0F, 0.0F),
                new Vector3f(-1.0F, 1.0F, 0.0F),
                new Vector3f(1.0F, 1.0F, 0.0F),
                new Vector3f(1.0F, -1.0F, 0.0F)
        };

        float scale = this.getSize(tickDelta) * impactScale;

        for (int i = 0; i < 4; ++i) {
            Vector3f vertex = vertices[i];
            vertex.rotate(quaternion);
            vertex.mul(scale);
            vertex.add(x, y, z);
        }

        float minU = this.getMinU();
        float maxU = this.getMaxU();
        float minV = this.getMinV();
        float maxV = this.getMaxV();
        int light = this.getBrightness(tickDelta);

        vertexConsumer.vertex(vertices[0].x(), vertices[0].y(), vertices[0].z())
                .texture(maxU, maxV).color(this.red, this.green, this.blue, this.alpha).light(light);
        vertexConsumer.vertex(vertices[1].x(), vertices[1].y(), vertices[1].z())
                .texture(maxU, minV).color(this.red, this.green, this.blue, this.alpha).light(light);
        vertexConsumer.vertex(vertices[2].x(), vertices[2].y(), vertices[2].z())
                .texture(minU, minV).color(this.red, this.green, this.blue, this.alpha).light(light);
        vertexConsumer.vertex(vertices[3].x(), vertices[3].y(), vertices[3].z())
                .texture(minU, maxV).color(this.red, this.green, this.blue, this.alpha).light(light);
    }

    @Override
    public void tick() {
        /*
        states
        0: in air
        1: on ground
        2: on wall
         */

        double prevVelX = this.velocityX;
        double prevVelY = this.velocityY;
        double prevVelZ = this.velocityZ;

        if (this.state == 0) {
            this.velocityY -= GRAVITY;
        }

        if (this.state == 1) {
            this.velocityX = 0f;
            this.velocityY = 0f;
            this.velocityZ = 0f;
        }

        if (this.state == 2) {
            this.velocityX = 0f;
            this.velocityY = 0f;
            this.velocityZ = 0f;
        }

        super.tick();

        if (this.state == 0) {
            double impactVelocity = Math.sqrt(prevVelX * prevVelX + prevVelY * prevVelY + prevVelZ * prevVelZ);
            if (this.onGround) {
                this.state = 1;
                impactScale = 1.0f + (float)Math.min(impactVelocity * 1.5f, 2f);
                this.world.playSound(this.x, this.y, this.z,
                        SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_WATER,
                        SoundCategory.AMBIENT,
                        (float) impactVelocity * 2,
                        2f,
                        true
                );
            } else if (this.collidesWithWorld) {
                boolean xStopped = Math.abs(prevVelX) > 0.01 && Math.abs(this.velocityX) < 0.001;
                boolean zStopped = Math.abs(prevVelZ) > 0.01 && Math.abs(this.velocityZ) < 0.001;

                if (xStopped || zStopped) {
                    impactScale = 1.0f + (float)Math.min(impactVelocity * 1.5f, 2f);
                    this.state = 2;

                    if (xStopped && !zStopped) {
                        wallDirection = prevVelX > 0 ? 4 : 3;
                    } else if (!xStopped) {
                        wallDirection = prevVelZ > 0 ? 2 : 1;
                    } else {
                        if (Math.abs(prevVelX) > Math.abs(prevVelZ)) {
                            wallDirection = prevVelX > 0 ? 4 : 3;
                        } else {
                            wallDirection = prevVelZ > 0 ? 2 : 1;
                        }
                    }
                }
            }
        }

        this.red = 0.5f - (float) this.age / (this.maxAge * 4);
    }

    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider sprites;

        public Factory(SpriteProvider sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientWorld world,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            BloodParticle particle = new BloodParticle(world, x, y, z, vx, vy, vz, 0.5f);
            particle.setSprite(this.sprites);
            return particle;
        }
    }
}