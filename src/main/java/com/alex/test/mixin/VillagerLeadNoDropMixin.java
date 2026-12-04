package com.alex.test.mixin;

import com.alex.test.entity.NpcEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * A leash held by one of our villagers never drops a lead item when it comes
 * off. The villager's lead is its own and stays in its pack, so any item
 * dropped was an extra one. {@code LedAnimals.release} and the leash mixins
 * already take the leash off without an item; this covers the ways vanilla
 * and other mods end a leash themselves (the animal dies on the lead, the
 * villager dies or is removed, a pet teleports back to its owner).
 */
@Mixin(Mob.class)
public abstract class VillagerLeadNoDropMixin {

    @ModifyVariable(method = "dropLeash(ZZ)V", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private boolean dynamicvillages$keepVillagerLead(boolean dropItem) {
        if (dropItem && ((Mob) (Object) this).getLeashHolder() instanceof NpcEntity) return false;
        return dropItem;
    }
}
