package xyz.iwolfking.woldsvaults.util;

import com.mojang.logging.LogUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * the_vault multiplies every player hit on a mob by the player's Might after all hurt handlers. Damage added here as a
 * share of the target's health must not be multiplied, so it is handed in divided by that Might.
 * <p>
 * Looked up by reflection: the_vault jar this addon compiles against predates Might. With an older the_vault the
 * share is returned unchanged.
 */
public final class VaultMightCompat {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final MethodType PART_TYPE = MethodType.methodType(float.class, DamageSource.class, LivingEntity.class, float.class);
    @Nullable
    private static final MethodHandle WITHOUT_MIGHT = findHook("withoutMight", "reaving and execution damage are added as they are");
    @Nullable
    private static final MethodHandle AS_MAGIC_PART = findHook("asMagicPart", "Ability Power parts of melee hits keep Might");

    private VaultMightCompat() {
    }

    public static float withoutMight(DamageSource source, LivingEntity victim, float shareOfHealthDamage) {
        if (WITHOUT_MIGHT == null) return shareOfHealthDamage;
        try {
            return (float) WITHOUT_MIGHT.invokeExact(source, victim, shareOfHealthDamage);
        } catch (Throwable failure) {
            return shareOfHealthDamage;
        }
    }

    /** An Ability Power part added to a melee hit, rescaled so it carries the player's Magic instead of Might. */
    public static float asMagicPart(DamageSource source, LivingEntity victim, float abilityPowerPart) {
        if (AS_MAGIC_PART == null) return abilityPowerPart;
        try {
            return (float) AS_MAGIC_PART.invokeExact(source, victim, abilityPowerPart);
        } catch (Throwable failure) {
            return abilityPowerPart;
        }
    }

    @Nullable
    private static MethodHandle findHook(String name, String fallbackNote) {
        try {
            Class<?> handler = Class.forName("iskallia.vault.gear.power.might.MightDamageHandler");
            return MethodHandles.publicLookup().findStatic(handler, name, PART_TYPE);
        } catch (ReflectiveOperationException | LinkageError missing) {
            LOGGER.info("the_vault has no {} hook; {}", name, fallbackNote);
            return null;
        }
    }
}
