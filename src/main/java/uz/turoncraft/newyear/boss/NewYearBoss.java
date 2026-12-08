package uz.turoncraft.newyear.boss;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Stray;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.Map;

/**
 * Custom New Year Ice Boss ("Qor Shahzodasi") with dynamic Uzbek BossBar.
 */
public class NewYearBoss implements Listener {

    private final TuronCraftNewYear plugin;
    private Stray activeBoss;
    private BossBar bossBar;

    public NewYearBoss(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public void spawnDefaultBoss() {
        String worldName = plugin.getConfig().getString("boss.arena-location.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return;
        }
        Location loc = new Location(
            world,
            plugin.getConfig().getDouble("boss.arena-location.x", 45.5),
            plugin.getConfig().getDouble("boss.arena-location.y", 65.0),
            plugin.getConfig().getDouble("boss.arena-location.z", -30.5)
        );
        spawnBoss(loc);
    }

    public void spawnBoss(Location location) {
        despawnActiveBoss();
        if (location.getWorld() == null) {
            return;
        }

        double maxHp = plugin.getConfig().getDouble("boss.max-health", 500.0);
        String bossName = plugin.getLang().get("boss.prince-name");

        activeBoss = (Stray) location.getWorld().spawnEntity(location, EntityType.STRAY);
        activeBoss.setCustomName(bossName);
        activeBoss.setCustomNameVisible(true);
        if (activeBoss.getAttribute(Attribute.GENERIC_MAX_HEALTH) != null) {
            activeBoss.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHp);
        }
        activeBoss.setHealth(maxHp);

        bossBar = Bukkit.createBossBar(
            plugin.getLang().get("boss.bossbar", Map.of(
                "boss", bossName,
                "hp", String.valueOf((int) maxHp),
                "max_hp", String.valueOf((int) maxHp)
            )),
            BarColor.BLUE,
            BarStyle.SEGMENTED_10
        );
        for (Player player : Bukkit.getOnlinePlayers()) {
            bossBar.addPlayer(player);
        }

        Bukkit.broadcastMessage(plugin.getLang().get("boss.spawn-broadcast", Map.of("boss", bossName)));
    }

    @EventHandler
    public void onBossDamage(EntityDamageByEntityEvent event) {
        if (activeBoss != null && event.getEntity().equals(activeBoss) && bossBar != null) {
            double maxHp = activeBoss.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            double remaining = Math.max(0.0, activeBoss.getHealth() - event.getFinalDamage());
            bossBar.setProgress(Math.max(0.0, Math.min(1.0, remaining / maxHp)));
            bossBar.setTitle(plugin.getLang().get("boss.bossbar", Map.of(
                "boss", plugin.getLang().get("boss.prince-name"),
                "hp", String.valueOf((int) remaining),
                "max_hp", String.valueOf((int) maxHp)
            )));
        }
    }

    @EventHandler
    public void onBossDeath(EntityDeathEvent event) {
        if (activeBoss != null && event.getEntity().equals(activeBoss)) {
            Player killer = activeBoss.getKiller();
            String killerName = killer != null ? killer.getName() : "TuronCraft Qahramoni";
            Bukkit.broadcastMessage(plugin.getLang().get("boss.defeat-broadcast", Map.of(
                "boss", plugin.getLang().get("boss.prince-name"),
                "player", killerName
            )));
            if (killer != null) {
                plugin.getGiftManager().giveGiftBox(killer, 2);
            }
            despawnActiveBoss();
        }
    }

    public void despawnActiveBoss() {
        if (activeBoss != null && !activeBoss.isDead()) {
            activeBoss.remove();
        }
        activeBoss = null;
        if (bossBar != null) {
            bossBar.removeAll();
            bossBar = null;
        }
    }
}
