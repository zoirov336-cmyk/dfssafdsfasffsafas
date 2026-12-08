package uz.turoncraft.newyear.managers;

import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Spawns and cleans up ArmorStand-based holograms without requiring external dependencies.
 */
public class HologramManager {

    private final TuronCraftNewYear plugin;
    private final List<ArmorStand> spawnedStands = new ArrayList<>();

    public HologramManager(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public void spawnHologram(Location baseLocation, String langListKey, Map<String, String> placeholders) {
        if (baseLocation.getWorld() == null) {
            return;
        }
        List<String> lines = plugin.getLang().getList(langListKey, placeholders);
        double offset = 0.0;
        for (int i = lines.size() - 1; i >= 0; i--) {
            Location lineLoc = baseLocation.clone().add(0, offset, 0);
            ArmorStand stand = (ArmorStand) baseLocation.getWorld().spawnEntity(lineLoc, EntityType.ARMOR_STAND);
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setCustomNameVisible(true);
            stand.setCustomName(lines.get(i));
            spawnedStands.add(stand);
            offset += 0.28;
        }
    }

    public void cleanupAll() {
        for (ArmorStand stand : spawnedStands) {
            if (stand != null && !stand.isDead()) {
                stand.remove();
            }
        }
        spawnedStands.clear();
    }
}
