// OntaDev_Magnet Plugin
// Авторские права (c) 2025 OntaDev
// Лицензия: MIT

package com.ontadev.magnet.command.magnet;

import com.ontadev.libs.command.SubCommand;
import com.ontadev.libs.config.YamlConfig;
import com.ontadev.libs.util.MainThreadExecutor;
import com.ontadev.magnet.config.Config;
import com.ontadev.magnet.config.MessageConfig;
import com.ontadev.magnet.service.MagnetService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SubReload extends SubCommand {
    private static final Logger LOGGER = Logger.getLogger(SubReload.class.getName());

    private final MagnetService magnetService;
    private final Config config;
    private final MessageConfig messageConfig;
    private final MainThreadExecutor mainThreadExecutor;
    private boolean reloadInProgress;

    public SubReload(
            MagnetService magnetService,
            Config config,
            MessageConfig messageConfig,
            MainThreadExecutor mainThreadExecutor
    ) {
        super("reload");

        this.magnetService = magnetService;
        this.config = config;
        this.messageConfig = messageConfig;
        this.mainThreadExecutor = mainThreadExecutor;
    }

    private String getPermission() {
        return "magnet.reload";
    }

    @Override
    public String getPermission(CommandSender sender, Command command, String label, String... args) {
        return getPermission();
    }

    @Override
    public void noPermission(CommandSender sender, Command command, String label, String... args) {
        messageConfig.getNoPermission().send(sender);
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String... args) {
        if (reloadInProgress) {
            messageConfig.getPluginReloadInProgress().send(sender);
            return;
        }
        reloadInProgress = true;

        Config loadedConfig = new Config();
        MessageConfig loadedMessages = new MessageConfig();
        CompletableFuture.allOf(
                readConfig(config, loadedConfig),
                readConfig(messageConfig, loadedMessages)
        ).thenRunAsync(() -> {
            config.applyFrom(loadedConfig);
            messageConfig.applyFrom(loadedMessages);
            magnetService.reload();
        }, mainThreadExecutor).whenCompleteAsync((ignored, error) -> {
            reloadInProgress = false;
            if (error != null) {
                LOGGER.log(Level.WARNING, "Failed to reload Magnet configuration", error);
                messageConfig.getPluginReloadFailed().send(sender);
                return;
            }
            messageConfig.getPluginReloaded().send(sender);
        }, mainThreadExecutor);
    }

    private CompletableFuture<Void> readConfig(YamlConfig current, YamlConfig target) {
        target.setConfigLoader(current.getConfigLoader());
        target.setFile(current.getFile());
        return target.reloadAsync();
    }

    @Override
    public void sendUsage(CommandSender sender, Command command, String label, String... args) {
        if (!sender.hasPermission(getPermission())) {
            noPermission(sender, command, label, args);
            return;
        }

        messageConfig.getPluginReloadUsage().send(sender);
    }
}
