package com.jinkra.pvpban;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PvpListener implements Listener {
    
    private final JinkraPVPbanPlugin plugin;
    
    public PvpListener(JinkraPVPbanPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        // 从数据文件加载玩家的PVP状态（如果存在）
        // 如果没有保存的状态，则使用配置中的默认值
        boolean defaultState = plugin.getCustomConfig().getBoolean("default_pvp_state", false);
        // isPvpEnabled方法会自动返回保存的状态或默认状态
        boolean savedState = plugin.isPvpEnabled(playerId);
        plugin.setPvpState(playerId, savedState);

        // 根据玩家的PVP状态发送提示消息
        if (plugin.getCustomConfig().getBoolean("enable_notifications", true)) {
            boolean hasPvpEnabled = plugin.isPvpEnabled(playerId);
            String message = hasPvpEnabled ?
                plugin.getCustomConfig().getString("messages.pvp_enabled", "&aPVP已开启，其他玩家现在可以攻击你。") :
                plugin.getCustomConfig().getString("messages.pvp_disabled", "&cPVP已关闭，其他玩家无法攻击你。");

            // 延迟发送消息，确保玩家完全加载
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                String prefixConfig = plugin.getCustomConfig().getString("message_prefix", "&7[&cPVP&7]");
                String prefix = ChatColor.translateAlternateColorCodes('&', prefixConfig);
                if (prefix == null) prefix = "&7[&cPVP&7]";
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + " " + message));
            }, 20L); // 延迟1秒（20 ticks）
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        // 保存玩家的PVP状态
        plugin.getDataManager().savePlayerData();
    }
    
    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // 检查是否是玩家之间的攻击
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player)) {
            return;
        }

        Player attacker = (Player) event.getDamager();
        Player victim = (Player) event.getEntity();

        // 检查是否在应该应用PVP限制的世界中
        if (!shouldApplyPvpRestrictions(attacker.getWorld().getName())) {
            return; // 不在受限世界中，不应用PVP限制
        }

        // 检查管理员权限
        boolean attackerIsAdmin = attacker.hasPermission("jinkrapvpban.bypass");
        boolean victimIsAdmin = victim.hasPermission("jinkrapvpban.bypass");

        // 获取消息前缀
        String prefixConfig = plugin.getCustomConfig().getString("message_prefix", "&7[&cPVP&7]");
        String prefix = ChatColor.translateAlternateColorCodes('&', prefixConfig);
        if (prefix == null) prefix = "&7[&cPVP&7]";

        // 如果攻击者是管理员，可以攻击任何人（包括未开启PVP的普通玩家）
        if (attackerIsAdmin) {
            // 但如果被攻击者也是管理员且未开启PVP，则不能攻击
            if (victimIsAdmin) {
                boolean victimHasPvp = plugin.isPvpEnabled(victim.getUniqueId());
                if (!victimHasPvp) {
                    event.setCancelled(true);
                    String message = prefix + " " + "该管理员未开启PVP，你无法攻击他。";
                    attacker.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                    return; // 重要：如果攻击被阻止，必须返回
                }
            } else {
                // 攻击普通玩家，可以添加提示信息
                // 检查是否已经提示过
                if (!attacker.hasMetadata("pvp_admin_attack_notice")) {
                    String notice = prefix + " " + "你是管理员，可无视PVP限制攻击该玩家";
                    attacker.sendMessage(ChatColor.translateAlternateColorCodes('&', notice));
                    // 添加元数据标记，避免重复提示
                    attacker.setMetadata("pvp_admin_attack_notice",
                        new org.bukkit.metadata.FixedMetadataValue(plugin, true));

                    // 设置一个短暂的延迟来清除元数据，这样不会永久存储
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (attacker.hasMetadata("pvp_admin_attack_notice")) {
                            attacker.removeMetadata("pvp_admin_attack_notice", plugin);
                        }
                    }, 20L * 5); // 5秒后清除
                }
            }
            // 管理员可以攻击任何普通玩家，无论其PVP状态如何
            return;
        }

        // 如果被攻击者是管理员，只有当管理员开启PVP时才能被攻击
        if (victimIsAdmin) {
            boolean victimHasPvp = plugin.isPvpEnabled(victim.getUniqueId());
            if (!victimHasPvp) {
                event.setCancelled(true);
                String message = prefix + " " + "该管理员未开启PVP，你无法攻击他。";
                attacker.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return;
            }
            // 管理员已开启PVP，允许攻击（除非攻击者是管理员且被攻击者未开启PVP，已在上方处理）
            // 普通玩家可以攻击已开启PVP的管理员，无需检查攻击者PVP状态
            return;
        }

        // 对于非管理员之间的攻击，检查双方的PVP状态
        boolean attackerHasPvp = plugin.isPvpEnabled(attacker.getUniqueId());
        boolean victimHasPvp = plugin.isPvpEnabled(victim.getUniqueId());

        // 只有当双方都开启了PVP时，才允许攻击
        if (!attackerHasPvp || !victimHasPvp) {
            event.setCancelled(true);

            // 提醒攻击者
            if (!attackerHasPvp) {
                String message = prefix + " " + "你需要先开启PVP才能攻击其他玩家。使用 /pvp on 开启。";
                attacker.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            } else if (!victimHasPvp) {
                String message = prefix + " " + "该玩家未开启PVP，你无法攻击他。";
                attacker.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            }
        }
    }

    private boolean shouldApplyPvpRestrictions(String worldName) {
        // 获取配置
        java.util.List<String> whitelist = plugin.getCustomConfig().getStringList("world_whitelist");
        java.util.List<String> blacklist = plugin.getCustomConfig().getStringList("world_blacklist");

        // 如果白名单不为空，只在白名单中的世界应用限制
        if (!whitelist.isEmpty()) {
            return whitelist.contains(worldName);
        }

        // 如果白名单为空，但在黑名单中的世界不应用限制
        return !blacklist.contains(worldName);
    }
}