package uz.turoncraft.newyear.managers;

import org.bukkit.entity.Player;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks holiday quest completions and Magical Snowflake tokens per player.
 */
public class QuestManager {

    private final TuronCraftNewYear plugin;
    private final Map<UUID, Integer> completedQuests = new HashMap<>();
    private final Map<UUID, Integer> snowflakeTokens = new HashMap<>();

    public QuestManager(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public int getCompletedCount(Player player) {
        return completedQuests.getOrDefault(player.getUniqueId(), 0);
    }

    public int getTotalQuests() {
        return 4;
    }

    public int getSnowflakeTokens(Player player) {
        return snowflakeTokens.getOrDefault(player.getUniqueId(), 0);
    }

    public void addSnowflakeTokens(Player player, int amount) {
        snowflakeTokens.merge(player.getUniqueId(), amount, Integer::sum);
    }

    public void markQuestCompleted(Player player, String questLangKey) {
        completedQuests.merge(player.getUniqueId(), 1, Integer::sum);
        String questName = plugin.getLang().get(questLangKey);
        plugin.getLang().send(player, "quest.completed", Map.of("quest", questName));
        addSnowflakeTokens(player, 10);
    }
}
