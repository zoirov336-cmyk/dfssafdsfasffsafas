package uz.turoncraft.newyear.managers;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages Santa Claus (Qorbobo) NPC dialogues and daily gift cooldowns.
 */
public class SantaNPC implements Listener {

    private final TuronCraftNewYear plugin;
    private final Map<UUID, Long> lastClaimed = new HashMap<>();

    public SantaNPC(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public void interact(Player player) {
        plugin.getLang().send(player, "santa.greeting");
        for (String line : plugin.getLang().getList("santa.dialogue-lines")) {
            player.sendMessage(line);
        }

        long cooldownMs = plugin.getConfig().getLong("santa.daily-cooldown-hours", 24L) * 3600L * 1000L;
        long now = System.currentTimeMillis();
        long previous = lastClaimed.getOrDefault(player.getUniqueId(), 0L);

        if (now - previous < cooldownMs) {
            plugin.getLang().send(player, "santa.already-claimed");
            return;
        }

        lastClaimed.put(player.getUniqueId(), now);
        plugin.getGiftManager().giveGiftBox(player, 1);
        plugin.getLang().send(player, "santa.gift-given", Map.of("player", player.getName()));
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        Entity clicked = event.getRightClicked();
        if (clicked.getCustomName() != null && clicked.getCustomName().contains("QORBOBO")) {
            event.setCancelled(true);
            interact(event.getPlayer());
        }
    }
}
