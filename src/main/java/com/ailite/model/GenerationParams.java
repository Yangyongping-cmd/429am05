package com.ailite.model;

/**
 * 文本生成参数配置类
 * 用于控制AI模型生成文本的各种参数
 */
public class GenerationParams {
    
    /**
     * 最大生成长度（token数）
     */
    private int maxTokens = 500;
    
    /**
     * 温度参数 - 控制生成文本的随机性（0.0-2.0）
     * 较低的值使输出更确定，较高的值使输出更随机
     */
    private double temperature = 0.7;
    
    /**
     * Top-p采样参数（0.0-1.0）
     * 只考虑累计概率超过此值的最小token集合
     */
    private double topP = 0.9;
    
    /**
     * Top-k采样参数
     * 只考虑概率最高的k个token
     */
    private int topK = 50;
    
    /**
     * 重复惩罚参数
     * 用于减少生成文本中的重复内容
     */
    private double repetitionPenalty = 1.1;
    
    /**
     * 停止序列
     * 当生成到这些序列时停止生成
     */
    private String[] stopSequences = {};
    
    /**
     * 生成模式
     */
    private GenerationMode mode = GenerationMode.BALANCED;
    
    /**
     * 生成模式枚举
     */
    public enum GenerationMode {
        /** 创意模式 - 更随机，适合创作 */
        CREATIVE,
        /** 平衡模式 - 默认设置 */
        BALANCED,
        /** 精确模式 - 更确定，适合结构化内容 */
        PRECISE,
        /** 摘要模式 - 优化摘要提取 */
        SUMMARY
    }
    
    public GenerationParams() {
    }
    
    /**
     * 根据预设模式创建参数
     */
    public GenerationParams(GenerationMode mode) {
        this.mode = mode;
        applyModePreset();
    }
    
    /**
     * 应用预设模式的参数
     */
    private void applyModePreset() {
        switch (mode) {
            case CREATIVE:
                temperature = 1.2;
                topP = 0.95;
                topK = 100;
                break;
            case BALANCED:
                temperature = 0.7;
                topP = 0.9;
                topK = 50;
                break;
            case PRECISE:
                temperature = 0.3;
                topP = 0.8;
                topK = 20;
                break;
            case SUMMARY:
                temperature = 0.5;
                topP = 0.85;
                topK = 30;
                maxTokens = 200;
                break;
        }
    }
    
    // Getters and Setters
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
        this.temperature = Math.max(0.0, Math.min(2.0, temperature));
    }
    
    public double getTopP() {
        return topP;
    }
    
    public void setTopP(double topP) {
        this.topP = Math.max(0.0, Math.min(1.0, topP));
    }
    
    public int getTopK() {
        return topK;
    }
    
    public void setTopK(int topK) {
        this.topK = Math.max(1, topK);
    }
    
    public double getRepetitionPenalty() {
        return repetitionPenalty;
    }
    
    public void setRepetitionPenalty(double repetitionPenalty) {
        this.repetitionPenalty = Math.max(1.0, repetitionPenalty);
    }
    
    public String[] getStopSequences() {
        return stopSequences;
    }
    
    public void setStopSequences(String[] stopSequences) {
        this.stopSequences = stopSequences;
    }
    
    public GenerationMode getMode() {
        return mode;
    }
    
    public void setMode(GenerationMode mode) {
        this.mode = mode;
        applyModePreset();
    }
    
    @Override
    public String toString() {
        return "GenerationParams{" +
                "maxTokens=" + maxTokens +
                ", temperature=" + temperature +
                ", topP=" + topP +
                ", topK=" + topK +
                ", repetitionPenalty=" + repetitionPenalty +
                ", mode=" + mode +
                '}';
    }
}
