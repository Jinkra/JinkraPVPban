package com.jinkra.pvpban;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PvpCommand implements CommandExecutor, TabCompleter {
    
    private final JinkraPVPbanPlugin plugin;
    
    public PvpCommand(JinkraPVPbanPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.no_permission")));
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            // 默认显示帮助
            sendHelpMessage(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        // 检查是否是管理员命令（设置其他玩家的PVP状态）
        if (args.length >= 2 && player.hasPermission("jinkrapvpban.admin")) {
            String targetName = args[1];
            Player targetPlayer = Bukkit.getPlayer(targetName);

            if (targetPlayer != null) {
                if (subCommand.equals("on")) {
                    handleAdminSetPvpOn(player, targetPlayer);
                    return true;
                } else if (subCommand.equals("off")) {
                    handleAdminSetPvpOff(player, targetPlayer);
                    return true;
                }
            }
        }

        switch (subCommand) {
            case "on":
                handlePvpOn(player);
                break;
            case "off":
                handlePvpOff(player);
                break;
            case "list":
                handlePvpList(player);
                break;
            case "help":
                sendHelpMessage(player);
                break;
            case "info":
                sendInfoMessage(player);
                break;
            case "admin":
                if (!player.hasPermission("jinkrapvpban.admin")) {
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                        plugin.getCustomConfig().getString("messages.no_permission")));
                    return true;
                }
                handleAdminCommand(player, args);
                break;
            default:
                sendHelpMessage(player);
                break;
        }

        return true;
    }

    private void handlePvpOn(Player player) {
        UUID playerId = player.getUniqueId();
        boolean currentState = plugin.isPvpEnabled(playerId);

        if (currentState) {
            String message = plugin.getCustomConfig().getString("messages.pvp_already_on", "&c你的PVP已经处于开启状态。");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        plugin.setPvpState(playerId, true);
        String message = plugin.getCustomConfig().getString("messages.pvp_enabled", "&aPVP已开启，其他玩家现在可以攻击你。");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));

        if (plugin.getCustomConfig().getBoolean("enable_notifications")) {
            String prefixConfig = plugin.getCustomConfig().getString("message_prefix", "&7[&cPVP&7]");
            String prefix = ChatColor.translateAlternateColorCodes('&', prefixConfig);
            if (prefix == null) prefix = "&7[&cPVP&7]";
            String notification = prefix + " " + player.getName() + " 开启了PVP模式";
            Bukkit.broadcast(messageWithoutPrefix(notification), "jinkrapvpban.use");
        }
    }
    
    private void handlePvpOff(Player player) {
        UUID playerId = player.getUniqueId();
        boolean currentState = plugin.isPvpEnabled(playerId);

        if (!currentState) {
            String message = plugin.getCustomConfig().getString("messages.pvp_already_off", "&c你的PVP已经处于关闭状态。");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        plugin.setPvpState(playerId, false);
        String message = plugin.getCustomConfig().getString("messages.pvp_disabled", "&cPVP已关闭，其他玩家无法攻击你。");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
    }

    private void handleAdminSetPvpOn(Player admin, Player target) {
        UUID targetId = target.getUniqueId();
        boolean currentState = plugin.isPvpEnabled(targetId);

        if (currentState) {
            String message = plugin.getCustomConfig().getString("messages.pvp_already_on", "&c你的PVP已经处于开启状态。");
            admin.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        plugin.setPvpState(targetId, true);
        String adminMessage = plugin.getCustomConfig().getString("messages.admin_enable", "&a已为玩家 &f%player% &a开启PVP。");
        admin.sendMessage(ChatColor.translateAlternateColorCodes('&', adminMessage.replace("%player%", target.getName())));
        String targetMessage = plugin.getCustomConfig().getString("messages.pvp_enabled", "&aPVP已开启，其他玩家现在可以攻击你。");
        target.sendMessage(ChatColor.translateAlternateColorCodes('&', targetMessage));

        if (plugin.getCustomConfig().getBoolean("enable_notifications")) {
            String prefixConfig = plugin.getCustomConfig().getString("message_prefix", "&7[&cPVP&7]");
            String prefix = ChatColor.translateAlternateColorCodes('&', prefixConfig);
            if (prefix == null) prefix = "&7[&cPVP&7]";
            String notification = prefix + " " + target.getName() + " 的PVP已被管理员开启";
            Bukkit.broadcast(messageWithoutPrefix(notification), "jinkrapvpban.use");
        }
    }

    private void handleAdminSetPvpOff(Player admin, Player target) {
        UUID targetId = target.getUniqueId();
        boolean currentState = plugin.isPvpEnabled(targetId);

        if (!currentState) {
            String message = plugin.getCustomConfig().getString("messages.pvp_already_off", "&c你的PVP已经处于关闭状态。");
            admin.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        plugin.setPvpState(targetId, false);
        String adminMessage = plugin.getCustomConfig().getString("messages.admin_disable", "&a已为玩家 &f%player% &a关闭PVP。");
        admin.sendMessage(ChatColor.translateAlternateColorCodes('&', adminMessage.replace("%player%", target.getName())));
        String targetMessage = plugin.getCustomConfig().getString("messages.pvp_disabled", "&cPVP已关闭，其他玩家无法攻击你。");
        target.sendMessage(ChatColor.translateAlternateColorCodes('&', targetMessage));
    }
    
    private void handlePvpList(Player player) {
        StringBuilder message = new StringBuilder();
        message.append(ChatColor.translateAlternateColorCodes('&',
            plugin.getCustomConfig().getString("messages.list_header"))).append("\n");

        int count = 0;
        for (UUID playerId : plugin.getPlayerPvpStates().keySet()) {
            if (plugin.isPvpEnabled(playerId)) {
                // 尝试获取玩家名称，优先使用在线玩家名称
                String playerName = null;
                Player onlinePlayer = Bukkit.getPlayer(playerId);
                if (onlinePlayer != null) {
                    playerName = onlinePlayer.getName();
                } else {
                    // 如果玩家不在线，尝试从离线玩家获取名称
                    playerName = Bukkit.getOfflinePlayer(playerId).getName();
                }

                if (playerName != null) {
                    message.append(ChatColor.translateAlternateColorCodes('&',
                        plugin.getCustomConfig().getString("messages.list_player")
                            .replace("%player%", playerName))).append("\n");
                    count++;
                }
            }
        }

        if (count == 0) {
            message.append(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.list_empty"))).append("\n");
        } else {
            message.append(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.list_footer")
                    .replace("%count%", String.valueOf(count))));
        }

        player.sendMessage(message.toString());
    }
    
    private void sendHelpMessage(Player player) {
        String helpMessage = plugin.getCustomConfig().getString("messages.help_message",
            "&7[&cJinkraPVP&7]&cPVP指令菜单\n&a/pvp on &7- 开启个人PVP\n&a/pvp off &7- 关闭个人PVP\n&a/pvp list &7- 查看开启PVP的玩家列表\n&a/pvp help &7- 显示此帮助信息\n&a/pvp info &7- 显示插件信息\n&a/pvp admin &7- 管理员功能页面");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', helpMessage));
    }
    
    private void sendInfoMessage(Player player) {
        String infoMessage = plugin.getCustomConfig().getString("messages.info_message",
            "&7--- &c插件信息 &7---\n&a插件名称: &fJinkra-PVP管理插件\n&a插件ID: &fJinkraPVPban\n&a版本: &f1.0.6\n&a作者: &fJinkra\n&a联系方式: &fQQ 2838812459\n&7------------------");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', infoMessage));
    }
    
    private void handleAdminCommand(Player player, String[] args) {
        if (!player.hasPermission("jinkrapvpban.admin")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.no_permission", "&c你没有权限执行此命令。")));
            return;
        }

        if (args.length < 2) {
            String adminHelp = plugin.getCustomConfig().getString("messages.admin_help",
                "&7--- &cPVP管理插件管理员命令 &7---\n&a/pvp admin reload &7- 重载配置文件\n&a/pvp admin set <player> <on|off> &7- 设置指定玩家的PVP状态\n&a/pvp admin list &7- 查看所有玩家的PVP状态\n&a/pvp admin world add <world> &7- 将世界添加到白名单\n&a/pvp admin world remove <world> &7- 从白名单移除世界\n&a/pvp admin world blacklist add <world> &7- 将世界添加到黑名单\n&a/pvp admin world blacklist remove <world> &7- 从黑名单移除世界");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', adminHelp));
            return;
        }

        String adminSubCommand = args[1].toLowerCase();

        // 检查是否是世界管理命令
        if (adminSubCommand.equals("world")) {
            if (args.length < 3) {
                player.sendMessage("/pvp admin world <add|remove|blacklist>");
                return;
            }

            handleWorldCommand(player, args);
            return;
        }

        switch (adminSubCommand) {
            case "reload":
                handleReload(player);
                break;
            case "set":
                if (args.length < 4) {
                    player.sendMessage("/pvp admin set <player> <on|off>");
                    return;
                }
                String targetName = args[2];
                String state = args[3].toLowerCase();

                if (state.equals("on") || state.equals("true")) {
                    handleEnablePlayer(player, targetName);
                } else if (state.equals("off") || state.equals("false")) {
                    handleDisablePlayer(player, targetName);
                } else {
                    player.sendMessage("/pvp admin set <player> <on|off>");
                }
                break;
            case "list":
                handleAdminList(player);
                break;
            default:
                String adminHelp = plugin.getCustomConfig().getString("messages.admin_help",
                    "&7--- &cPVP管理插件管理员命令 &7---\n&a/pvp admin reload &7- 重载配置文件\n&a/pvp admin set <player> <on|off> &7- 设置指定玩家的PVP状态\n&a/pvp admin list &7- 查看所有玩家的PVP状态\n&a/pvp admin world add <world> &7- 将世界添加到白名单\n&a/pvp admin world remove <world> &7- 从白名单移除世界\n&a/pvp admin world blacklist add <world> &7- 将世界添加到黑名单\n&a/pvp admin world blacklist remove <world> &7- 从黑名单移除世界");
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', adminHelp));
                break;
        }
    }

    private void handleWorldCommand(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("/pvp admin world <add|remove|blacklist>");
            return;
        }

        String action = args[2].toLowerCase();

        if (action.equals("add")) {
            if (args.length < 4) {
                player.sendMessage("/pvp admin world add <world>");
                return;
            }
            handleWorldAdd(player, args[3]);
        } else if (action.equals("remove")) {
            if (args.length < 4) {
                player.sendMessage("/pvp admin world remove <world>");
                return;
            }
            handleWorldRemove(player, args[3]);
        } else if (action.equals("blacklist")) {
            if (args.length < 4) {
                player.sendMessage("/pvp admin world blacklist <add|remove>");
                return;
            }

            String blacklistAction = args[3].toLowerCase();
            if (blacklistAction.equals("add")) {
                if (args.length < 5) {
                    player.sendMessage("/pvp admin world blacklist add <world>");
                    return;
                }
                handleWorldBlacklistAdd(player, args[4]);
            } else if (blacklistAction.equals("remove")) {
                if (args.length < 5) {
                    player.sendMessage("/pvp admin world blacklist remove <world>");
                    return;
                }
                handleWorldBlacklistRemove(player, args[4]);
            } else {
                player.sendMessage("/pvp admin world blacklist <add|remove>");
            }
        } else {
            player.sendMessage("/pvp admin world <add|remove|blacklist>");
        }
    }

    private void handleWorldAdd(Player player, String worldName) {
        // 获取当前白名单
        java.util.List<String> whitelist = plugin.getCustomConfig().getStringList("world_whitelist");

        // 检查世界是否已在白名单中
        if (whitelist.contains(worldName)) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.success_action")));
            return;
        }

        // 添加到白名单
        whitelist.add(worldName);
        plugin.getCustomConfig().set("world_whitelist", whitelist);

        // 保存配置
        plugin.saveConfig();

        player.sendMessage(ChatColor.translateAlternateColorCodes('&',
            plugin.getCustomConfig().getString("messages.admin_world_add")
                .replace("%world%", worldName)));
    }

    private void handleWorldRemove(Player player, String worldName) {
        // 获取当前白名单
        java.util.List<String> whitelist = plugin.getCustomConfig().getStringList("world_whitelist");

        // 检查世界是否在白名单中
        if (!whitelist.contains(worldName)) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.success_action")));
            return;
        }

        // 从白名单中移除
        whitelist.remove(worldName);
        plugin.getCustomConfig().set("world_whitelist", whitelist);

        // 保存配置
        plugin.saveConfig();

        player.sendMessage(ChatColor.translateAlternateColorCodes('&',
            plugin.getCustomConfig().getString("messages.admin_world_remove")
                .replace("%world%", worldName)));
    }

    private void handleWorldBlacklistAdd(Player player, String worldName) {
        // 获取当前黑名单
        java.util.List<String> blacklist = plugin.getCustomConfig().getStringList("world_blacklist");

        // 检查世界是否已在黑名单中
        if (blacklist.contains(worldName)) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.success_action")));
            return;
        }

        // 添加到黑名单
        blacklist.add(worldName);
        plugin.getCustomConfig().set("world_blacklist", blacklist);

        // 保存配置
        plugin.saveConfig();

        player.sendMessage(ChatColor.translateAlternateColorCodes('&',
            plugin.getCustomConfig().getString("messages.admin_world_blacklist_add")
                .replace("%world%", worldName)));
    }

    private void handleWorldBlacklistRemove(Player player, String worldName) {
        // 获取当前黑名单
        java.util.List<String> blacklist = plugin.getCustomConfig().getStringList("world_blacklist");

        // 检查世界是否在黑名单中
        if (!blacklist.contains(worldName)) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                plugin.getCustomConfig().getString("messages.success_action")));
            return;
        }

        // 从黑名单中移除
        blacklist.remove(worldName);
        plugin.getCustomConfig().set("world_blacklist", blacklist);

        // 保存配置
        plugin.saveConfig();

        player.sendMessage(ChatColor.translateAlternateColorCodes('&',
            plugin.getCustomConfig().getString("messages.admin_world_blacklist_remove")
                .replace("%world%", worldName)));
    }
    
    private void handleReload(Player player) {
        plugin.reloadConfig();
        plugin.getDataManager().loadPlayerData();
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            plugin.getCustomConfig().getString("messages.admin_reload")));
    }
    
    private void handleTogglePlayer(Player sender, String targetName) {
        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                plugin.getCustomConfig().getString("messages.player_not_found")));
            return;
        }
        
        UUID targetId = target.getUniqueId();
        boolean currentState = plugin.isPvpEnabled(targetId);
        plugin.setPvpState(targetId, !currentState);
        
        String message = currentState ? 
            plugin.getCustomConfig().getString("messages.admin_toggle_off") : 
            plugin.getCustomConfig().getString("messages.admin_toggle_on");
            
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            message.replace("%player%", target.getName())));
            
        target.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            currentState ? plugin.getCustomConfig().getString("messages.pvp_disabled") : 
            plugin.getCustomConfig().getString("messages.pvp_enabled")));
    }
    
    private void handleEnablePlayer(Player sender, String targetName) {
        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                plugin.getCustomConfig().getString("messages.player_not_found")));
            return;
        }
        
        plugin.setPvpState(target.getUniqueId(), true);
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            plugin.getCustomConfig().getString("messages.admin_enable")
                .replace("%player%", target.getName())));
        target.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            plugin.getCustomConfig().getString("messages.pvp_enabled")));
    }
    
    private void handleDisablePlayer(Player sender, String targetName) {
        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                plugin.getCustomConfig().getString("messages.player_not_found")));
            return;
        }
        
        plugin.setPvpState(target.getUniqueId(), false);
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            plugin.getCustomConfig().getString("messages.admin_disable")
                .replace("%player%", target.getName())));
        target.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            plugin.getCustomConfig().getString("messages.pvp_disabled")));
    }
    
    private void handleAdminList(Player player) {
        StringBuilder message = new StringBuilder();
        message.append(ChatColor.translateAlternateColorCodes('&', 
            plugin.getCustomConfig().getString("messages.admin_list_header"))).append("\n");
        
        for (UUID playerId : plugin.getPlayerPvpStates().keySet()) {
            String playerName = Bukkit.getOfflinePlayer(playerId).getName();
            if (playerName != null) {
                boolean isEnabled = plugin.isPvpEnabled(playerId);
                String stateText = isEnabled ? 
                    plugin.getCustomConfig().getString("messages.admin_list_enabled") : 
                    plugin.getCustomConfig().getString("messages.admin_list_disabled");
                    
                message.append(ChatColor.translateAlternateColorCodes('&', 
                    plugin.getCustomConfig().getString("messages.admin_list_format")
                        .replace("%player%", playerName)
                        .replace("%state%", stateText))).append("\n");
            }
        }
        
        player.sendMessage(message.toString());
    }
    
    private String messageWithoutPrefix(String message) {
        String prefixConfig = plugin.getCustomConfig().getString("message_prefix", "&7[&cPVP&7]");
        String prefix = ChatColor.translateAlternateColorCodes('&', prefixConfig);
        if (prefix == null) {
            prefix = "&7[&cPVP&7]"; // 默认前缀
        }
        return message.replace(prefix + " ", "");
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("on");
            completions.add("off");
            completions.add("list");
            completions.add("help");
            completions.add("info");
            if (sender.hasPermission("jinkrapvpban.admin")) {
                completions.add("admin");
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("on") && sender.hasPermission("jinkrapvpban.admin")) {
            // 为 /pvp on <player> 提供玩家名称补全
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("off") && sender.hasPermission("jinkrapvpban.admin")) {
            // 为 /pvp off <player> 提供玩家名称补全
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("admin") && sender.hasPermission("jinkrapvpban.admin")) {
            completions.add("reload");
            completions.add("toggle");
            completions.add("enable");
            completions.add("disable");
            completions.add("list");
            completions.add("world");
        } else if (args.length == 3 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("world")) {
            completions.add("add");
            completions.add("remove");
            completions.add("blacklist");
        } else if (args.length == 3 && args[0].equalsIgnoreCase("admin") &&
                   (args[1].equalsIgnoreCase("toggle") || args[1].equalsIgnoreCase("enable") || args[1].equalsIgnoreCase("disable"))) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        } else if (args.length == 4 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("world")) {
            if (args[2].equalsIgnoreCase("remove")) {
                // 返回当前白名单中的世界
                java.util.List<String> whitelist = plugin.getCustomConfig().getStringList("world_whitelist");
                completions.addAll(whitelist);
            } else if (args[2].equalsIgnoreCase("blacklist")) {
                completions.add("add");
                completions.add("remove");
            } else {
                // 添加所有可用世界
                for (org.bukkit.World world : Bukkit.getWorlds()) {
                    completions.add(world.getName());
                }
            }
        } else if (args.length == 4 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("world") && args[2].equalsIgnoreCase("blacklist")) {
            // 如果是黑名单子命令
            completions.add("add");
            completions.add("remove");
        } else if (args.length == 5 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("world") && args[2].equalsIgnoreCase("blacklist")) {
            if (args[3].equalsIgnoreCase("remove")) {
                // 返回当前黑名单中的世界
                java.util.List<String> blacklist = plugin.getCustomConfig().getStringList("world_blacklist");
                completions.addAll(blacklist);
            } else {
                // 添加所有可用世界
                for (org.bukkit.World world : Bukkit.getWorlds()) {
                    completions.add(world.getName());
                }
            }
        }

        return completions;
    }
}