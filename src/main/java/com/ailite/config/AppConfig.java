package com.ailite.config;

import com.ailite.model.GenerationParams;

/**
 * 应用配置类
 * 存储用户的个性化配置
 */
public class AppConfig {
    
    // 模型配置
    private String modelPath;
    private String defaultModelName;
    private boolean autoLoadModel;
    
    // 生成参数默认配置
    private DefaultGenerationParams defaultGenerationParams;
    
    // 界面配置
    private UIConfig uiConfig;
    
    // 编辑器配置
    private EditorConfig editorConfig;
    
    // 导出配置
    private ExportConfig exportConfig;
    
    public AppConfig() {
        // 设置默认值
        this.defaultGenerationParams = new DefaultGenerationParams();
        this.uiConfig = new UIConfig();
        this.editorConfig = new EditorConfig();
        this.exportConfig = new ExportConfig();
        this.autoLoadModel = true;
        this.defaultModelName = "LiteTextModel-v1.0";
    }
    
    // Getters and Setters
    public String getModelPath() {
        return modelPath;
    }
    
    public void setModelPath(String modelPath) {
        this.modelPath = modelPath;
    }
    
    public String getDefaultModelName() {
        return defaultModelName;
    }
    
    public void setDefaultModelName(String defaultModelName) {
        this.defaultModelName = defaultModelName;
    }
    
    public boolean isAutoLoadModel() {
        return autoLoadModel;
    }
    
    public void setAutoLoadModel(boolean autoLoadModel) {
        this.autoLoadModel = autoLoadModel;
    }
    
    public DefaultGenerationParams getDefaultGenerationParams() {
        return defaultGenerationParams;
    }
    
    public void setDefaultGenerationParams(DefaultGenerationParams defaultGenerationParams) {
        this.defaultGenerationParams = defaultGenerationParams;
    }
    
    public UIConfig getUiConfig() {
        return uiConfig;
    }
    
    public void setUiConfig(UIConfig uiConfig) {
        this.uiConfig = uiConfig;
    }
    
    public EditorConfig getEditorConfig() {
        return editorConfig;
    }
    
    public void setEditorConfig(EditorConfig editorConfig) {
        this.editorConfig = editorConfig;
    }
    
    public ExportConfig getExportConfig() {
        return exportConfig;
    }
    
    public void setExportConfig(ExportConfig exportConfig) {
        this.exportConfig = exportConfig;
    }
    
    /**
     * 转换为GenerationParams
     */
    public GenerationParams toGenerationParams() {
        if (defaultGenerationParams == null) {
            return new GenerationParams();
        }
        
        GenerationParams params = new GenerationParams();
        
        params.setMode(defaultGenerationParams.getMode());
        params.setMaxTokens(defaultGenerationParams.getMaxTokens());
        params.setTemperature(defaultGenerationParams.getTemperature());
        params.setTopP(defaultGenerationParams.getTopP());
        params.setTopK(defaultGenerationParams.getTopK());
        params.setRepetitionPenalty(defaultGenerationParams.getRepetitionPenalty());
        
        return params;
    }
    
    // 内部配置类
    
    /**
     * 默认生成参数配置
     */
    public static class DefaultGenerationParams {
        private int maxTokens = 500;
        private double temperature = 0.7;
        private double topP = 0.9;
        private int topK = 50;
        private double repetitionPenalty = 1.1;
        private GenerationParams.GenerationMode mode = GenerationParams.GenerationMode.BALANCED;
        
        public int getMaxTokens() {
            return maxTokens;
        }
        
        public void setMaxTokens(int maxTokens) {
            this.maxTokens = maxTokens;
        }
        
        public double getTemperature() {
            return temperature;
        }
        
        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }
        
        public double getTopP() {
            return topP;
        }
        
        public void setTopP(double topP) {
            this.topP = topP;
        }
        
        public int getTopK() {
            return topK;
        }
        
        public void setTopK(int topK) {
            this.topK = topK;
        }
        
        public double getRepetitionPenalty() {
            return repetitionPenalty;
        }
        
        public void setRepetitionPenalty(double repetitionPenalty) {
            this.repetitionPenalty = repetitionPenalty;
        }
        
        public GenerationParams.GenerationMode getMode() {
            return mode;
        }
        
