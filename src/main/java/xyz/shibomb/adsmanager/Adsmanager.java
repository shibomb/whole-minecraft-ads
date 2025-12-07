package xyz.shibomb.adsmanager;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class Adsmanager extends JavaPlugin {

    private AdManager adManager;
    private BukkitTask intervalTask;

    @Override
    public void onEnable() {
        // Save default config
        saveDefaultConfig();

        // Initialize components
        this.adManager = new AdManager(this);

        // Register events
        getServer().getPluginManager().registerEvents(new AdListener(this, adManager), this);

        // Register commands
        getCommand("adsmanager").setExecutor(new AdCommand(this));

        // Start interval task
        startIntervalTask();

        getLogger().info("Adsmanager has been enabled!");
    }

    @Override
    public void onDisable() {
        if (intervalTask != null && !intervalTask.isCancelled()) {
            intervalTask.cancel();
        }
        getLogger().info("Adsmanager has been disabled.");
    }

    public void reloadPlugin() {
        reloadConfig();
        adManager.reloadAds();
        startIntervalTask();
    }

    private void startIntervalTask() {
        if (intervalTask != null && !intervalTask.isCancelled()) {
            intervalTask.cancel();
        }

        long intervalSeconds = getConfig().getLong("triggers.interval", 300);
        if (intervalSeconds > 0) {
            long ticks = intervalSeconds * 20;
            intervalTask = getServer().getScheduler().runTaskTimer(this, () -> {
                Bukkit.getOnlinePlayers()
                        .forEach(player -> adManager.showRandomAd(player, AdManager.TriggerType.INTERVAL));
            }, ticks, ticks);
            getLogger().info("Ad interval task started (every " + intervalSeconds + " seconds).");
        }
    }

    public AdManager getAdManager() {
        return adManager;
    }
}
