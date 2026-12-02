package com.alex.test.command;

import com.alex.test.Tr;
import com.alex.test.village.VillageManager;
import com.alex.test.village.VillageManagerRegistry;
import com.alex.test.village.names.VillageNames;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import javax.annotation.Nullable;

/**
 * {@code /village rename <new name>} names the village whose border you stand in; {@code /village rename} on its
 * own gives it back the name it was founded with ("Village of Evergreen"). For the village's owner and for operators (who can clear
 * a rude name anywhere). The Mayor's Village rules page does the same.
 */
public final class VillageNameCommands {

    private VillageNameCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("village")
                .then(Commands.literal("rename")
                        .executes(ctx -> rename(ctx.getSource(), null))
                        .then(Commands.argument("name", StringArgumentType.greedyString())
                                .executes(ctx -> rename(ctx.getSource(), StringArgumentType.getString(ctx, "name"))))));
    }

    private static int rename(CommandSourceStack source, @Nullable String name) {
        VillageManager village = villageAt(source);
        if (village == null) {
            source.sendFailure(Tr.c("chat.dynamicvillages.name.not_inside", "You're not inside a village."));
            return 0;
        }
        Component refused = VillageNames.rename(source.getServer(), source.getPlayer(), village, name);
        if (refused != null) {
            source.sendFailure(refused);
            return 0;
        }
        // A player stands in the village, so the village's own line ("[Village] Anna renamed the village to ...")
        // already told them; only the console (or a command block) gets an answer of its own.
        if (source.getPlayer() != null) return 1;
        Component now = VillageNames.get(village, VillageNames.Form.TITLE);
        source.sendSuccess(() -> name == null || name.isBlank()
                ? Tr.c("chat.dynamicvillages.name.reset_done", "The village is called %s again.", now)
                : Tr.c("chat.dynamicvillages.name.renamed_done", "The village is now called %s.", now), true);
        return 1;
    }

    /** The village whose border holds the command's spot, running or paused; null for none. */
    @Nullable
    private static VillageManager villageAt(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos pos = BlockPos.containing(source.getPosition());
        for (VillageManager village : VillageManagerRegistry.get(source.getServer()).all()) {
            if (village.getLevel() != level || village.getBellPos() == null) continue;
            if (village.contains(pos)) return village;
        }
        return null;
    }
}
