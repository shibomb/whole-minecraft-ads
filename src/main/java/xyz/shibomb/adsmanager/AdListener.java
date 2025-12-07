package xyz.shibomb.adsmanager;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class AdListener implements Listener {

    private final JavaPlugin plugin;
    private final AdManager adManager;

    public AdListener(JavaPlugin plugin, AdManager adManager) {
        this.plugin = plugin;
        this.adManager = adManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (plugin.getConfig().getBoolean("triggers.login")) {
            // Delay slightly to ensure client is ready to receive (especially for Titles)
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                adManager.showRandomAd(event.getPlayer(), AdManager.TriggerType.LOGIN);
                // Fire SUB trigger
                adManager.showRandomAd(event.getPlayer(), AdManager.TriggerType.LOGIN_SUB);
            }, 40L); // 2 seconds delay
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBedEnter(PlayerBedEnterEvent event) {
        if (event.getBedEnterResult() == PlayerBedEnterEvent.BedEnterResult.OK) {
            if (plugin.getConfig().getBoolean("triggers.bed_enter", true)) {
                adManager.showRandomAd(event.getPlayer(), AdManager.TriggerType.BED_ENTER);
            }
        }
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        if (plugin.getConfig().getBoolean("triggers.world_change", true)) {
            // Delay slightly
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                adManager.showRandomAd(event.getPlayer(), AdManager.TriggerType.WORLD_CHANGE);
                // Fire SUB trigger
                adManager.showRandomAd(event.getPlayer(), AdManager.TriggerType.WORLD_CHANGE_SUB);
            }, 20L);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (plugin.getConfig().getBoolean("triggers.death", true)) {
            // Show ad to the victim
            adManager.showRandomAd(event.getEntity(), AdManager.TriggerType.DEATH);
        }
    }
}
