package mutestudio.muteThemes.commands;

import mutestudio.muteThemes.MuteThemes;
import mutestudio.muteThemes.utils.utils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class commands implements CommandExecutor, TabCompleter {

    private final MuteThemes plugin;

    public commands(MuteThemes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("mutethemes.admin")) {
                sender.sendMessage(plugin.getMessage("no-permission"));
                return true;
            }
            plugin.reloadConfigs();
            sender.sendMessage(plugin.getMessage("reload-success"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getMessage("player-only"));
            return true;
        }

        if (args.length == 0) {
            String current = plugin.getData().getTheme(player.getUniqueId());
            String rawName = plugin.getConfig().getString("themes." + current + ".display-name", current);
            String themeName = utils.color(rawName);
            String msg = plugin.getMessage("theme-current").replace("%theme%", themeName);
            player.sendMessage(msg);
            player.sendMessage(plugin.getMessage("usage"));
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            player.sendMessage(plugin.getMessage("theme-list-header"));
            ConfigurationSection sec = plugin.getConfig().getConfigurationSection("themes");
            if (sec != null) {
                for (String key : sec.getKeys(false)) {
                    String rawName = sec.getString(key + ".display-name", key);
                    String name = utils.color(rawName);
                    String line = plugin.getMessage("theme-list-format")
                            .replace("%theme%", name)
                            .replace("%id%", key);
                    player.sendMessage(line);
                }
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("set") && args.length > 1) {
            String selected = args[1].toLowerCase();
            ConfigurationSection sec = plugin.getConfig().getConfigurationSection("themes");
            if (sec == null || !sec.contains(selected)) {
                player.sendMessage(plugin.getMessage("theme-not-found"));
                return true;
            }

            plugin.getData().setTheme(player.getUniqueId(), selected);
            String rawName = sec.getString(selected + ".display-name", selected);
            String themeName = utils.color(rawName);
            String msg = plugin.getMessage("theme-applied").replace("%theme%", themeName);
            player.sendMessage(msg);
            return true;
        }

        player.sendMessage(plugin.getMessage("usage"));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 1) {
            list.add("set");
            list.add("list");
            if (sender.hasPermission("mutethemes.admin")) {
                list.add("reload");
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            ConfigurationSection sec = plugin.getConfig().getConfigurationSection("themes");
            if (sec != null) {
                Set<String> keys = sec.getKeys(false);
                for (String key : keys) {
                    if (key.toLowerCase().startsWith(args[1].toLowerCase())) {
                        list.add(key);
                    }
                }
            }
        }
        return list;
    }
}