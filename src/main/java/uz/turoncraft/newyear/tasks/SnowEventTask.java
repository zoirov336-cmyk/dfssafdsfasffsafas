package uz.turoncraft.newyear.tasks;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.Random;

/**
 * Spawns gentle winter snowflake particles around online players when snow mode is active.
 */
public class SnowEventTask {

    private final TuronCraftNewYear plugin;
    private final Random random = new Random();
    private BukkitTask task;
    private boolean running = false;

    public SnowEventTask(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        int interval = plugin.getConfig().getInt("snowfall.tick-interval", 4);
        int radius = plugin.getConfig().getInt("snowfall.particle-radius", 20);
        int count = plugin.getConfig().getInt("snowfall.particles-per-tick", 36);

        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                Location base = player.getLocation();
                for (int i = 0; i < count; i++) {
                    double dx = (random.nextDouble() * 2 - 1) * radius;
                    double dy = random.nextDouble() * 10 + 1;
                    double dz = (random.nextDouble() * 2 - 1) * radius;
                    player.spawnParticle(
                        Particle.SNOWFLAKE,
                        base.getX() + dx,
                        base.getY() + dy,
                        base.getZ() + dz,
                        1, 0, -0.05, 0, 0.01
                    );
                }
            }
        }, 20L, interval);
    }

    public void stop() {
        running = false;
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public boolean toggle() {
        if (running) {
            stop();
            return false;
        } else {
            start();
            return true;
        }
    }

    public boolean isRunning() {
        return running;
    }
}
