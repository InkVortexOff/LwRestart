package ru.decryptovsky.lwrestart.util;

import org.bukkit.configuration.file.FileConfiguration;
import ru.decryptovsky.lwrestart.LwRestartPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Settings {

    private final LwRestartPlugin plugin;

    public int defaultSeconds = 300;
    public int maxSeconds = 86400;
    public boolean bossbarEnabled = true;
    public String bossbarColor = "RED";
    public String bossbarOverlay = "PROGRESS";
    public int announceEverySecondBelow = 10;
    public List<String> finishCommands = List.of("restart");
    public Set<Integer> announceSeconds = Set.of(600, 300, 180, 120, 60, 30, 15, 10, 5, 4, 3, 2, 1);

    public Settings(LwRestartPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        FileConfiguration config = plugin.getConfig();

        defaultSeconds = Math.max(1, config.getInt("settings.default-seconds", 300));
        maxSeconds = Math.max(1, config.getInt("settings.max-seconds", 86400));

        bossbarEnabled = config.getBoolean("settings.bossbar.enabled", true);
        bossbarColor = config.getString("settings.bossbar.color", "RED");
        bossbarOverlay = config.getString("settings.bossbar.overlay", "PROGRESS");

        announceEverySecondBelow = Math.max(0, config.getInt("settings.announce-every-second-below", 10));

        List<String> commands = config.getStringList("settings.finish-commands");
        finishCommands = commands.isEmpty() ? List.of("restart") : new ArrayList<>(commands);

        announceSeconds = new HashSet<>(config.getIntegerList("settings.announce-seconds"));
        if (announceSeconds.isEmpty()) {
            announceSeconds = Set.of(600, 300, 180, 120, 60, 30, 15, 10, 5, 4, 3, 2, 1);
        }
    }
}
