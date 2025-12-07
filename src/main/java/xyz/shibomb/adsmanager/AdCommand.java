package xyz.shibomb.adsmanager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AdCommand implements CommandExecutor {

    private final Adsmanager plugin;

    public AdCommand(Adsmanager plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
            @NotNull String[] args) {
        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("wholeadserver.admin")) {
                    sender.sendMessage(
                            Component.text("You do not have permission to execute this command.", NamedTextColor.RED));
                    return true;
                }
                plugin.reloadPlugin();
                sender.sendMessage(Component.text("Adsmanager configuration reloaded!", NamedTextColor.GREEN));
                return true;
            } else if (args[0].equalsIgnoreCase("show")) {
                if (!sender.hasPermission("wholeadserver.admin")) {
                    sender.sendMessage(
                            Component.text("You do not have permission to execute this command.", NamedTextColor.RED));
                    return true;
                }
                // /adsmanager show <target> <ad_id> [type]
                if (args.length < 3) {
                    sender.sendMessage(
                            Component.text("Usage: /adsmanager show <player|all> <ad_id> [type]", NamedTextColor.RED));
                    return true;
                }

                String targetName = args[1];
                String adId = args[2];
                String typeStr = args.length > 3 ? args[3] : null;

                AdManager.Ad ad = plugin.getAdManager().getAd(adId);
                if (ad == null) {
                    sender.sendMessage(Component.text("Ad not found: " + adId, NamedTextColor.RED));
                    return true;
                }

                AdManager.AdType overrideType = null;
                if (typeStr != null) {
                    try {
                        overrideType = AdManager.AdType.valueOf(typeStr.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        sender.sendMessage(Component.text(
                                "Invalid ad type: " + typeStr + ". Available: CHAT, TITLE, ACTIONBAR, BOSSBAR",
                                NamedTextColor.RED));
                        return true;
                    }
                }

                // Effective final variable for lambda usage
                AdManager.AdType finalOverrideType = overrideType;

                if (targetName.equalsIgnoreCase("all")) {
                    plugin.getServer().getOnlinePlayers()
                            .forEach(p -> plugin.getAdManager().showAd(p, ad, finalOverrideType));
                    sender.sendMessage(Component.text("Ad '" + adId + "' shown to all players.", NamedTextColor.GREEN));
                } else {
                    Player target = plugin.getServer().getPlayer(targetName);
                    if (target == null) {
                        sender.sendMessage(Component.text("Player not found: " + targetName, NamedTextColor.RED));
                        return true;
                    }
                    plugin.getAdManager().showAd(target, ad, finalOverrideType);
                    sender.sendMessage(
                            Component.text("Ad '" + adId + "' shown to " + targetName + ".", NamedTextColor.GREEN));
                }
                return true;
            }
        }

        sender.sendMessage(Component.text("Usage: /adsmanager <reload|show>", NamedTextColor.RED));
        return true;
    }
}
