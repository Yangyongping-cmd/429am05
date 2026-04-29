package com.ailite.model;

import java.util.List;

/**
 * AI文本生成器接口
 * 定义轻量级AI模型的文本生成能力
 */
public interface TextGenerator {
    
    /**
     * 生成文本内容
     * @param prompt 提示词
     * @param params 生成参数
     * @return 生成的文本
     */
    String generateText(String prompt, GenerationParams params);
    
    /**
     * 润色文本
     * @param text 需要润色的原始文本
     * @param params 润色参数
     * @return 润色后的文本
     */
    String polishText(String text, GenerationParams params);
    
    /**
     * 提取文本摘要
     * @param text 原始文本
     * @param targetLength 目标摘要长度（词数）
     * @param params 生成参数
     * @return 文本摘要
     */
    String extractSummary(String text, int targetLength, GenerationParams params);
    
    /**
     * 获取模型名称
     * @return 模型名称
     */
    String getModelName();
    
    /**
     * 检查模型是否已加载
     * @return true表示模型已加载
     */
    boolean isModelLoaded();
    
    /**
     * 加载模型
     * @param modelPath 模型路径
     * @return true表示加载成功
     */
    boolean loadModel(String modelPath);
    
    /**
     * 卸载模型
     */
    void unloadModel();
}
