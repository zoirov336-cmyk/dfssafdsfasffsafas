package uz.turoncraft.newyear.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.List;
import java.util.Map;

/**
 * Builds and manages all TuronCraft New Year chest GUIs.
 */
public class MenuGUI implements Listener {

    private final TuronCraftNewYear plugin;

    public MenuGUI(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public void openMainMenu(Player player) {
        String title = plugin.getLang().get("gui.main-title");
        Inventory inv = Bukkit.createInventory(null, 27, title);

        ItemStack glass = createSimpleItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, glass);
        }

        String timeLeft = plugin.getCountdownTask().getFormattedRemaining();
        int completedQuests = plugin.getQuestManager().getCompletedCount(player);
        int totalQuests = plugin.getQuestManager().getTotalQuests();
        int tokens = plugin.getQuestManager().getSnowflakeTokens(player);

        inv.setItem(10, createSimpleItem(
            Material.PLAYER_HEAD,
            plugin.getLang().get("gui.item-santa-name"),
            plugin.getLang().getList("gui.item-santa-lore")
        ));

        inv.setItem(12, createSimpleItem(
            Material.WRITABLE_BOOK,
            plugin.getLang().get("gui.item-quests-name"),
            plugin.getLang().getList("gui.item-quests-lore", Map.of(
                "completed", String.valueOf(completedQuests),
                "total", String.valueOf(totalQuests)
            ))
        ));

        inv.setItem(14, createSimpleItem(
            Material.CHEST,
            plugin.getLang().get("gui.item-shop-name"),
            plugin.getLang().getList("gui.item-shop-lore", Map.of(
                "tokens", String.valueOf(tokens)
            ))
        ));

        inv.setItem(16, createSimpleItem(
            Material.NETHERITE_SWORD,
            plugin.getLang().get("gui.item-boss-name"),
            plugin.getLang().getList("gui.item-boss-lore", Map.of(
                "time", timeLeft
            ))
        ));

        inv.setItem(4, createSimpleItem(
            Material.CLOCK,
            plugin.getLang().get("gui.item-countdown-name"),
            plugin.getLang().getList("gui.item-countdown-lore", Map.of(
                "time", timeLeft
            ))
        ));

        inv.setItem(22, createSimpleItem(
            Material.BARRIER,
            plugin.getLang().get("gui.close-button"),
            List.of()
        ));

        player.openInventory(inv);
    }

    public void openQuestsMenu(Player player) {
        String title = plugin.getLang().get("gui.quests-title");
        Inventory inv = Bukkit.createInventory(null, 27, title);

        inv.setItem(10, createSimpleItem(
            Material.SNOWBALL,
            plugin.getLang().get("quest.snowflakes.name"),
            List.of(plugin.getLang().get("quest.snowflakes.desc"))
        ));
        inv.setItem(12, createSimpleItem(
            Material.CARVED_PUMPKIN,
            plugin.getLang().get("quest.snowman.name"),
            List.of(plugin.getLang().get("quest.snowman.desc"))
        ));
        inv.setItem(14, createSimpleItem(
            Material.ICE,
            plugin.getLang().get("quest.boss.name"),
            List.of(plugin.getLang().get("quest.boss.desc"))
        ));
        inv.setItem(16, createSimpleItem(
            Material.ENDER_CHEST,
            plugin.getLang().get("quest.gifts.name"),
            List.of(plugin.getLang().get("quest.gifts.desc"))
        ));
        inv.setItem(22, createSimpleItem(
            Material.ARROW,
            plugin.getLang().get("gui.back-button"),
            List.of()
        ));

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        String viewTitle = event.getView().getTitle();
        String mainTitle = plugin.getLang().get("gui.main-title");
        String questsTitle = plugin.getLang().get("gui.quests-title");

        if (viewTitle.equals(mainTitle)) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot == 10) {
                player.closeInventory();
                plugin.getSantaNPC().interact(player);
            } else if (slot == 12) {
                openQuestsMenu(player);
            } else if (slot == 22) {
                player.closeInventory();
            }
        } else if (viewTitle.equals(questsTitle)) {
            event.setCancelled(true);
            if (event.getRawSlot() == 22) {
                openMainMenu(player);
            }
        }
    }

    private ItemStack createSimpleItem(Material mat, String name, List<String> lore) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (!lore.isEmpty()) {
                meta.setLore(lore);
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
