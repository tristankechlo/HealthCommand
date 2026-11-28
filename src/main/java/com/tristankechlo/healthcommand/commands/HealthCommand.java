package com.tristankechlo.healthcommand.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tristankechlo.healthcommand.config.ConfigManager;
import com.tristankechlo.healthcommand.config.HealthCommandConfig;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.LiteralText;

import java.util.Collection;
import java.util.UUID;

public class HealthCommand {

    protected static final UUID UUID = java.util.UUID.fromString("cd4b25c8-660c-499f-a06f-2a818257c121");

    public static void register(final CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("health")
                .requires((player) -> player.hasPermissionLevel(HealthCommandConfig.get().permissionLevel()))
                .then(CommandManager.literal("add")
                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                .then(CommandManager.argument("amount", FloatArgumentType.floatArg())
                                        .executes(HealthCommand::addHealth)
                                        .then(CommandManager.argument("expandMaxHealth", BoolArgumentType.bool())
                                                .executes((c) -> addHealth(c, BoolArgumentType.getBool(c, "expandMaxHealth")))
                                        )
                                )
                        )
                )
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                .then(CommandManager.argument("newHealth", FloatArgumentType.floatArg(0))
                                        .executes(HealthCommand::setHealth)
                                        .then(CommandManager.argument("updateMaxHealth", BoolArgumentType.bool())
                                                .executes((c) -> setHealth(c, BoolArgumentType.getBool(c, "updateMaxHealth")))
                                        )
                                )
                        )
                )
                .then(CommandManager.literal("get")
                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                .executes(HealthCommand::getHealth)
                        )
                )
                .then(CommandManager.literal("reset")
                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                .executes(HealthCommand::resetHealth)
                        )
                )
        );
        ConfigManager.LOGGER.info("Command '/health' registered");
    }

    private static int addHealth(CommandContext<ServerCommandSource> context, boolean updateMaxHealth) throws CommandSyntaxException {
        final ServerCommandSource source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgumentType.getEntities(context, "targets");
        final float amount = FloatArgumentType.getFloat(context, "amount");

        int i = 0;
        LivingEntity lastModified = null;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity)) {
                continue;
            }
            if (entity instanceof PlayerEntity) {
                PlayerEntity player = (PlayerEntity) entity;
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
            source.sendError(new LiteralText("There were no entities with a health attribute in your selection."));
        } else if (i == 1) {
            final String m = "New health of " + lastModified.getName().getString() + " is " + lastModified.getHealth();
            source.sendFeedback(new LiteralText(m), false);
        } else {
            final String m = "Health of " + i + " entities is increased by " + amount;
            source.sendFeedback(new LiteralText(m), false);
        }
        return i;
    }

    private static int setHealth(CommandContext<ServerCommandSource> context, boolean updateMaxHealth) throws CommandSyntaxException {
        final ServerCommandSource source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgumentType.getEntities(context, "targets");
        final float newHealth = FloatArgumentType.getFloat(context, "newHealth");

        int i = 0;
        LivingEntity lastModified = null;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity)) {
                continue;
            }
            if (entity instanceof ServerPlayerEntity) {
                ServerPlayerEntity player = (ServerPlayerEntity) entity;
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
            source.sendError(new LiteralText("There were no entities with a health attribute in your selection."));
        } else if (i == 1) {
            final String m = "New health of " + lastModified.getName().getString() + " is " + lastModified.getHealth();
            source.sendFeedback(new LiteralText(m), false);
        } else {
            final String m = "New health of " + i + " entities is now " + newHealth;
            source.sendFeedback(new LiteralText(m), false);
        }
        return i;
    }

    private static int getHealth(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        final ServerCommandSource source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgumentType.getEntities(context, "targets");

        int lastSeenHealth = 0;

        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity)) {
                continue;
            }
            LivingEntity livingEntity = (LivingEntity) entity;
            float health = livingEntity.getHealth();
            lastSeenHealth = Math.round(health);
            source.sendFeedback(new LiteralText(livingEntity.getName().getString() + " has " + health + " health left."), false);
        }

        if (targets.size() == 1) {
            return lastSeenHealth;
        }
        return targets.size();
    }

    private static int resetHealth(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        final ServerCommandSource source = context.getSource();
        final Collection<? extends Entity> targets = EntityArgumentType.getEntities(context, "targets");

        int i = 0;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity)) {
                continue;
            }
            LivingEntity livingEntity = (LivingEntity) entity;
            EntityAttributeInstance attribute = livingEntity.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
            if (attribute == null) {
                continue;
            }
            attribute.removeModifier(UUID);
            source.sendFeedback(new LiteralText("Resetted the health of " + livingEntity.getName().getString()), false);
            i++;
        }
        return i;
    }

    // #################################################
    // HELPER METHODS
    // #################################################

    private static int addHealth(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        return addHealth(context, false);
    }

    private static int setHealth(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        return setHealth(context, false);
    }

}
