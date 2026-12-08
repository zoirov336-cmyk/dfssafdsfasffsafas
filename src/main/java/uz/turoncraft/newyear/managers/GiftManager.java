package uz.turoncraft.newyear.managers;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Manages TuronCraft New Year gift boxes and reward distribution.
 */
public class GiftManager {

    private final TuronCraftNewYear plugin;
    private final NamespacedKey giftKey;
    private final Random random = new Random();

    public GiftManager(TuronCraftNewYear plugin) {
        this.plugin = plugin;
        this.giftKey = new NamespacedKey(plugin, "turoncraft_newyear_gift");
    }

    public ItemStack createGiftBox(int amount) {
        ItemStack gift = new ItemStack(Material.CHEST, amount);
        ItemMeta meta = gift.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.getLang().get("gift.item-name"));
            meta.setLore(plugin.getLang().getList("gift.item-lore"));
            meta.getPersistentDataContainer().set(giftKey, PersistentDataType.BYTE, (byte) 1);
            gift.setItemMeta(meta);
        }
        return gift;
    }

    public boolean isGiftItem(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) {
            return false;
        }
        return stack.getItemMeta().getPersistentDataContainer().has(giftKey, PersistentDataType.BYTE);
    }

    public void giveGiftBox(Player player, int amount) {
        if (player.getInventory().firstEmpty() == -1) {
            plugin.getLang().send(player, "error.inventory-full");
            return;
        }
        player.getInventory().addItem(createGiftBox(amount));
        plugin.getLang().send(player, "gift.received", Map.of("amount", String.valueOf(amount)));
    }

    public void openHeldGift(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!isGiftItem(held)) {
            return;
        }

        if (held.getAmount() > 1) {
            held.setAmount(held.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }

        plugin.getLang().send(player, "gift.opened");
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);

        if (plugin.getConfig().getBoolean("gifts.firework-on-open", true)) {
            Firework fw = player.getWorld().spawn(player.getLocation().add(0, 1, 0), Firework.class);
            FireworkMeta fwMeta = fw.getFireworkMeta();
            fwMeta.addEffect(FireworkEffect.builder()
                .withColor(Color.AQUA, Color.RED, Color.YELLOW)
                .with(FireworkEffect.Type.STAR)
                .trail(true)
                .build());
            fwMeta.setPower(1);
            fw.setFireworkMeta(fwMeta);
        }

        // Pick a reward from config.yml
        List<Map<?, ?>> rewards = plugin.getConfig().getMapList("gifts.rewards");
        if (!rewards.isEmpty()) {
            Map<?, ?> chosen = rewards.get(random.nextInt(rewards.size()));
            String cmd = String.valueOf(chosen.get("command")).replace("{player}", player.getName());
            String displayUz = String.valueOf(chosen.get("display-uz"));
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            plugin.getLang().send(player, "reward.notification", Map.of("reward", displayUz));
        }
    }
}
