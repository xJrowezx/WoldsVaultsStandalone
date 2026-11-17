package xyz.iwolfking.woldsvaults.util;

import iskallia.vault.entity.VaultBoss;
import iskallia.vault.entity.boss.TheVesselEntity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Damage sized as a share of the target's health is cut on bosses, or a boss bar melts in seconds. A boss is anything
 * that implements {@link VaultBoss} (every the_vault boss does) plus the Vessel, which does not. On a boss the Execution
 * bonus is also never more than the hit it rides on, so it scales with the player's gear and not the boss's health bar.
 */
public final class BossShareDamage {

    public static final float EXECUTION_SHARE = 0.25F;
    public static final float HEMORRHAGE_PULSE_SHARE = 0.0025F;

    private BossShareDamage() {
    }

    public static boolean isBoss(LivingEntity entity) {
        return entity instanceof VaultBoss || entity instanceof TheVesselEntity;
    }
}
