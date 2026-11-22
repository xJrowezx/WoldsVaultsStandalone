package xyz.iwolfking.woldsvaults.mixin.the_vault;

import iskallia.vault.VaultMod;
import iskallia.vault.gear.attribute.type.VaultGearAttributeTypeMerger;
import iskallia.vault.skill.base.Skill;
import iskallia.vault.snapshot.AttributeSnapshot;
import iskallia.vault.snapshot.AttributeSnapshotHelper;
import iskallia.vault.util.calc.ManaCostHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.iwolfking.woldsvaults.init.ModGearAttributes;


@Mixin(value = ManaCostHelper.class, remap = false)
public abstract class MixinManaCostHelper {


    @Inject(method = "adjustManaCost(Lnet/minecraft/server/level/ServerPlayer;Liskallia/vault/skill/base/Skill;F)F", at = @At("TAIL"), cancellable = true)
    private static void costReduction(ServerPlayer player, Skill skill, float cost, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(woldsVaults$applyCostReduction(player, cir.getReturnValueF()));
    }

    // require = 0: the display method only exists in the_vault builds that have the Modern HUD.
    @Inject(method = "adjustManaCostForDisplay(Lnet/minecraft/world/entity/player/Player;Liskallia/vault/skill/base/Skill;F)F", at = @At("TAIL"), cancellable = true, require = 0)
    private static void costReductionForDisplay(Player player, Skill skill, float cost, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(woldsVaults$applyCostReduction(player, cir.getReturnValueF()));
    }

    @Unique
    private static float woldsVaults$applyCostReduction(Player player, float finalCost) {
        AttributeSnapshot snapshot = AttributeSnapshotHelper.getInstance().getSnapshot(player);
        float cap = 0.50F;

        //increase cap via gear (May use this logic later)
        cap += snapshot.getAttributeValue(
                ModGearAttributes.MANA_COST_REDUCTION_CAP,
                VaultGearAttributeTypeMerger.floatSum()
        );

        cap = Mth.clamp(cap, 0.0F, 0.95F);
        float reduction = snapshot.getAttributeValue(
                ModGearAttributes.MANA_COST_REDUCTION,
                VaultGearAttributeTypeMerger.floatSum()
        );
        reduction = Mth.clamp(reduction, 0.0F, cap);
        return finalCost * (1.0F - reduction);
    }
}
