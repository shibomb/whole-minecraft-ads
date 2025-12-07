package xyz.shibomb.adsmanager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.*;
import java.util.Set;
import java.util.HashSet;

public class AdManager {

    private final Adsmanager plugin;
    private final List<Ad> ads = new ArrayList<>();
    private final Random random = new Random();

    // MiniMessage instance for modern text formatting
    private final MiniMessage mm = MiniMessage.miniMessage();

    public AdManager(Adsmanager plugin) {
        this.plugin = plugin;
        reloadAds();
    }

    public void reloadAds() {
        ads.clear();

        if (!plugin.getConfig().contains("ads")) {
            return;
        }

        // Since it's a list of maps in the config, proper parsing is needed
        List<Map<?, ?>> adList = plugin.getConfig().getMapList("ads");

        for (Map<?, ?> adMap : adList) {
            String id = (String) adMap.get("id");
            String typeStr = (String) adMap.get("type");
            String content = (String) adMap.get("content");

            if (id == null || typeStr == null || content == null) {
                plugin.getLogger().warning("Invalid ad configuration found (missing id, type, or content).");
                continue;
            }

            AdType type;
            try {
                type = AdType.valueOf(typeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid ad type for ad '" + id + "': " + typeStr);
                continue;
            }

            Ad ad = new Ad(id, type, content);

            // Parse triggers
            if (adMap.containsKey("triggers")) {
                Object triggersObj = adMap.get("triggers");
                if (triggersObj instanceof List<?>) {
                    for (Object t : (List<?>) triggersObj) {
                        try {
                            String tStr = t.toString().toUpperCase();
                            if (tStr.equals("ALL")) {
                                ad.triggers.add(TriggerType.ALL);
                            } else {
                                ad.triggers.add(TriggerType.valueOf(tStr));
                            }
                        } catch (IllegalArgumentException e) {
                            plugin.getLogger().warning("Invalid trigger '" + t + "' for ad '" + id + "'");
                        }
                    }
                }
            }
            // Default to ALL if empty
            if (ad.triggers.isEmpty()) {
                ad.triggers.add(TriggerType.ALL);
            }

            // Optional properties
            if (adMap.containsKey("subtitle")) {
                ad.subtitle = (String) adMap.get("subtitle");
            }
            if (adMap.containsKey("duration")) {
                Object dur = adMap.get("duration");
                if (dur instanceof Number) {
                    ad.duration = ((Number) dur).intValue();
                }
            }
            if (adMap.containsKey("color")) {
                ad.bossBarColor = (String) adMap.get("color");
            }
            if (adMap.containsKey("style")) {
                ad.bossBarStyle = (String) adMap.get("style");
            }

            ads.add(ad);
        }
        plugin.getLogger().info("Loaded " + ads.size() + " ads.");
    }

    public Ad getAd(String id) {
        return ads.stream().filter(a -> a.id.equals(id)).findFirst().orElse(null);
    }

    public void showRandomAd(Player player, TriggerType trigger) {
        if (ads.isEmpty()) {
            return;
        }

        // Filter ads based on trigger
        List<Ad> eligibleAds = ads.stream()
                .filter(ad -> ad.triggers.contains(TriggerType.ALL) || ad.triggers.contains(trigger))
                .toList();

        if (eligibleAds.isEmpty()) {
            return;
        }

        Ad ad = eligibleAds.get(random.nextInt(eligibleAds.size()));
        showAd(player, ad, null);
    }

    public void showAd(Player player, Ad ad) {
        showAd(player, ad, null);
    }

    public void showAd(Player player, Ad ad, AdType overrideType) {
        Component contentObj = mm.deserialize(ad.content);
        AdType finalType = overrideType != null ? overrideType : ad.type;

        switch (finalType) {
            case CHAT:
                player.sendMessage(contentObj);
                break;
            case ACTIONBAR:
                player.sendActionBar(contentObj);
                break;
            case TITLE:
                Component subtitleObj = ad.subtitle != null ? mm.deserialize(ad.subtitle) : Component.empty();
                Title.Times times = Title.Times.times(
                        Duration.ofMillis(500),
                        Duration.ofSeconds(ad.duration > 0 ? ad.duration : 5),
                        Duration.ofMillis(1000));
                Title title;
                // If overriding to TITLE from something else, we might want to put content in
                // title, not subtitle.
                // But logic above tries to respect ad.subtitle if present.
                // Simplified: usage of title api.

                // Let's refine Title construction for override cases
                if (overrideType != null && overrideType == AdType.TITLE) {
                    title = Title.title(contentObj, Component.empty(), times);
                } else if (ad.type == AdType.TITLE) {
                    title = Title.title(contentObj, subtitleObj, times);
                } else {
                    // Fallback if somehow here
                    title = Title.title(contentObj, Component.empty(), times);
                }

                player.showTitle(title);
                break;
            case BOSSBAR:
                BossBar.Color color = BossBar.Color.WHITE;
                if (ad.bossBarColor != null) {
                    try {
                        color = BossBar.Color.valueOf(ad.bossBarColor.toUpperCase());
                    } catch (IllegalArgumentException ignored) {
                    }
                }

                BossBar.Overlay style = BossBar.Overlay.PROGRESS;
                if (ad.bossBarStyle != null) {
                    try {
                        style = BossBar.Overlay.valueOf(ad.bossBarStyle.toUpperCase());
                    } catch (IllegalArgumentException ignored) {
                    }
                }

                BossBar bossBar = BossBar.bossBar(contentObj, 1.0f, color, style);
                player.showBossBar(bossBar);

                // Hide boss bar after duration
                int ticks = (ad.duration > 0 ? ad.duration : 10) * 20;
                Bukkit.getScheduler().runTaskLater(plugin, () -> player.hideBossBar(bossBar), ticks);
                break;
        }
    }

    public static class Ad {
        String id;
        AdType type;
        String content;
        Set<TriggerType> triggers = new HashSet<>();

        // Optional fields
        String subtitle;
        int duration; // in seconds
        String bossBarColor;
        String bossBarStyle;

        Ad(String id, AdType type, String content) {
            this.id = id;
            this.type = type;
            this.content = content;
        }
    }

    public enum AdType {
        CHAT, TITLE, ACTIONBAR, BOSSBAR
    }

    public enum TriggerType {
        ALL, LOGIN, BED_ENTER, INTERVAL, WORLD_CHANGE, DEATH, LOGIN_SUB, WORLD_CHANGE_SUB
    }
}
