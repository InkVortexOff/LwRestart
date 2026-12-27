package ru.decryptovsky.lwrestart;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class RestartListener implements Listener {

    private final LwRestartPlugin plugin;

    public RestartListener(LwRestartPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.restarts().showBossBar(event.getPlayer());
    }
}
