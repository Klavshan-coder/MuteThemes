package mutestudio.muteThemes.gui;

import mutestudio.muteThemes.MuteThemes;
import mutestudio.muteThemes.utils.utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class gui implements Listener {

    private static final NamespacedKey KEY_THEME = new NamespacedKey("mutethemes", "theme");

    public static void open(Player player) {
        FileConfiguration config = MuteThemes.getInstance().getConfig();
        String currentTheme = MuteThemes.getInstance().getData().getTheme(player.getUniqueId());

        String title = config.getString("settings.gui-title", "&#FF6600Выбор темы оформления");
        Inventory inv = Bukkit.createInventory(null, 36, utils.color(title));

        ConfigurationSection section = config.getConfigurationSection("themes");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                String matName = section.getString(key + ".item", "WHITE_WOOL");
                Material mat = Material.matchMaterial(matName);
                if (mat == null) mat = Material.WHITE_WOOL;

                ItemStack item = new ItemStack(mat);
                ItemMeta meta = item.getItemMeta();

                meta.setDisplayName(utils.color(section.getString(key + ".name", key)));

                boolean isSelected = key.equalsIgnoreCase(currentTheme);
                List<String> rawLore = isSelected
                        ? section.getStringList(key + ".lore-selected")
                        : section.getStringList(key + ".lore-unselected");

                List<String> lore = new ArrayList<>();
                for (String line : rawLore) {
                    lore.add(utils.color("&f" + line));
                }
                meta.setLore(lore);

                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
                meta.getPersistentDataContainer().set(KEY_THEME, PersistentDataType.STRING, key);
                item.setItemMeta(meta);

                int slot = section.getInt(key + ".slot", -1);
                if (slot >= 0 && slot < inv.getSize()) {
                    inv.setItem(slot, item);
                }
            }
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        FileConfiguration config = MuteThemes.getInstance().getConfig();
        String title = utils.color(config.getString("settings.gui-title", "&#FF6600Выбор темы оформления"));

        if (!event.getView().getTitle().equals(title)) return;
        event.setCancelled(true);

        if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) return;

        ItemMeta meta = event.getCurrentItem().getItemMeta();
        if (meta.getPersistentDataContainer().has(KEY_THEME, PersistentDataType.STRING)) {
            String theme = meta.getPersistentDataContainer().get(KEY_THEME, PersistentDataType.STRING);
            Player player = (Player) event.getWhoClicked();

            MuteThemes.getInstance().getData().setTheme(player.getUniqueId(), theme);

            String msg = MuteThemes.getInstance().getMessagesConfig().getString("theme-selected", "&aТема изменена: %theme%")
                    .replace("%theme%", config.getString("themes." + theme + ".name", theme));
            player.sendMessage(utils.color(msg));

            open(player);
        }
    }
}