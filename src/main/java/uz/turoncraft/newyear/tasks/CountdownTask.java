package uz.turoncraft.newyear.tasks;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

/**
 * Updates the Uzbek New Year countdown across BossBar, ActionBar, and Chat broadcasts.
 */
public class CountdownTask {

    private final TuronCraftNewYear plugin;
    private BukkitTask task;
    private BossBar bossBar;
    private boolean celebrated = false;

    public CountdownTask(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (plugin.getConfig().getBoolean("countdown.show-bossbar", true)) {
            bossBar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
            for (Player player : Bukkit.getOnlinePlayers()) {
                bossBar.addPlayer(player);
            }
        }

        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    private void tick() {
        long secondsRemaining = getSecondsRemaining();
        String formatted = formatUzbekDuration(secondsRemaining);

        if (secondsRemaining <= 0 && !celebrated) {
            celebrated = true;
            Bukkit.broadcastMessage(plugin.getLang().get("countdown.midnight-broadcast"));
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendTitle(
                    plugin.getLang().get("countdown.midnight-title"),
                    plugin.getLang().get("countdown.midnight-subtitle"),
                    10, 100, 20
                );
                plugin.getGiftManager().giveGiftBox(player, 1);
            }
            return;
        }

        if (bossBar != null) {
            bossBar.setTitle(plugin.getLang().get("countdown.bossbar", Map.of("time", formatted)));
        }

        if (plugin.getConfig().getBoolean("countdown.show-actionbar", true)) {
            String actionText = plugin.getLang().get("countdown.actionbar", Map.of("time", formatted));
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(actionText));
            }
        }

        List<Integer> milestones = plugin.getConfig().getIntegerList("countdown.broadcast-intervals-seconds");
        if (milestones.contains((int) secondsRemaining)) {
            Bukkit.broadcastMessage(plugin.getLang().get("countdown.chat", Map.of("time", formatted)));
        }
    }

    public long getSecondsRemaining() {
        String iso = plugin.getConfig().getString("countdown.target-datetime", "2027-01-01T00:00:00+05:00");
        ZonedDateTime target = ZonedDateTime.parse(iso);
        long diff = Duration.between(ZonedDateTime.now(), target).getSeconds();
        return Math.max(0L, diff);
    }

    public String getFormattedRemaining() {
        return formatUzbekDuration(getSecondsRemaining());
    }

    private String formatUzbekDuration(long totalSeconds) {
        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        String dLabel = plugin.getLang().get("time.days");
        String hLabel = plugin.getLang().get("time.hours");
        String mLabel = plugin.getLang().get("time.minutes");
        String sLabel = plugin.getLang().get("time.seconds");

        if (days > 0) {
            return String.format("%d %s %d %s %d %s", days, dLabel, hours, hLabel, minutes, mLabel);
        }
        return String.format("%02d %s %02d %s %02d %s", hours, hLabel, minutes, mLabel, seconds, sLabel);
    }

    public void attachPlayer(Player player) {
        if (bossBar != null) {
            bossBar.addPlayer(player);
        }
    }

    public void detachPlayer(Player player) {
        if (bossBar != null) {
            bossBar.removePlayer(player);
        }
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        if (bossBar != null) {
            bossBar.removeAll();
            bossBar = null;
        }
    }
}
