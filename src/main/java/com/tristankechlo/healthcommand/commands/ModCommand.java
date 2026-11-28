package com.tristankechlo.healthcommand.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.tristankechlo.healthcommand.config.ConfigManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.util.Formatting;

import java.net.URISyntaxException;

import static net.minecraft.server.command.CommandManager.literal;


public class ModCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        LiteralArgumentBuilder<ServerCommandSource> command = literal("healthcommand")
                .then(literal("config").requires((source) -> source.hasPermissionLevel(3))
                        .then(literal("reload").executes(ModCommand::configReload))
                        .then(literal("reset").executes(ModCommand::configReset)))
                .then(literal("github").executes(ProjectLinks.GITHUB::execute))
                .then(literal("issue").executes(ProjectLinks.ISSUE::execute))
                .then(literal("wiki").executes(ProjectLinks.WIKI::execute))
                .then(literal("discord").executes(ProjectLinks.DISCORD::execute))
                .then(literal("curseforge").executes(ProjectLinks.CURSEFORGE::execute))
                .then(literal("modrinth").executes(ProjectLinks.MODRINTH::execute));
        dispatcher.register(command);
        ConfigManager.LOGGER.info("Command '/healthcommand' registered");
    }

    private static int configReload(CommandContext<ServerCommandSource> context) {
        ConfigManager.reloadConfig();
        MutableText message = new LiteralText("Config was successfully reloaded.");
        sendMessage(context.getSource(), message.formatted(Formatting.WHITE), true);
        return 1;
    }

    private static int configReset(CommandContext<ServerCommandSource> context) {
        ConfigManager.resetConfig();
        MutableText message = new LiteralText("Config was successfully set to default.");
        sendMessage(context.getSource(), message.formatted(Formatting.WHITE), true);
        return 1;
    }

    // #################################################
    // HELPER METHODS
    // #################################################

    private static MutableText start() {
        return new LiteralText("[HealthCommand] ").formatted(Formatting.GOLD);
    }

    public static void sendMessage(ServerCommandSource source, MutableText message, boolean broadcastToOps) {
        MutableText start = start().append(message);
        source.sendFeedback(start, broadcastToOps);
    }

    private static MutableText clickableLink(String url, String displayText) {
        MutableText mutableComponent = new LiteralText(displayText);
        mutableComponent.formatted(Formatting.GREEN, Formatting.UNDERLINE);
        mutableComponent.styled(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)));
        return mutableComponent;
    }

    public static MutableText clickableLink(String url) throws URISyntaxException {
        return clickableLink(url, url);
    }
}
