package com.tristankechlo.healthcommand.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tristankechlo.healthcommand.config.ConfigManager;
import com.tristankechlo.healthcommand.config.HealthCommandConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Collection;
import java.util.UUID;

public class HealthCommand {

    protected static final UUID UUID = java.util.UUID.fromString("cd4b25c8-660c-499f-a06f-2a818257c121");

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("health")
                .requires((player) -> player.hasPermission(HealthCommandConfig.get().permissionLevel()))
                .then(Commands.literal("add")
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .then(Commands.argument("amount", FloatArgumentType.floatArg())
                                        .executes(HealthCommand::addHealth)
                                        .then(Commands.argument("expandMaxHealth", BoolArgumentType.bool())
                                                .executes((c) -> addHealth(c, BoolArgumentType.getBool(c, "expandMaxHealth")))
                                        )
                                )
                        )
                )
                .then(Commands.literal("set")
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .then(Commands.argument("newHealth", FloatArgumentType.floatArg(0))
                                        .executes(HealthCommand::setHealth)
                                        .then(Commands.argument("updateMaxHealth", BoolArgumentType.bool())
                                                .executes((c) -> setHealth(c, BoolArgumentType.getBool(c, "updateMaxHealth")))
                                        )
                                )
                        )
                )
                .then(Commands.literal("get")
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .executes(HealthCommand::getHealth)
                        )
                )
                .then(Commands.literal("reset")
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .executes(HealthCommand::resetHealth)
                        )
                )
        );
        ConfigManager.LOGGER.info("Command '/health' registered");
    }

    private static int addHealth(CommandContext<CommandSourceStack> context, boolean updateMaxHealth) throws CommandSyntaxException {
        final CommandSourceStack source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgument.getEntities(context, "targets");
        final float amount = FloatArgumentType.getFloat(context, "amount");

        int i = 0;
        LivingEntity lastModified = null;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity)) {
                continue;
            }
            if (entity instanceof Player player) {
                if (player.isCreative() || player.isSpectator()) {
                    continue;
                }
            }
            if (CommandLogic.addHealthSingle(lastModified = (LivingEntity) entity, amount, updateMaxHealth)) {
                i++;
            }
        }

        // send response
        if (i == 0) {
            source.sendFailure(new TextComponent("There were no entities with a health attribute in your selection."));
        } else if (i == 1) {
            final String m = "New health of " + lastModified.getName().getString() + " is " + lastModified.getHealth();
            source.sendSuccess(new TextComponent(m), false);
        } else {
            final String m = "Health of " + i + " entities is increased by " + amount;
            source.sendSuccess(new TextComponent(m), false);
        }
        return i;
    }

    private static int setHealth(CommandContext<CommandSourceStack> context, boolean updateMaxHealth) throws CommandSyntaxException {
        final CommandSourceStack source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgument.getEntities(context, "targets");
        final float newHealth = FloatArgumentType.getFloat(context, "newHealth");

        int i = 0;
        LivingEntity lastModified = null;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity)) {
                continue;
            }
            if (entity instanceof ServerPlayer player) {
                if (player.isCreative() || player.isSpectator()) {
                    continue;
                }
            }
            lastModified = (LivingEntity) entity;
            if (CommandLogic.setHealthSingle(lastModified, newHealth, updateMaxHealth)) {
                i++;
            }
        }

        // send response
        if (i == 0) {
            source.sendFailure(new TextComponent("There were no entities with a health attribute in your selection."));
        } else if (i == 1) {
            final String m = "New health of " + lastModified.getName().getString() + " is " + lastModified.getHealth();
            source.sendSuccess(new TextComponent(m), false);
        } else {
            final String m = "New health of " + i + " entities is now " + newHealth;
            source.sendSuccess(new TextComponent(m), false);
        }
        return i;
    }

    private static int getHealth(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final CommandSourceStack source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgument.getEntities(context, "targets");

        int lastSeenHealth = 0;

        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity livingEntity)) {
                continue;
            }
            float health = livingEntity.getHealth();
            lastSeenHealth = Math.round(health);
            source.sendSuccess(new TextComponent(livingEntity.getName().getString() + " has " + health + " health left."), false);
        }

        if (targets.size() == 1) {
            return lastSeenHealth;
        }
        return targets.size();
    }

    private static int resetHealth(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final CommandSourceStack source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgument.getEntities(context, "targets");

        int i = 0;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity livingEntity)) {
                continue;
            }
            AttributeInstance attribute = livingEntity.getAttribute(Attributes.MAX_HEALTH);
            if (attribute == null) {
                continue;
            }
            attribute.removeModifier(UUID);
            source.sendSuccess(new TextComponent("Resetted the health of " + livingEntity.getName().getString()), false);
            i++;
        }
        return i;
    }

    // #################################################
    // HELPER METHODS
    // #################################################

    private static int addHealth(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return addHealth(context, false);
    }

    private static int setHealth(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return setHealth(context, false);
    }

}
