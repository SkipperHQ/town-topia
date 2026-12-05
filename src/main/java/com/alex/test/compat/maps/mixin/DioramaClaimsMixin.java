package com.alex.test.compat.maps.mixin;

import com.alex.test.compat.maps.client.ClaimsMapHook;
import io.github.dioramaaddons.claims.network.StatePayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Diorama Claims add-on: adds villages to the claim map it receives. Checked against Diorama Claims 0.3.0. */
@Pseudo
@Mixin(targets = "io.github.dioramaaddons.claims.client.ClientPayloads", remap = false)
abstract class DioramaClaimsMixin {

    @ModifyVariable(method = "state", at = @At("HEAD"), argsOnly = true, remap = false)
    private static StatePayload towntopia$addVillages(StatePayload state) {
        try {
            return ClaimsMapHook.withVillages(state);
        } catch (RuntimeException | LinkageError e) {
            return state;
        }
    }
}
