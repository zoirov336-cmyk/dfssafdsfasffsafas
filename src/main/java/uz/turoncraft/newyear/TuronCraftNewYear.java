package uz.turoncraft.newyear;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import uz.turoncraft.newyear.boss.NewYearBoss;
import uz.turoncraft.newyear.commands.CommandHandler;
import uz.turoncraft.newyear.config.LangManager;
import uz.turoncraft.newyear.gui.MenuGUI;
import uz.turoncraft.newyear.listeners.PlayerListener;
import uz.turoncraft.newyear.managers.GiftManager;
import uz.turoncraft.newyear.managers.HologramManager;
import uz.turoncraft.newyear.managers.QuestManager;
import uz.turoncraft.newyear.managers.SantaNPC;
import uz.turoncraft.newyear.tasks.CountdownTask;
import uz.turoncraft.newyear.tasks.SnowEventTask;

/**
 * Main entrypoint for the TuronCraft New Year plugin.
 * All player-facing messages are resolved strictly through LangManager (lang.yml, Uzbek Latin).
 */
public final class TuronCraftNewYear extends JavaPlugin {

    private static TuronCraftNewYear instance;

    private LangManager langManager;
    private GiftManager giftManager;
    private QuestManager questManager;
    private SantaNPC santaNPC;
    private HologramManager hologramManager;
    private NewYearBoss newYearBoss;
    private MenuGUI menuGUI;
    private SnowEventTask snowEventTask;
    private CountdownTask countdownTask;

    private boolean eventActive = false;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        this.langManager = new LangManager(this);
        this.langManager.load();

        this.giftManager = new GiftManager(this);
        this.questManager = new QuestManager(this);
        this.santaNPC = new SantaNPC(this);
        this.hologramManager = new HologramManager(this);
        this.newYearBoss = new NewYearBoss(this);
        this.menuGUI = new MenuGUI(this);

        // Register listeners
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        Bukkit.getPluginManager().registerEvents(this.menuGUI, this);
        Bukkit.getPluginManager().registerEvents(this.newYearBoss, this);
        Bukkit.getPluginManager().registerEvents(this.santaNPC, this);

        // Register commands
        CommandHandler handler = new CommandHandler(this);
        String[] commands = {"yangiyil", "qorbobo", "sovga", "vazifalar", "yytadbir"};
        for (String cmdName : commands) {
            PluginCommand cmd = getCommand(cmdName);
            if (cmd != null) {
                cmd.setExecutor(handler);
                cmd.setTabCompleter(handler);
            }
        }

        // Start background snow and countdown tasks
        this.snowEventTask = new SnowEventTask(this);
        if (getConfig().getBoolean("snowfall.enabled-by-default", true)) {
            this.snowEventTask.start();
        }

        this.countdownTask = new CountdownTask(this);
        if (getConfig().getBoolean("countdown.enabled", true)) {
            this.countdownTask.start();
        }

        getLogger().info("TuronCraft New Year plugin enabled (Default lang: uz_latn).");
    }

    @Override
    public void onDisable() {
        if (snowEventTask != null) {
            snowEventTask.stop();
        }
        if (countdownTask != null) {
            countdownTask.stop();
        }
        if (hologramManager != null) {
            hologramManager.cleanupAll();
        }
        if (newYearBoss != null) {
            newYearBoss.despawnActiveBoss();
        }
        getLogger().info("TuronCraft New Year plugin disabled.");
    }

    public void reloadPlugin() {
        reloadConfig();
        langManager.load();
    }

    public static TuronCraftNewYear getInstance() {
        return instance;
    }

    public LangManager getLang() {
        return langManager;
    }

    public GiftManager getGiftManager() {
        return giftManager;
    }

    public QuestManager getQuestManager() {
        return questManager;
    }

    public SantaNPC getSantaNPC() {
        return santaNPC;
    }

    public HologramManager getHologramManager() {
        return hologramManager;
    }

    public NewYearBoss getNewYearBoss() {
        return newYearBoss;
    }

    public MenuGUI getMenuGUI() {
        return menuGUI;
    }

    public SnowEventTask getSnowEventTask() {
        return snowEventTask;
    }

    public CountdownTask getCountdownTask() {
        return countdownTask;
    }

    public boolean isEventActive() {
        return eventActive;
    }

    public void setEventActive(boolean eventActive) {
        this.eventActive = eventActive;
    }
}
