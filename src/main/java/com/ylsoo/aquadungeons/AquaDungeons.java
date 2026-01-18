package com.ylsoo.aquadungeons;

import com.ylsoo.aquadungeons.commands.DungeonCommand;
import com.ylsoo.aquadungeons.commands.DungeonTabCompleter;
import com.ylsoo.aquadungeons.combat.CombatManager;
import com.ylsoo.aquadungeons.features.*;
import com.ylsoo.aquadungeons.listeners.DungeonListener;
import com.ylsoo.aquadungeons.listeners.FeatureListener;
import com.ylsoo.aquadungeons.listeners.PlayerListener;
import com.ylsoo.aquadungeons.listeners.PuzzleListener;
import com.ylsoo.aquadungeons.manager.*;
import com.ylsoo.aquadungeons.progression.ProgressionManager;
import com.ylsoo.aquadungeons.puzzle.PuzzleManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * AquaDungeons - A premium dungeon adventure plugin by Ylsoo
 * Features procedural dungeon generation, party system, puzzles,
 * mob combat, boss fights, and treasure hunting.
 */
public class AquaDungeons extends JavaPlugin {

    private static AquaDungeons instance;

    private DungeonManager dungeonManager;
    private PartyManager partyManager;
    private KitManager kitManager;
    private ScoreboardManager scoreboardManager;
    private StatsManager statsManager;
    private WorldManager worldManager;
    private LootManager lootManager;

    // Feature managers
    private DungeonEventsManager eventsManager;
    private SecretRoomManager secretRoomManager;
    private PowerUpManager powerUpManager;
    private TrapManager trapManager;

    // Premium managers
    private ProgressionManager progressionManager;
    private CombatManager combatManager;
    private PuzzleManager advancedPuzzleManager;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize managers
        initializeManagers();

        // Register commands
        registerCommands();

        // Register listeners
        registerListeners();

        getLogger().info("========================================");
        getLogger().info("  AquaDungeons v" + getDescription().getVersion());
        getLogger().info("  A premium plugin by Ylsoo");
        getLogger().info("  Successfully enabled!");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
        // Cleanup all active dungeons
        if (dungeonManager != null) {
            dungeonManager.cleanupAllDungeons();
        }

        // Save stats
        if (statsManager != null) {
            statsManager.saveAllStats();
        }

        // Save progression data
        if (progressionManager != null) {
            progressionManager.saveData();
        }

        getLogger().info("AquaDungeons has been disabled!");
    }

    private void initializeManagers() {
        this.statsManager = new StatsManager(this);
        this.kitManager = new KitManager(this);
        this.lootManager = new LootManager(this);
        this.worldManager = new WorldManager(this);
        this.partyManager = new PartyManager(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.dungeonManager = new DungeonManager(this);

        // Initialize feature managers
        this.eventsManager = new DungeonEventsManager(this);
        this.secretRoomManager = new SecretRoomManager(this);
        this.powerUpManager = new PowerUpManager(this);
        this.trapManager = new TrapManager(this);

        // Initialize premium managers
        this.progressionManager = new ProgressionManager(this);
        this.combatManager = new CombatManager(this);
        this.advancedPuzzleManager = new PuzzleManager(this);
    }

    private void registerCommands() {
        DungeonCommand dungeonCommand = new DungeonCommand(this);
        getCommand("dungeon").setExecutor(dungeonCommand);
        getCommand("dungeon").setTabCompleter(new DungeonTabCompleter(this));
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new DungeonListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new PuzzleListener(this), this);
        getServer().getPluginManager().registerEvents(new FeatureListener(this), this);
    }

    public static AquaDungeons getInstance() {
        return instance;
    }

    public DungeonManager getDungeonManager() {
        return dungeonManager;
    }

    public PartyManager getPartyManager() {
        return partyManager;
    }

    public KitManager getKitManager() {
        return kitManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public WorldManager getWorldManager() {
        return worldManager;
    }

    public LootManager getLootManager() {
        return lootManager;
    }

    public DungeonEventsManager getEventsManager() {
        return eventsManager;
    }

    public SecretRoomManager getSecretRoomManager() {
        return secretRoomManager;
    }

    public PowerUpManager getPowerUpManager() {
        return powerUpManager;
    }

    public TrapManager getTrapManager() {
        return trapManager;
    }

    public ProgressionManager getProgressionManager() {
        return progressionManager;
    }

    public CombatManager getCombatManager() {
        return combatManager;
    }

    public PuzzleManager getAdvancedPuzzleManager() {
        return advancedPuzzleManager;
    }

    public String getMessage(String path) {
        String prefix = getConfig().getString("messages.prefix", "&6&lAquaDungeons &8» &7");
        String message = getConfig().getString("messages." + path, "&cMessage not found: " + path);
        return colorize(prefix + message);
    }

    public String getMessageRaw(String path) {
        return colorize(getConfig().getString("messages." + path, "&cMessage not found: " + path));
    }

    public static String colorize(String message) {
        if (message == null)
            return "";
        return message.replace("&", "§");
    }
}
