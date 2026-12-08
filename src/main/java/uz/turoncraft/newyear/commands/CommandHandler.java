package uz.turoncraft.newyear.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import uz.turoncraft.newyear.TuronCraftNewYear;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Unified command router for TuronCraft New Year commands.
 */
public class CommandHandler implements CommandExecutor, TabCompleter {

    private final TuronCraftNewYear plugin;

    public CommandHandler(TuronCraftNewYear plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase();

        switch (name) {
            case "yangiyil":
                if (args.length > 0 && args[0].equalsIgnoreCase("yordam")) {
                    for (String line : plugin.getLang().getList("help.lines")) {
                        sender.sendMessage(line);
                    }
                    return true;
                }
                if (!(sender instanceof Player player)) {
                    plugin.getLang().send(sender, "error.player-only");
                    return true;
                }
                plugin.getMenuGUI().openMainMenu(player);
                return true;

            case "qorbobo":
                if (!(sender instanceof Player player)) {
                    plugin.getLang().send(sender, "error.player-only");
                    return true;
                }
                plugin.getSantaNPC().interact(player);
                return true;

            case "sovga":
                if (!(sender instanceof Player player)) {
                    plugin.getLang().send(sender, "error.player-only");
                    return true;
                }
                plugin.getGiftManager().openHeldGift(player);
                return true;

            case "vazifalar":
                if (!(sender instanceof Player player)) {
                    plugin.getLang().send(sender, "error.player-only");
                    return true;
                }
                plugin.getMenuGUI().openQuestsMenu(player);
                return true;

            case "yytadbir":
                if (!sender.hasPermission("turoncraft.newyear.admin")) {
                    plugin.getLang().send(sender, "error.no-permission");
                    return true;
                }
                return handleAdminCommand(sender, args);

            default:
                return false;
        }
    }

    private boolean handleAdminCommand(CommandSender sender, String[] args) {
        if (args.length == 0) {
            for (String line : plugin.getLang().getList("help.lines")) {
                sender.sendMessage(line);
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "boshlash":
                plugin.setEventActive(true);
                Bukkit.broadcastMessage(plugin.getLang().get("event.started"));
                return true;

            case "tugatish":
                plugin.setEventActive(false);
                Bukkit.broadcastMessage(plugin.getLang().get("event.ended"));
                return true;

            case "qor":
                boolean enabled = plugin.getSnowEventTask().toggle();
                String stateText = plugin.getLang().get(enabled ? "command.state-enabled" : "command.state-disabled");
                plugin.getLang().send(sender, "command.snow-toggled", Map.of("state", stateText));
                Bukkit.broadcastMessage(plugin.getLang().get(enabled ? "snow.started" : "snow.stopped"));
                return true;

            case "boss":
                if (sender instanceof Player player) {
                    plugin.getNewYearBoss().spawnBoss(player.getLocation());
                } else {
                    plugin.getNewYearBoss().spawnDefaultBoss();
                }
                return true;

            case "sovga":
                if (args.length < 2) {
                    plugin.getLang().send(sender, "error.unknown-command");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    plugin.getLang().send(sender, "error.player-not-found", Map.of("player", args[1]));
                    return true;
                }
                plugin.getGiftManager().giveGiftBox(target, 1);
                return true;

            case "qaytayuklash":
                plugin.reloadPlugin();
                plugin.getLang().send(sender, "command.reload");
                return true;

            default:
                plugin.getLang().send(sender, "error.unknown-command");
                return true;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("yangiyil") && args.length == 1) {
            return Arrays.asList("menyu", "yordam");
        }
        if (command.getName().equalsIgnoreCase("yytadbir") && sender.hasPermission("turoncraft.newyear.admin")) {
            if (args.length == 1) {
                return Arrays.asList("boshlash", "tugatish", "qor", "boss", "sovga", "qaytayuklash")
                    .stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("sovga")) {
                return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }
}
