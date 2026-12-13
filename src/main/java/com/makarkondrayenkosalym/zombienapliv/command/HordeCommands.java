package com.makarkondrayenkosalym.zombienapliv.command;

import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import com.makarkondrayenkosalym.zombienapliv.logic.HordeManager;
import com.makarkondrayenkosalym.zombienapliv.logic.CoinEconomy;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

import java.util.List;

public final class HordeCommands {
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("horde")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("status")
                                .executes(context -> {
                                    HordeSavedData data = getData(context.getSource().getLevel());
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            "Zombie Horde | night " + data.getCurrentNight()
                                                    + " | enabled=" + data.isEnabled()
                                                    + " | difficulty=" + data.getDifficulty()
                                                    + " | size=" + (data.getSizeOverride() == 0 ? "auto" : data.getSizeOverride())
                                                    + " | power=" + (data.getPowerOverride() == 0 ? "auto (" + data.getEffectivePowerLevel() + ")" : data.getPowerOverride())
                                                    + " | wood=" + data.isBlockBreakingEnabled()
                                                    + " | building=" + data.isBlockBuildingEnabled()
                                                    + " | stone=" + data.isStoneBreachEnabled()
                                                    + " | noise=" + data.isNoiseEnabled()
                                                    + " | lastSpawn=" + data.getLastHordeSize()
                                                    + " | reinforcementTick=" + data.getLastReinforcementGameTime()
                                                    + " | doMobSpawning=" + context.getSource().getLevel().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
                                    ), false);
                                    return 1;
                                }))
                        .then(Commands.literal("start")
                                .executes(context -> {
                                    HordeSavedData data = getData(context.getSource().getLevel());
                                    data.setEnabled(true);
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            "Zombie hordes enabled. Current progression night: " + data.getCurrentNight()
                                    ), true);
                                    return 1;
                                }))
                        .then(Commands.literal("stop")
                                .executes(context -> {
                                    HordeSavedData data = getData(context.getSource().getLevel());
                                    data.setEnabled(false);
                                    context.getSource().sendSuccess(() -> Component.literal("Zombie hordes disabled."), true);
                                    return 1;
                                }))
                        .then(Commands.literal("reset")
                                .executes(context -> {
                                    HordeSavedData data = getData(context.getSource().getLevel());
                                    data.resetProgress();
                                    data.setLastTriggeredDay(context.getSource().getLevel().getDayTime() / 24000L);
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            "Horde progression reset. Automatic spawning remains enabled."
                                    ), true);
                                    return 1;
                                }))
                        .then(Commands.literal("night")
                                .then(Commands.argument("number", IntegerArgumentType.integer(0, 1000))
                                        .executes(context -> {
                                            int number = IntegerArgumentType.getInteger(context, "number");
                                            getData(context.getSource().getLevel()).setCurrentNight(number);
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Horde progression set to night " + number + "."
                                            ), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("size")
                                .then(Commands.literal("auto")
                                        .executes(context -> {
                                            getData(context.getSource().getLevel()).setSizeOverride(0);
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Horde size now scales automatically with the night."
                                            ), true);
                                            return 1;
                                        }))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 60))
                                        .executes(context -> {
                                            int amount = IntegerArgumentType.getInteger(context, "amount");
                                            getData(context.getSource().getLevel()).setSizeOverride(amount);
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Fixed horde size set to " + amount + "."
                                            ), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("power")
                                .then(Commands.literal("auto")
                                        .executes(context -> {
                                            getData(context.getSource().getLevel()).resetPowerOverride();
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Horde strength now follows the current progression night."
                                            ), true);
                                            return 1;
                                        }))
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 300))
                                        .executes(context -> {
                                            int level = IntegerArgumentType.getInteger(context, "level");
                                            getData(context.getSource().getLevel()).setPowerOverride(level);
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Horde strength level set to " + level + "."
                                            ), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("difficulty")
                                .then(Commands.argument("level", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                List.of("easy", "normal", "hard"), builder
                                        ))
                                        .executes(context -> {
                                            String value = StringArgumentType.getString(context, "level").toLowerCase();
                                            if (!value.equals("easy") && !value.equals("normal") && !value.equals("hard")) {
                                                context.getSource().sendFailure(Component.literal(
                                                        "Use: /horde difficulty <easy|normal|hard>"
                                                ));
                                                return 0;
                                            }
                                            getData(context.getSource().getLevel()).setDifficulty(value);
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "Horde difficulty set to " + value + "."
                                            ), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("coins")
                                .then(Commands.literal("give")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1_000_000_000))
                                                .executes(context -> modifyCoins(context, true, false))
                                                .then(Commands.argument("target", EntityArgument.player())
                                                        .executes(context -> modifyCoins(context, true, true)))))
                                .then(Commands.literal("take")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1_000_000_000))
                                                .executes(context -> modifyCoins(context, false, false))
                                                .then(Commands.argument("target", EntityArgument.player())
                                                        .executes(context -> modifyCoins(context, false, true))))))
                        .then(Commands.literal("spawn")
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    int spawned = HordeManager.spawnForPlayer(player);
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            "Test horde spawned: " + spawned + " zombies."
                                    ), true);
                                    return spawned > 0 ? 1 : 0;
                                }))
        );
    }


    private static int modifyCoins(CommandContext<CommandSourceStack> context,
                                   boolean give, boolean hasExplicitTarget) throws CommandSyntaxException {
        ServerPlayer target = hasExplicitTarget
                ? EntityArgument.getPlayer(context, "target")
                : context.getSource().getPlayerOrException();
        int requested = IntegerArgumentType.getInteger(context, "amount");
        int before = CoinEconomy.getBalance(target);
        int after = CoinEconomy.adjustBalanceForCommand(target, give ? requested : -requested);
        int changed = Math.abs(after - before);

        String action = give ? "начислено" : "снято";
        String sign = give ? "+" : "-";
        String result = "Игроку " + target.getGameProfile().getName() + " " + action
                + " " + changed + " коинов. Баланс: " + after + ".";
        context.getSource().sendSuccess(() -> Component.literal(result), true);

        if (context.getSource().getEntity() != target) {
            target.sendSystemMessage(Component.literal(
                    "Администратор изменил твой баланс: " + sign + changed + " коинов. Баланс: " + after + "."
            ));
        }
        return 1;
    }

    private static HordeSavedData getData(ServerLevel level) {
        return HordeSavedData.get(level.getServer().overworld());
    }
}
