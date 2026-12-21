package ru.b4lmor.healingreimagined.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import ru.b4lmor.healingreimagined.core.ModContent;

/**
 * Testing utility: sets a player's health directly, bypassing the nourishment system.
 * Also clears running timed effects so the value stays where it was put.
 * <p>
 * Usage: {@code /healingreimagined sethealth <hp> [target]} or {@code /sethp <hp> [target]}.
 */
public final class SetHealthCommand {
    private static final SimpleCommandExceptionType NO_TARGET = new SimpleCommandExceptionType(
            Component.translatable("command.healingreimagined.sethealth.no_target"));

    private SetHealthCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("healingreimagined")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("sethealth")
                        .then(Commands.argument("health", FloatArgumentType.floatArg(0.0F))
                                .executes(SetHealthCommand::setOwnHealth)
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(SetHealthCommand::setTargetHealth)))));

        // Short alias for quick testing in a single-player world.
        dispatcher.register(Commands.literal("sethp")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("health", FloatArgumentType.floatArg(0.0F))
                        .executes(SetHealthCommand::setOwnHealth)
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(SetHealthCommand::setTargetHealth))));
    }

    private static int setOwnHealth(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            throw NO_TARGET.create();
        }
        return apply(context, player);
    }

    private static int setTargetHealth(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return apply(context, EntityArgument.getPlayer(context, "target"));
    }

    private static int apply(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        float requested = FloatArgumentType.getFloat(context, "health");
        float health = Mth.clamp(requested, 0.0F, target.getMaxHealth());

        // A running nourishment would keep changing the value we just set.
        target.removeData(ModContent.ACTIVE);
        target.setHealth(health);

        context.getSource().sendSuccess(
                () -> Component.translatable("command.healingreimagined.sethealth.success", health, target.getDisplayName()),
                true);
        return Command.SINGLE_SUCCESS;
    }
}
