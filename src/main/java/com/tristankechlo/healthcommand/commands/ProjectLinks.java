package com.tristankechlo.healthcommand.commands;

import com.mojang.brigadier.context.CommandContext;
import com.tristankechlo.healthcommand.config.ConfigManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.util.Formatting;

import java.net.URISyntaxException;

public enum ProjectLinks {

    GITHUB("https://github.com/tristankechlo/HealthCommand", "Check out the source code on GitHub: "),
    ISSUE(GITHUB.url + "/issues", "If you found an issue, submit it here: "),
    WIKI(GITHUB.url + "/wiki", "Explanation for the command and config: "),
    DISCORD("https://discord.gg/bhUaWhq", "Join the Discord here: "),
    CURSEFORGE("https://curseforge.com/minecraft/mc-mods/health-command", "Check out the CurseForge page here: "),
    MODRINTH("https://modrinth.com/mod/health-command", "Check out the Modrinth page here: ");

    private final String url;
    private final String message;

    ProjectLinks(String url, String message) {
        this.url = url;
        this.message = message;
    }

    public int execute(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        try {
            MutableText link = ModCommand.clickableLink(this.url);
            MutableText message = new LiteralText(this.message).formatted(Formatting.WHITE).append(link);
            ModCommand.sendMessage(source, message, false);
        } catch (URISyntaxException e) {
            ConfigManager.LOGGER.error(e);
            ModCommand.sendMessage(source, new LiteralText("An error occurred! Please check the server console!").formatted(Formatting.RED), true);
        }
        return 1;
    }

}
