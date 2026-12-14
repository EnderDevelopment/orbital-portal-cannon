package com.example.orbitalportalcannon;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Registers the /portal give command that hands the Orbital Portal Cannon to a player. */
public final class PortalGiveCommand {

    private PortalGiveCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(PortalGiveCommand::registerCommand);
    }

    private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher,
                                        net.minecraft.commands.CommandBuildContext buildContext,
                                        Commands.CommandSelection selection) {
        dispatcher.register(Commands.literal("portal")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("user", EntityArgument.player())
                                .executes(context -> {
                                    ServerPlayer target = EntityArgument.getPlayer(context, "user");
                                    ItemStack stack = new ItemStack(OrbitalPortalCannonMod.ORBITAL_PORTAL_CANNON);
                                    Inventory inventory = target.getInventory();
                                    if (!inventory.add(stack)) {
                                        target.drop(stack, false);
                                    }
                                    context.getSource().sendSuccess(
                                            () -> Component.literal("Gave the Orbital Portal Cannon to "
                                                    + target.getGameProfile().getName()),
                                            true);
                                    target.sendSystemMessage(Component.literal(
                                            "You received the Orbital Portal Cannon!"));
                                    return 1;
                                }))));
    }
}
