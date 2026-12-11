package mutestudio.muteThemes.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import mutestudio.muteThemes.MuteThemes;
import mutestudio.muteThemes.utils.utils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class hook extends PlaceholderExpansion {

    private final MuteThemes plugin;

    public hook(MuteThemes plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "mutethemes";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Klavshan";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";

        String currentTheme = plugin.getData().getTheme(player.getUniqueId());
        FileConfiguration config = plugin.getConfig();

        if (!config.contains("themes." + currentTheme)) {
            currentTheme = config.getString("settings.default-theme", "orange");
        }

        String basePath = "themes." + currentTheme;

        if (params.equalsIgnoreCase("theme") || params.equalsIgnoreCase("id")) {
            return currentTheme;
        }

        if (params.equalsIgnoreCase("display_name") || params.equalsIgnoreCase("name")) {
            return utils.color(config.getString(basePath + ".display-name", currentTheme));
        }

        String val = config.getString(basePath + ".colors." + params);
        if (val != null) {
            if (val.contains("&") || val.contains("&#") || val.contains("§")) {
                return utils.color(val);
            }
            return val;
        }

        return null;
    }
}