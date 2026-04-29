package com.ailite.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.ailite.model.GenerationParams;

/**
 * 配置管理测试类
 */
public class ConfigManagerTest {
    
    @BeforeEach
    void setUp() {
        // ConfigManager是单例，需要确保测试之间的隔离
    }
    
    @Test
    void testSingletonInstance() {
        ConfigManager instance1 = ConfigManager.getInstance();
        ConfigManager instance2 = ConfigManager.getInstance();
        
        assertSame(instance1, instance2);
    }
    
    @Test
    void testDefaultConfig() {
        ConfigManager manager = ConfigManager.getInstance();
        AppConfig config = manager.getConfig();
        
        assertNotNull(config);
        assertNotNull(config.getUiConfig());
        assertNotNull(config.getEditorConfig());
        assertNotNull(config.getExportConfig());
        assertNotNull(config.getDefaultGenerationParams());
        
        // 检查默认值
        assertEquals("light", config.getUiConfig().getTheme());
        assertEquals(14, config.getEditorConfig().getFontSize());
        assertEquals(0.7, config.getDefaultGenerationParams().getTemperature(), 0.01);
        assertTrue(config.isAutoLoadModel());
    }
    
    @Test
    void testAppConfigCreation() {
        AppConfig config = new AppConfig();
        
        assertNotNull(config);
        assertEquals("LiteTextModel-v1.0", config.getDefaultModelName());
        assertTrue(config.isAutoLoadModel());
        
        // 检查内部配置类
        assertNotNull(config.getUiConfig());
        assertNotNull(config.getEditorConfig());
        assertNotNull(config.getExportConfig());
        assertNotNull(config.getDefaultGenerationParams());
    }
    
    @Test
    void testUIConfig() {
        AppConfig.UIConfig uiConfig = new AppConfig.UIConfig();
        
        assertEquals("light", uiConfig.getTheme());
        assertEquals("zh_CN", uiConfig.getLanguage());
        assertEquals(1200, uiConfig.getWindowWidth());
        assertEquals(800, uiConfig.getWindowHeight());
        assertTrue(uiConfig.isShowToolBar());
        assertTrue(uiConfig.isShowStatusBar());
        
        // 修改配置
        uiConfig.setTheme("dark");
        uiConfig.setWindowWidth(1400);
        uiConfig.setWindowHeight(900);
        
        assertEquals("dark", uiConfig.getTheme());
        assertEquals(1400, uiConfig.getWindowWidth());
        assertEquals(900, uiConfig.getWindowHeight());
    }
    
    @Test
    void testEditorConfig() {
        AppConfig.EditorConfig editorConfig = new AppConfig.EditorConfig();
        
        assertEquals("Microsoft YaHei", editorConfig.getFontFamily());
        assertEquals(14, editorConfig.getFontSize());
        assertEquals(4, editorConfig.getTabSize());
        assertTrue(editorConfig.isUseSpacesForTabs());
        assertTrue(editorConfig.isAutoSave());
        assertEquals(60, editorConfig.getAutoSaveInterval());
        assertFalse(editorConfig.isShowLineNumbers());
        assertTrue(editorConfig.isWordWrap());
        
        // 修改配置
        editorConfig.setFontSize(16);
        editorConfig.setShowLineNumbers(true);
        editorConfig.setAutoSave(false);
        
        assertEquals(16, editorConfig.getFontSize());
        assertTrue(editorConfig.isShowLineNumbers());
        assertFalse(editorConfig.isAutoSave());
    }
    
    @Test
    void testExportConfig() {
        AppConfig.ExportConfig exportConfig = new AppConfig.ExportConfig();
        
        assertEquals("txt", exportConfig.getDefaultFormat());
        assertEquals("UTF-8", exportConfig.getDefaultEncoding());
        assertFalse(exportConfig.isIncludeMetadata());
        assertTrue(exportConfig.isPreserveFormatting());
        
        // 修改配置
        exportConfig.setDefaultFormat("md");
        exportConfig.setIncludeMetadata(true);
        
        assertEquals("md", exportConfig.getDefaultFormat());
        assertTrue(exportConfig.isIncludeMetadata());
    }
    
    @Test
    void testDefaultGenerationParams() {
        AppConfig.DefaultGenerationParams params = new AppConfig.DefaultGenerationParams();
        
        assertEquals(500, params.getMaxTokens());
        assertEquals(0.7, params.getTemperature(), 0.01);
        assertEquals(0.9, params.getTopP(), 0.01);
        assertEquals(50, params.getTopK());
        assertEquals(1.1, params.getRepetitionPenalty(), 0.01);
        assertEquals(GenerationParams.GenerationMode.BALANCED, params.getMode());
        
        // 修改参数
        params.setTemperature(1.2);
        params.setMaxTokens(1000);
        params.setMode(GenerationParams.GenerationMode.CREATIVE);
        
        assertEquals(1.2, params.getTemperature(), 0.01);
        assertEquals(1000, params.getMaxTokens());
        assertEquals(GenerationParams.GenerationMode.CREATIVE, params.getMode());
    }
    
    @Test
    void testToGenerationParams() {
        AppConfig config = new AppConfig();
        
        // 修改默认参数
        config.getDefaultGenerationParams().setTemperature(0.8);
        config.getDefaultGenerationParams().setMaxTokens(800);
        config.getDefaultGenerationParams().setMode(GenerationParams.GenerationMode.PRECISE);
        
        // 转换
        GenerationParams params = config.toGenerationParams();
        
        assertNotNull(params);
        assertEquals(0.8, params.getTemperature(), 0.01);
        assertEquals(800, params.getMaxTokens());
        assertEquals(GenerationParams.GenerationMode.PRECISE, params.getMode());
    }
    
    @Test
    void testConfigFilePath() {
        ConfigManager manager = ConfigManager.getInstance();
        
        assertNotNull(manager.getConfigFilePath());
        assertTrue(manager.getConfigFilePath().toString().contains("config.json"));
    }
}
