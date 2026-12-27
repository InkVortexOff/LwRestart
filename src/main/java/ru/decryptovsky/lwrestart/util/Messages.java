package ru.decryptovsky.lwrestart.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import ru.decryptovsky.lwrestart.LwRestartPlugin;

import java.util.ArrayList;
import java.util.List;

public final class Messages {

    private final LwRestartPlugin plugin;

    public Messages(LwRestartPlugin plugin) {
        this.plugin = plugin;
    }

    private FileConfiguration config() {
        return plugin.getConfig();
    }

    public String raw(String key) {
        String value = config().getString("messages." + key);
        return value == null ? "<red>Отсутствует сообщение: " + key : value;
    }

    public Component prefix() {
        return Text.parse(raw("prefix"));
    }

    public Component component(String key, String... placeholders) {
        if (placeholders.length < 2) {
            return Text.parse(raw(key));
        }

        List<TagResolver> resolvers = new ArrayList<>();

        for (int index = 0; index + 1 < placeholders.length; index += 2) {
            resolvers.add(Placeholder.unparsed(placeholders[index], placeholders[index + 1]));
        }

        return Text.parse(raw(key), resolvers.toArray(TagResolver[]::new));
    }

    public Component message(String key, String... placeholders) {
        return prefix().append(component(key, placeholders));
    }

    public void send(CommandSender sender, String key, String... placeholders) {
        sender.sendMessage(message(key, placeholders));
    }
}
