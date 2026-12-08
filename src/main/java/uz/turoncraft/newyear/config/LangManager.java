package uz.turoncraft.newyear.config;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Loads and formats all player-facing Uzbek (Latin) messages from lang.yml.
 */
public class LangManager {

    private final TuronCraftNewYear plugin;
    private File langFile;
    private FileConfiguration langConfig;

    public LangManager(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    public void load() {
        langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }
        langConfig = YamlConfiguration.loadConfiguration(langFile);

        // Merge missing keys from embedded default lang.yml (uz_latn)
        InputStream defaultStream = plugin.getResource("lang.yml");
        if (defaultStream != null) {
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(
                new InputStreamReader(defaultStream, StandardCharsets.UTF_8)
            );
            langConfig.setDefaults(defaultConfig);
        }
    }

    public String get(String key) {
        String raw = langConfig.getString(key);
        if (raw == null) {
            // Uzbek fallback if key is manually deleted from file
            return color("&c[Xabar topilmadi: " + key + "]");
        }
        return color(raw);
    }

    public String get(String key, Map<String, String> placeholders) {
        String message = get(key);
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return message;
    }

    public List<String> getList(String key) {
        List<String> list = langConfig.getStringList(key);
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::color).collect(Collectors.toList());
    }

    public List<String> getList(String key, Map<String, String> placeholders) {
        return getList(key).stream().map(line -> {
            String formatted = line;
            if (placeholders != null) {
                for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                    formatted = formatted.replace("{" + entry.getKey() + "}", entry.getValue());
                }
            }
            return formatted;
        }).collect(Collectors.toList());
    }

    public void send(CommandSender target, String key) {
        target.sendMessage(get(key));
    }

    public void send(CommandSender target, String key, Map<String, String> placeholders) {
        target.sendMessage(get(key, placeholders));
    }

    public String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text.replace('§', '&'));
    }
}
