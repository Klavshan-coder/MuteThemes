package mutestudio.muteThemes.data;

import mutestudio.muteThemes.MuteThemes;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class data {

    private final MuteThemes plugin;
    private final Map<UUID, String> cache = new ConcurrentHashMap<>();
    private File file;
    private YamlConfiguration config;

    public data(MuteThemes plugin) {
        this.plugin = plugin;
        initFile();
    }

    private void initFile() {
        file = new File(plugin.getDataFolder(), "userdata.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    public String getTheme(UUID uuid) {
        return cache.computeIfAbsent(uuid, id ->
                config.getString(id.toString(), plugin.getConfig().getString("settings.default-theme", "orange"))
        );
    }

    public void setTheme(UUID uuid, String themeName) {
        cache.put(uuid, themeName);
        config.set(uuid.toString(), themeName);
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveAll() {
        cache.forEach((uuid, theme) -> config.set(uuid.toString(), theme));
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}