        public void setMode(GenerationParams.GenerationMode mode) {
            this.mode = mode;
        }
    }
    
    /**
     * 界面配置
     */
    public static class UIConfig {
        private String theme = "light";
        private String language = "zh_CN";
        private int windowWidth = 1200;
        private int windowHeight = 800;
        private boolean showToolBar = true;
        private boolean showStatusBar = true;
        
        public String getTheme() {
            return theme;
        }
        
        public void setTheme(String theme) {
            this.theme = theme;
        }
        
        public String getLanguage() {
            return language;
        }
        
        public void setLanguage(String language) {
            this.language = language;
        }
        
        public int getWindowWidth() {
            return windowWidth;
        }
        
        public void setWindowWidth(int windowWidth) {
            this.windowWidth = windowWidth;
        }
        
        public int getWindowHeight() {
            return windowHeight;
        }
        
        public void setWindowHeight(int windowHeight) {
            this.windowHeight = windowHeight;
        }
        
        public boolean isShowToolBar() {
            return showToolBar;
        }
        
        public void setShowToolBar(boolean showToolBar) {
            this.showToolBar = showToolBar;
        }
        
        public boolean isShowStatusBar() {
            return showStatusBar;
        }
        
        public void setShowStatusBar(boolean showStatusBar) {
            this.showStatusBar = showStatusBar;
        }
    }
    
    /**
     * 编辑器配置
     */
    public static class EditorConfig {
        private String fontFamily = "Microsoft YaHei";
        private int fontSize = 14;
        private int tabSize = 4;
        private boolean useSpacesForTabs = true;
        private boolean autoSave = true;
        private int autoSaveInterval = 60;
        private boolean showLineNumbers = false;
        private boolean wordWrap = true;
        
        public String getFontFamily() {
            return fontFamily;
        }
        
        public void setFontFamily(String fontFamily) {
            this.fontFamily = fontFamily;
        }
        
        public int getFontSize() {
            return fontSize;
        }
        
        public void setFontSize(int fontSize) {
            this.fontSize = fontSize;
        }
        
        public int getTabSize() {
            return tabSize;
        }
        
        public void setTabSize(int tabSize) {
            this.tabSize = tabSize;
        }
        
        public boolean isUseSpacesForTabs() {
            return useSpacesForTabs;
        }
        
        public void setUseSpacesForTabs(boolean useSpacesForTabs) {
            this.useSpacesForTabs = useSpacesForTabs;
        }
        
        public boolean isAutoSave() {
            return autoSave;
        }
        
        public void setAutoSave(boolean autoSave) {
            this.autoSave = autoSave;
        }
        
        public int getAutoSaveInterval() {
            return autoSaveInterval;
        }
        
        public void setAutoSaveInterval(int autoSaveInterval) {
            this.autoSaveInterval = autoSaveInterval;
        }
        
        public boolean isShowLineNumbers() {
            return showLineNumbers;
        }
        
        public void setShowLineNumbers(boolean showLineNumbers) {
            this.showLineNumbers = showLineNumbers;
        }
        
        public boolean isWordWrap() {
            return wordWrap;
        }
        
        public void setWordWrap(boolean wordWrap) {
            this.wordWrap = wordWrap;
        }
    }
    
    /**
     * 导出配置
     */
    public static class ExportConfig {
        private String defaultFormat = "txt";
        private String defaultEncoding = "UTF-8";
        private boolean includeMetadata = false;
        private boolean preserveFormatting = true;
        
        public String getDefaultFormat() {
            return defaultFormat;
        }
        
        public void setDefaultFormat(String defaultFormat) {
            this.defaultFormat = defaultFormat;
        }
        
        public String getDefaultEncoding() {
            return defaultEncoding;
        }
        
        public void setDefaultEncoding(String defaultEncoding) {
            this.defaultEncoding = defaultEncoding;
        }
        
        public boolean isIncludeMetadata() {
            return includeMetadata;
        }
        
        public void setIncludeMetadata(boolean includeMetadata) {
            this.includeMetadata = includeMetadata;
        }
        
        public boolean isPreserveFormatting() {
            return preserveFormatting;
        }
        
        public void setPreserveFormatting(boolean preserveFormatting) {
            this.preserveFormatting = preserveFormatting;
        }
    }
}
