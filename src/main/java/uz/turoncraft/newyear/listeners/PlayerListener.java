package uz.turoncraft.newyear.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.Map;

/**
 * Handles player connection announcements and gift item interactions.
 */
public class PlayerListener implements Listener {

    private final TuronCraftNewYear plugin;

    public PlayerListener(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Map<String, String> vars = Map.of("player", player.getName());

        event.setJoinMessage(plugin.getLang().get("join.broadcast", vars));
        plugin.getLang().send(player, "join.message", vars);

        player.sendTitle(
            plugin.getLang().get("join.title", vars),
            plugin.getLang().get("join.subtitle", vars),
            10, 60, 15
        );

        plugin.getCountdownTask().attachPlayer(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        event.setQuitMessage(plugin.getLang().get("leave.broadcast", Map.of("player", player.getName())));
        plugin.getCountdownTask().detachPlayer(player);
    }

    @EventHandler
    public void onGiftInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getItem() != null && plugin.getGiftManager().isGiftItem(event.getItem())) {
            event.setCancelled(true);
            plugin.getGiftManager().openHeldGift(event.getPlayer());
        }
    }
}
