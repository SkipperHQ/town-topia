package com.alex.test.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A glowing hostile mob is outlined red instead of white: the alarm bell's reveal, the raid omen glow and
 * the warlord's glow all mean danger. Only mobs on no scoreboard team: a team's own colour still wins.
 * Client only (the outline colour is read by the renderer); HEAD, so a mod that replaces the method is
 * not broken by it.
 */
@Mixin(Entity.class)
public abstract class EntityDangerGlowMixin {

    /** Bright red, as {@code ChatFormatting.RED}. */
    private static final int DANGER_RED = 0xFF5555;

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true, require = 0)
    private void towntopia$dangerRed(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Enemy && self.getTeam() == null && self.isCurrentlyGlowing()) {
            cir.setReturnValue(DANGER_RED);
        }
    }
}
