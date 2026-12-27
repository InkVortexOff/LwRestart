package ru.decryptovsky.lwrestart;

import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import ru.decryptovsky.lwrestart.util.Messages;
import ru.decryptovsky.lwrestart.util.Settings;
import ru.decryptovsky.lwrestart.util.TimeFormat;

import java.util.Locale;

public final class RestartService {

    private final LwRestartPlugin plugin;

    private BukkitTask task;
    private BossBar bossBar;
    private int total;
    private int remaining;

    public RestartService(LwRestartPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isRunning() {
        return task != null;
    }

    public int remaining() {
        return remaining;
    }

    public int total() {
        return total;
    }

    public void start(int seconds) {
        stop();

        this.total = Math.max(1, seconds);
        this.remaining = total;

        if (plugin.settings().bossbarEnabled) {
            bossBar = BossBar.bossBar(
                    bossBarComponent(),
                    1.0f,
                    bossBarColor(),
                    bossBarOverlay()
            );

            for (Player player : Bukkit.getOnlinePlayers()) {
                player.showBossBar(bossBar);
            }
        }

        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    public void cancel() {
        if (!isRunning()) {
            return;
        }

        stop();
        Bukkit.broadcast(plugin.messages().message("cancelled"));
    }

    public void shutdown() {
        stop();
    }

    public void showBossBar(Player player) {
        if (bossBar != null && isRunning() && plugin.settings().bossbarEnabled) {
            player.showBossBar(bossBar);
        }
    }

    private void tick() {
        remaining--;

        if (remaining <= 0) {
            finish();
            return;
        }

        updateBossBar();

        Settings settings = plugin.settings();
        boolean milestone = settings.announceSeconds.contains(remaining);
        boolean frequent = settings.announceEverySecondBelow > 0
                && remaining <= settings.announceEverySecondBelow;

        if (milestone || frequent) {
            Bukkit.broadcast(plugin.messages().message(
                    "countdown",
                    "time", TimeFormat.human(remaining),
                    "clock", TimeFormat.clock(remaining)
            ));
        }
    }

    private void finish() {
        stop();

        Bukkit.broadcast(plugin.messages().message("finished"));

        Bukkit.getScheduler().runTask(plugin, () -> {
            for (String command : plugin.settings().finishCommands) {
                if (command != null && !command.isBlank()) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
                }
            }
        });
    }

    private void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        if (bossBar != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.hideBossBar(bossBar);
            }
            bossBar = null;
        }

        remaining = 0;
        total = 0;
    }

    private void updateBossBar() {
        if (bossBar == null) {
            return;
        }

        bossBar.name(bossBarComponent());
        bossBar.progress(Math.max(0.0f, Math.min(1.0f, remaining / (float) total)));
    }

    private net.kyori.adventure.text.Component bossBarComponent() {
        Messages messages = plugin.messages();
        return messages.component(
                "bossbar",
                "time", TimeFormat.clock(Math.max(0, remaining)),
                "human", TimeFormat.human(Math.max(0, remaining))
        );
    }

    private BossBar.Color bossBarColor() {
        try {
            return BossBar.Color.valueOf(plugin.settings().bossbarColor.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return BossBar.Color.RED;
        }
    }

    private BossBar.Overlay bossBarOverlay() {
        try {
            return BossBar.Overlay.valueOf(plugin.settings().bossbarOverlay.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return BossBar.Overlay.PROGRESS;
        }
    }
}
