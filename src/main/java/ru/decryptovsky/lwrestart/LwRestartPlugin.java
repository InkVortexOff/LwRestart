package ru.decryptovsky.lwrestart;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import ru.decryptovsky.lwrestart.util.Messages;
import ru.decryptovsky.lwrestart.util.Settings;
import ru.decryptovsky.lwrestart.util.Text;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class LwRestartPlugin extends JavaPlugin {

    private static final String GRADIENT_FROM = "#FF5F6D";
    private static final String GRADIENT_TO = "#FFC371";

    private static final List<String> BANNER = List.of(
            "█     █   █ ████  █████ █████ █████  ███  ████  █████",
            "█     █   █ █   █ █     █       █   █   █ █   █   █  ",
            "█     █ █ █ ████  ████  █████   █   █████ ████    █  ",
            "█     ██ ██ █  █  █         █   █   █   █ █  █    █  ",
            "█████ █   █ █   █ █████ █████   █   █   █ █   █   █  "
    );

    private static final String SHUTDOWN_MESSAGE =
            "<gray>⎰ <gradient:#FF5F6D:#FFC371><bold>LwRestart</bold></gradient> <gray>⎱</gray> <red>● Плагин успешно деактивирован!</red>";

    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    private Settings settings;
    private Messages messages;
    private RestartService restarts;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        migrateConfig();

        settings = new Settings(this);
        settings.reload();
        messages = new Messages(this);
        restarts = new RestartService(this);

        RestartCommand command = new RestartCommand(this);
        PluginCommand pluginCommand = getCommand("lwrestart");

        if (pluginCommand == null) {
            getLogger().severe("Команда /lwrestart не зарегистрирована в plugin.yml");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        pluginCommand.setExecutor(command);
        pluginCommand.setTabCompleter(command);

        getServer().getPluginManager().registerEvents(new RestartListener(this), this);

        printStartup();
    }

    @Override
    public void onDisable() {
        if (restarts != null) {
            restarts.shutdown();
        }

        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(SHUTDOWN_MESSAGE));
    }

    public void reloadPlugin() {
        reloadConfig();
        settings.reload();
    }

    private void migrateConfig() {
        try (InputStream stream = getResource("config.yml")) {
            if (stream == null) {
                return;
            }

            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));

            boolean changed = false;

            for (String key : defaults.getKeys(true)) {
                if (defaults.isConfigurationSection(key) || getConfig().isSet(key)) {
                    continue;
                }

                getConfig().set(key, defaults.get(key));
                changed = true;
            }

            if (changed) {
                saveConfig();
            }
        } catch (IOException exception) {
            getLogger().warning("Не удалось дополнить config.yml новыми ключами: " + exception.getMessage());
        }
    }

    private void printStartup() {
        for (String line : BANNER) {
            getServer().getConsoleSender().sendMessage(
                    Text.parse("<gradient:" + GRADIENT_FROM + ":" + GRADIENT_TO + ">" + line + "</gradient>")
            );
        }

        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(""));
        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(
                info("<green>● Плагин был успешно активирован!</green>")));
        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(
                info("<aqua>● Разработчик: decryptovsky</aqua>")));
        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(
                info("<yellow>● Версия плагина: " + getPluginMeta().getVersion() + "</yellow>")));
        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(
                info("<light_purple>● Боссбар: " + (settings.bossbarEnabled
                        ? "<green>включён</green>" : "<red>выключен</red>")
                        + ", порогов в чате: <white>" + settings.announceSeconds.size()
                        + "</white></light_purple>")));
        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(
                info("<light_purple>● Запуск: <white>/lwrestart 300</white></light_purple>")));
    }

    private String info(String text) {
        return "<gray>⎰ <gradient:" + GRADIENT_FROM + ":" + GRADIENT_TO
                + "><bold>LwRestart</bold></gradient> <gray>⎱</gray> " + text;
    }

    public Settings settings() {
        return settings;
    }

    public Messages messages() {
        return messages;
    }

    public RestartService restarts() {
        return restarts;
    }
}
