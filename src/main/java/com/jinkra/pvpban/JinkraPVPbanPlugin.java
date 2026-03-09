package com.jinkra.pvpban;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.Bukkit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.io.File;

public class JinkraPVPbanPlugin extends JavaPlugin {
    
    private FileConfiguration config;
    private Map<UUID, Boolean> playerPvpStates;
    private DataManager dataManager;
    
    @Override
    public void onEnable() {
        // 初始化配置
        saveDefaultConfig();
        config = getConfig();

        // 初始化PVP状态映射
        playerPvpStates = new HashMap<>();

        // 初始化数据管理器
        dataManager = new DataManager(this);
        dataManager.loadPlayerData();

        // 注册命令
        PvpCommand pvpCommand = new PvpCommand(this);
        getCommand("pvp").setExecutor(pvpCommand);
        getCommand("pvp").setTabCompleter(pvpCommand);

        // 注册事件监听器
        Bukkit.getPluginManager().registerEvents(new PvpListener(this), this);

        getLogger().info("JinkraPVPban 插件已启用！");
    }
    
    @Override
    public void onDisable() {
        // 保存玩家数据
        dataManager.savePlayerData();
        getLogger().info("JinkraPVPban 插件已禁用！");
    }
    
    public boolean isPvpEnabled(UUID playerId) {
        return playerPvpStates.getOrDefault(playerId, config.getBoolean("default_pvp_state"));
    }
    
    public void setPvpState(UUID playerId, boolean enabled) {
        playerPvpStates.put(playerId, enabled);
    }
    
    public Map<UUID, Boolean> getPlayerPvpStates() {
        return new HashMap<>(playerPvpStates);
    }
    
    public FileConfiguration getCustomConfig() {
        return config;
    }
    
    public DataManager getDataManager() {
        return dataManager;
    }
}