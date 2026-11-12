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
    @Nullable
    private static final MethodHandle WITHOUT_MIGHT = findWithoutMight();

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

    @Nullable
    private static MethodHandle findWithoutMight() {
        try {
            Class<?> handler = Class.forName("iskallia.vault.gear.power.might.MightDamageHandler");
            MethodType type = MethodType.methodType(float.class, DamageSource.class, LivingEntity.class, float.class);
            return MethodHandles.publicLookup().findStatic(handler, "withoutMight", type);
        } catch (ReflectiveOperationException | LinkageError missing) {
            LOGGER.info("the_vault has no Might hook; reaving and execution damage are added as they are");
            return null;
        }
    }
}
