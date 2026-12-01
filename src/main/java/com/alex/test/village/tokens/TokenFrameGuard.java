package com.alex.test.village.tokens;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;

/**
 * A token in an item frame is only ever taken out by a player.
 *
 * <p>Vanilla pops the item out of a frame on any hit, so a pillager's arrow, a
 * zombie, a villager's swing, a dispenser's arrow or a creeper's blast knocked
 * a building or guard post token out and the building stopped working, often
 * in the middle of a raid with nobody nearby to notice. The frame now takes no
 * harm from anything that has no player behind it, wherever it hangs.
 *
 * <p>Hits with a player behind them (by hand, their arrow or potion, their
 * tamed animal) are left to {@link com.alex.test.village.claims.ClaimLock}:
 * on an owned village's land only players who may build there can take a token
 * down, so Visitors and Hostile players cannot.
 */
public final class TokenFrameGuard {

    private TokenFrameGuard() {}

    /** After ClaimLock (HIGHEST), which settles hits that have a player behind them. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurtCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.isInvulnerable()) return;
        if (!(event.getEntity() instanceof ItemFrame frame)) return;
        ItemStack item = frame.getItem();
        if (item.isEmpty() || !ItemFrameTokenRegistry.isToken(item)) return;
        if (hasPlayerBehind(event.getSource().getEntity())) return;
        event.setInvulnerable(true);
    }

    /** The hitter is a player, or a tamed animal a player owns. */
    private static boolean hasPlayerBehind(Entity cause) {
        if (cause instanceof Player) return true;
        return cause instanceof OwnableEntity pet && pet.getOwner() instanceof Player;
    }
}
