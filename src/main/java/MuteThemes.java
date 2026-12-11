package mutestudio.muteThemes;

import mutestudio.muteThemes.commands.commands;
import mutestudio.muteThemes.data.data;
import mutestudio.muteThemes.hook.hook;
import mutestudio.muteThemes.utils.utils;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class MuteThemes extends JavaPlugin {

    private static MuteThemes instance;
    private data data;
    private FileConfiguration messagesConfig;

    @Override
    public void onEnable() {
        instance = this;

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        saveDefaultConfig();
        loadMessages();

        this.data = new data(this);

        commands cmdHandler = new commands(this);
        if (getCommand("mutethemes") != null) {
            getCommand("mutethemes").setExecutor(cmdHandler);
            getCommand("mutethemes").setTabCompleter(cmdHandler);
        }

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new hook(this).register();
        }

        ConsoleCommandSender console = this.getServer().getConsoleSender();
        console.sendMessage(this.color("&#FF5555╔═════════════════════════════════════════════════════╗"));
        console.sendMessage(this.color("&#FF5555║  &fПлагин &cMuteThemes &fуспешно запущен!"));
        console.sendMessage(this.color("&#FF5555║  &fАвтор: &#FF5555Klavshan"));
        console.sendMessage(this.color("&#FF5555╚═════════════════════════════════════════════════════╝"));
    }

    public String color(String text) {
        return utils.color(text);
    }

    public String getMessage(String path) {
        String msg = messagesConfig.getString(path, "");
        String prefix = messagesConfig.getString("prefix", "");
        return utils.color(msg.replace("%prefix%", prefix));
    }

    @Override
    public void onDisable() {
        if (data != null) {
            data.saveAll();
        }
    }

    public void reloadConfigs() {
        reloadConfig();
        loadMessages();
    }

    private void loadMessages() {
        File file = new File(getDataFolder(), "messages.yml");
        if (!file.exists()) {
            if (getResource("messages.yml") != null) {
                saveResource("messages.yml", false);
            } else {
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        messagesConfig = YamlConfiguration.loadConfiguration(file);
    }

    public static MuteThemes getInstance() { return instance; }
    public data getData() { return data; }
    public FileConfiguration getMessagesConfig() { return messagesConfig; }
}