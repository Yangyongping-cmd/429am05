package com.ailite.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 配置管理器
 * 负责加载和保存应用配置
 */
public class ConfigManager {
    
    private static final String CONFIG_DIR = ".ailite";
    private static final String CONFIG_FILE = "config.json";
    
    private static ConfigManager instance;
    
    private AppConfig currentConfig;
    private final Gson gson;
    private final Path configPath;
    
    private ConfigManager() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();
        this.configPath = getConfigPath();
        this.currentConfig = loadOrCreateConfig();
    }
    
    /**
     * 获取单例实例
     */
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    /**
     * 获取配置文件路径
     */
    private Path getConfigPath() {
        // 使用用户主目录
        String userHome = System.getProperty("user.home");
        Path configDir = Paths.get(userHome, CONFIG_DIR);
        
        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            // 如果创建失败，使用临时目录
            configDir = Paths.get(System.getProperty("java.io.tmpdir"), CONFIG_DIR);
            try {
                Files.createDirectories(configDir);
            } catch (IOException ex) {
                // 忽略，最后使用默认配置
            }
        }
        
        return configDir.resolve(CONFIG_FILE);
    }
    
    /**
     * 加载或创建配置
     */
    private AppConfig loadOrCreateConfig() {
        if (Files.exists(configPath)) {
            try {
                String json = new String(Files.readAllBytes(configPath), StandardCharsets.UTF_8);
                AppConfig config = gson.fromJson(json, AppConfig.class);
                if (config != null) {
                    return config;
                }
            } catch (IOException | JsonSyntaxException e) {
                // 读取失败或解析失败，创建新配置
                System.err.println("配置文件读取失败，使用默认配置: " + e.getMessage());
            }
        }
        
        // 创建默认配置
        AppConfig defaultConfig = new AppConfig();
        saveConfig(defaultConfig);
        return defaultConfig;
    }
    
    /**
     * 保存配置
     */
    public boolean saveConfig(AppConfig config) {
        try {
            String json = gson.toJson(config);
            Files.write(configPath, json.getBytes(StandardCharsets.UTF_8));
            this.currentConfig = config;
            return true;
        } catch (IOException e) {
            System.err.println("保存配置失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 保存当前配置
     */
    public boolean saveCurrentConfig() {
        return saveConfig(currentConfig);
    }
    
    /**
     * 获取当前配置
     */
    public AppConfig getConfig() {
        return currentConfig;
    }
    
    /**
     * 重置为默认配置
     */
    public AppConfig resetToDefault() {
        this.currentConfig = new AppConfig();
        saveCurrentConfig();
        return currentConfig;
    }
    
    /**
     * 获取配置文件路径
     */
    public Path getConfigFilePath() {
        return configPath;
    }
    
    /**
     * 配置变更监听器
     */
    @FunctionalInterface
    public interface ConfigChangeListener {
        void onConfigChanged(AppConfig newConfig);
    }
}
