package wathe_blood;

import dev.doctor4t.wathe.api.event.AllowPlayerDeath;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import dev.doctor4t.wathe.game.GameConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.block.AbstractBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import net.minecraft.util.math.random.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import wathe_blood.particle.BloodParticle;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class WatheBloodClient implements ClientModInitializer {
    public static final String MOD_ID = "wathe_blood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final SimpleParticleType BLOOD_PARTICLE = FabricParticleTypes.simple();

    @Override
    public void onInitializeClient() {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(MOD_ID, "blood_particle"), BLOOD_PARTICLE);
        ParticleFactoryRegistry.getInstance().register(WatheBloodClient.BLOOD_PARTICLE, BloodParticle.Factory::new);

        DeathBloods.addDeathBlood(GameConstants.DeathReasons.GUN, 2.5, 0.9, 18, 23,  new Vec3d(0.5, 0.5, 0.5));
        DeathBloods.addDeathBlood(GameConstants.DeathReasons.BAT, 0.5, 0.7, 5, 7,     new Vec3d(0.2, 0.2, 0.2));
        DeathBloods.addDeathBlood(GameConstants.DeathReasons.KNIFE, 1, 0.3, 10, 13,   new Vec3d(0.3, 0.3, 0.3));

        AllowPlayerDeath.EVENT.register((victim, killer, deathReason) -> {
            howDoISpawnBlood(clientWorld, victim, killer, deathReason);

            return true;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            clientWorld = client.world;
        });
    }

    private ClientWorld clientWorld;

    private void howDoISpawnBlood(ClientWorld world, PlayerEntity victim, PlayerEntity killer, Identifier deathReason) {
        Vec3d pos = victim.getPos();

        Vec3d pos2 = pos.add(0, 0.9f, 0);

        RaycastHelper.RaycastResult raycast = RaycastHelper.raycastToPlayerBox(killer, pos2);

        if (raycast != null) {
            pos2 = raycast.hitPosition;
            Vec3d rot2 = raycast.normal;

            float strengthDistance = (float) Math.max(1 / victim.distanceTo(killer), 0.5);

            DeathBloods.deathBlood blood = null;

            for (DeathBloods.deathBlood blood1 : DeathBloods.getBloods()) {
                if (blood1.deathType() == deathReason) {
                    blood = blood1;
                }
            }
            if (deathReason.equals(GameConstants.DeathReasons.GRENADE)) {
                spawnRandomBlood(world, pos2, 5, 25, 50, new Vec3d(0.8, 2, 0.8));
            } else if (DeathBloods.getDeathTypes().contains(deathReason) && blood != null) {
                spawnDirectionalBlood(world, pos2, rot2, blood.strength() * strengthDistance, blood.directiveness(), blood.minBlood(), blood.maxBlood(), blood.area());
                spawnBloodCloud(world, pos2, blood.minBlood(), blood.maxBlood(), blood.area());
                spawnRandomBlood(world, pos2, blood.strength() * strengthDistance, Math.round( 2 * strengthDistance ), Math.round( 5 * strengthDistance ), blood.area());
            }
        }
    }

    public void spawnBloodCloud(ClientWorld world, Vec3d pos, int minBlood, int maxBlood, Vec3d area) {
        maxBlood = maxBlood / 2;
        minBlood = minBlood / 2;
        Random rand = Random.create();
        int bloodAmount = rand.nextInt((maxBlood + 1) - minBlood) + minBlood;

        for (int i = 1; i <= bloodAmount; i++) {
            double posX = pos.x + (area.x * rand.nextFloat() - (area.x / 2));
            double posY = pos.y + (area.y * rand.nextFloat() - (area.y / 2));
            double posZ = pos.z + (area.z * rand.nextFloat() - (area.z / 2));

            world.addParticle(BLOOD_PARTICLE, true, posX, posY, posZ, 0, 0, 0);
        }
    }

    public void spawnDirectionalBlood(ClientWorld world, Vec3d pos, Vec3d rot, double strength, double directiveness, int minBlood, int maxBlood, Vec3d area) {
        Random rand = Random.create();
        int bloodAmount = rand.nextInt((maxBlood + 1) - minBlood) + minBlood;

        for (int i = 1; i <= bloodAmount; i++) {
            double posX = pos.x + (area.x * rand.nextFloat() - (area.x / 2));
            double posY = pos.y + (area.y * rand.nextFloat() - (area.y / 2));
            double posZ = pos.z + (area.z * rand.nextFloat() - (area.z / 2));

            double velX = (rot.x + (directiveness * rand.nextFloat() - (directiveness / 2))) * (strength / 10);
            double velY = (rot.y + (directiveness * rand.nextFloat() - (directiveness / 2))) * (strength / 10);
            double velZ = (rot.z + (directiveness * rand.nextFloat() - (directiveness / 2))) * (strength / 10);

            world.addParticle(BLOOD_PARTICLE, true, posX, posY, posZ, velX, velY, velZ);
        }
    }

    public void spawnRandomBlood(ClientWorld world, Vec3d pos, double strength, int minBlood, int maxBlood, Vec3d area) {
        Random rand = Random.create();
        int bloodAmount = rand.nextInt(((maxBlood) + 1) - (minBlood)) + minBlood;

        for (int i = 1; i <= bloodAmount; i++) {
            double posX = pos.x + (area.x * rand.nextFloat() - (area.x / 2));
            double posY = pos.y + (area.y * rand.nextFloat() - (area.y / 2));
            double posZ = pos.z + (area.z * rand.nextFloat() - (area.z / 2));

            double velX = (((rand.nextFloat() * 2) - 1) / 10) * strength;
            double velY = (((rand.nextFloat() * 2) - 1) / 10) * strength;
            double velZ = (((rand.nextFloat() * 2) - 1) / 10) * strength;

            world.addParticle(BLOOD_PARTICLE, true, posX, posY, posZ, velX, velY, velZ);
        }
    }
}