package wathe_blood;

import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;

public class DeathBloods {
    public record deathBlood(Identifier deathType, double strength, double directiveness, int minBlood, int maxBlood,
                             Vec3d area) {
    }

    private static final Set<deathBlood> deathBloods = new HashSet<>();
    private static final Set<Identifier> deathTypes = new HashSet<>();

    public static Set<deathBlood> getBloods() {
        return deathBloods;
    }

    public static Set<Identifier> getDeathTypes() {
        return deathTypes;
    }

    public static void addDeathBlood(Identifier deathType, double strength, double directiveness, int minBlood, int maxBlood, Vec3d area) {
        deathBloods.add(new deathBlood(deathType, strength, directiveness, minBlood, maxBlood, area));
        deathTypes.add(deathType);
    }
}