package com.jinkra.pvpban;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;

public class DataManager {

    private final JinkraPVPbanPlugin plugin;
    private File dataFile;
    private FileConfiguration dataConfig;

    public DataManager(JinkraPVPbanPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "pvp_data.yml");

        // 如果数据文件不存在，创建一个新的
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("无法创建数据文件: " + e.getMessage());
            }
        }

        // 加载现有数据
        loadDataFromFile();
    }

    public void loadPlayerData() {
        loadDataFromFile();
    }

    public void savePlayerData() {
        saveDataToFile();
    }

    private void loadDataFromFile() {
        // 从文件加载数据
        File dataFolder = plugin.getDataFolder();
        File dataFile = new File(dataFolder, "pvp_data.yml");

        if (!dataFile.exists()) {
            // 文件不存在则返回，使用默认值
            return;
        }

        try {
            dataConfig = YamlConfiguration.loadConfiguration(dataFile);
            Set<String> uuidStrings = dataConfig.getKeys(false);

            for (String uuidStr : uuidStrings) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    boolean pvpEnabled = dataConfig.getBoolean(uuidStr);
                    plugin.setPvpState(uuid, pvpEnabled);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("无效的UUID在数据文件中: " + uuidStr);
                }
            }
        } catch (Exception e) {
            plugin.getLogger().severe("读取数据文件时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveDataToFile() {
        // 将数据保存到文件
        File dataFolder = plugin.getDataFolder();
        File dataFile = new File(dataFolder, "pvp_data.yml");

        try {
            // 清空现有配置
            dataConfig = new YamlConfiguration();

            // 添加所有玩家的PVP状态
            for (UUID uuid : plugin.getPlayerPvpStates().keySet()) {
                boolean pvpEnabled = plugin.isPvpEnabled(uuid);
                dataConfig.set(uuid.toString(), pvpEnabled);
            }

            // 保存到文件
            dataConfig.save(dataFile);
        } catch (Exception e) {
            plugin.getLogger().severe("保存数据文件时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}