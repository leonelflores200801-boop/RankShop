package com.epicrank;

import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.UUID;

public final class EpicRankPlugin extends JavaPlugin {
    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("Epic Rank System enabled.");
    }

    private String getRank(UUID uuid) {
        String rank = getConfig().getString("player-ranks." + uuid);
        if (rank == null) {
            rank = getConfig().getString("default-rank", "default");
            getConfig().set("player-ranks." + uuid, rank);
            saveConfig();
        }
        return rank;
    }

    private String prefix(String rank) {
        return color(getConfig().getString("ranks." + rank + ".prefix", "&7[" + rank + "]"));
    }

    private boolean isHiddenOwner(OfflinePlayer player) {
        String configured = getConfig().getString("hidden-owner-uuid", "");
        if (configured == null || configured.isBlank() || player.getUniqueId() == null) return false;
        try {
            return UUID.fromString(configured.trim()).equals(player.getUniqueId());
        } catch (IllegalArgumentException ex) {
            getLogger().warning("Invalid hidden-owner-uuid in config.yml");
            return false;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase(Locale.ROOT);
        if (name.equals("epicowner")) {
            if (sender instanceof Player) {
                sender.sendMessage(color("&cThis inspection is console-only."));
                return true;
            }
            if (args.length != 2 || !args[0].equalsIgnoreCase("check")) {
                sender.sendMessage("Usage: epicowner check <player>");
                return true;
            }
            OfflinePlayer target = getServer().getOfflinePlayer(args[1]);
            sender.sendMessage("Hidden Owner: " + (isHiddenOwner(target) ? "YES" : "NO") + " | Player: " + args[1] + " | UUID: " + target.getUniqueId());
            return true;
        }

        if (name.equals("epicsecret")) {
            if (!sender.hasPermission("epicrank.admin")) {
                sender.sendMessage(color("&cNo permission."));
                return true;
            }
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                reloadConfig();
                sender.sendMessage(color("&aEpic Rank System config reloaded."));
            } else {
                sender.sendMessage("EpicSecret: /epicsecret reload");
            }
            return true;
        }

        if (name.equals("rank")) {
            if (args.length == 0) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Usage: /rank <player> or /rank set <player> <rank>");
                    return true;
                }
                String rank = getRank(player.getUniqueId());
                sender.sendMessage(color("&eYour rank: ") + prefix(rank));
                return true;
            }
            if (args[0].equalsIgnoreCase("set")) {
                if (!sender.hasPermission("epicrank.admin")) {
                    sender.sendMessage(color("&cNo permission."));
                    return true;
                }
                if (args.length != 3) {
                    sender.sendMessage("Usage: /rank set <player> <rank>");
                    return true;
                }
                ConfigurationSection ranks = getConfig().getConfigurationSection("ranks");
                if (ranks == null || !ranks.contains(args[2].toLowerCase(Locale.ROOT))) {
                    sender.sendMessage(color("&cUnknown rank. Add it to config.yml first."));
                    return true;
                }
                OfflinePlayer target = getServer().getOfflinePlayer(args[1]);
                getConfig().set("player-ranks." + target.getUniqueId(), args[2].toLowerCase(Locale.ROOT));
                saveConfig();
                sender.sendMessage(color("&aSet " + args[1] + "'s rank to " + args[2] + "."));
                Player online = target.getPlayer();
                if (online != null) online.sendMessage(color("&aYour rank is now ") + prefix(args[2].toLowerCase(Locale.ROOT)));
                return true;
            }
            OfflinePlayer target = getServer().getOfflinePlayer(args[0]);
            String rank = getRank(target.getUniqueId());
            sender.sendMessage(color("&e" + args[0] + "'s rank: ") + prefix(rank));
            return true;
        }
        return false;
    }
}
