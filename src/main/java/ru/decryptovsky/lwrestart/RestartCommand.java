package ru.decryptovsky.lwrestart;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import ru.decryptovsky.lwrestart.util.TimeFormat;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RestartCommand implements TabExecutor {

    private static final Pattern TIME_PATTERN = Pattern.compile("^(?:(\\d+)h)?(?:(\\d+)m)?(?:(\\d+)s)?$");

    private final LwRestartPlugin plugin;

    public RestartCommand(LwRestartPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            plugin.messages().send(sender, "usage");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "cancel", "stop", "off" -> cancel(sender);
            case "status", "info" -> status(sender);
            case "reload" -> reload(sender);
            default -> start(sender, args[0]);
        }

        return true;
    }

    private void start(CommandSender sender, String rawTime) {
        if (!sender.hasPermission("lwrestart.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }

        Integer seconds = parseSeconds(rawTime);

        if (seconds == null) {
            plugin.messages().send(sender, "invalid-time");
            return;
        }

        if (seconds <= 0) {
            if (plugin.restarts().isRunning()) {
                plugin.restarts().cancel();
            } else {
                plugin.messages().send(sender, "not-running");
            }
            return;
        }

        if (seconds > plugin.settings().maxSeconds) {
            plugin.messages().send(sender, "too-long",
                    "max", TimeFormat.human(plugin.settings().maxSeconds));
            return;
        }

        boolean wasRunning = plugin.restarts().isRunning();
        plugin.restarts().start(seconds);

        Bukkit.broadcast(plugin.messages().message(
                wasRunning ? "already-running" : "started",
                "time", TimeFormat.human(seconds),
                "clock", TimeFormat.clock(seconds)
        ));
    }

    private void cancel(CommandSender sender) {
        if (!sender.hasPermission("lwrestart.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }

        if (!plugin.restarts().isRunning()) {
            plugin.messages().send(sender, "not-running");
            return;
        }

        plugin.restarts().cancel();
    }

    private void status(CommandSender sender) {
        if (!sender.hasPermission("lwrestart.status") && !sender.hasPermission("lwrestart.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }

        if (!plugin.restarts().isRunning()) {
            plugin.messages().send(sender, "not-running");
            return;
        }

        int remaining = plugin.restarts().remaining();
        int total = Math.max(1, plugin.restarts().total());
        int percent = Math.round(remaining * 100.0f / total);

        plugin.messages().send(sender, "status",
                "time", TimeFormat.human(remaining),
                "clock", TimeFormat.clock(remaining),
                "percent", Integer.toString(percent));
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("lwrestart.admin")) {
            plugin.messages().send(sender, "no-permission");
            return;
        }

        plugin.reloadPlugin();
        plugin.messages().send(sender, "reload");
    }

    private static Integer parseSeconds(String input) {
        String value = input.toLowerCase(Locale.ROOT).trim();

        if (value.matches("\\d+")) {
            long seconds = Long.parseLong(value);
            return seconds > Integer.MAX_VALUE ? null : (int) seconds;
        }

        Matcher matcher = TIME_PATTERN.matcher(value);

        if (!matcher.matches()) {
            return null;
        }

        if (matcher.group(1) == null && matcher.group(2) == null && matcher.group(3) == null) {
            return null;
        }

        long seconds = 0;

        if (matcher.group(1) != null) {
            seconds += Long.parseLong(matcher.group(1)) * 3600L;
        }

        if (matcher.group(2) != null) {
            seconds += Long.parseLong(matcher.group(2)) * 60L;
        }

        if (matcher.group(3) != null) {
            seconds += Long.parseLong(matcher.group(3));
        }

        return seconds > Integer.MAX_VALUE ? null : (int) seconds;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("300", "600", "5m", "10m", "status", "cancel", "reload").stream()
                    .filter(option -> option.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .toList();
        }

        return List.of();
    }
}
