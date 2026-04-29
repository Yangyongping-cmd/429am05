package com.ailite.model;

import java.util.*;
import java.util.regex.*;

/**
 * 轻量级文本生成器实现
 * 这是一个模拟实现，展示如何与本地AI模型对接
 * 实际使用时可以替换为真实的本地模型调用（如通过ONNX Runtime、TensorFlow Lite等）
 */
public class LiteTextGenerator implements TextGenerator {
    
    private static final String MODEL_NAME = "LiteTextModel-v1.0";
    private boolean modelLoaded = false;
    private String modelPath = null;
    
    /**
     * 常用词汇库，用于模拟文本生成
     */
    private static final String[] COMMON_WORDS = {
        "的", "是", "在", "了", "和", "与", "或", "但", "而", "也",
        "这", "那", "有", "为", "以", "从", "到", "对", "被", "把",
        "我们", "他们", "它", "她", "他", "这个", "那个", "这些", "那些",
        "可以", "能够", "需要", "应该", "必须", "可能", "将会", "已经"
    };
    
    /**
     * 连接词库
     */
    private static final String[] CONNECTORS = {
        "同时", "此外", "而且", "另外", "然而", "因此", "所以", "由此可见",
        "综上所述", "简而言之", "换句话说", "具体来说", "举例而言"
    };

    @Override
    public String generateText(String prompt, GenerationParams params) {
        if (!modelLoaded) {
            return "模型未加载，请先加载模型。";
        }
        
        // 模拟文本生成
        // 实际实现中这里会调用本地模型
        StringBuilder result = new StringBuilder();
        result.append(prompt);
        
        Random random = new Random(prompt.hashCode());
        
        // 根据温度参数调整随机性
        double temp = params.getTemperature();
        int sentenceCount = (int) (params.getMaxTokens() / 15.0);
        
        for (int i = 0; i < sentenceCount; i++) {
            if (i > 0 && random.nextDouble() < 0.3) {
                result.append(" ");
                result.append(CONNECTORS[random.nextInt(CONNECTORS.length)]);
                result.append("，");
            }
            
            int wordCount = 5 + random.nextInt(10);
            StringBuilder sentence = new StringBuilder();
            
            for (int j = 0; j < wordCount; j++) {
                if (j > 0) {
                    sentence.append("");
                }
                
                // 根据温度调整词选择
                if (random.nextDouble() < temp * 0.5) {
                    // 较高温度：更多随机
                    sentence.append(COMMON_WORDS[random.nextInt(COMMON_WORDS.length)]);
                } else {
                    // 较低温度：更规则
                    sentence.append(COMMON_WORDS[random.nextInt(5)]);
                }
            }
            
            result.append(sentence);
            result.append("。");
        }
        
        return result.toString();
    }

    @Override
    public String polishText(String text, GenerationParams params) {
        if (!modelLoaded) {
            return "模型未加载，请先加载模型。";
        }
        
        // 模拟文本润色
        // 实际实现中这里会调用本地模型进行润色
        String polished = text;
        
        // 简单的润色规则示例
        // 1. 去除多余的空格
        polished = polished.replaceAll("\\s+", " ");
        
        // 2. 统一标点符号
        polished = polished.replaceAll(",", "，");
        polished = polished.replaceAll("\\.", "。");
        polished = polished.replaceAll("!", "！");
        polished = polished.replaceAll("\\?", "？");
        
        // 3. 确保句子有适当的连接
        polished = polishSentences(polished);
        
        return polished;
    }
    
    /**
     * 简单的句子润色逻辑
     */
    private String polishSentences(String text) {
        String[] sentences = text.split("[。！？]");
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < sentences.length; i++) {
            String sentence = sentences[i].trim();
            if (sentence.isEmpty()) continue;
            
            // 确保句子以适当的词汇开头
            if (i > 0 && shouldAddConnector(sentence)) {
                Random random = new Random(text.hashCode() + i);
                if (random.nextBoolean()) {
                    result.append(CONNECTORS[random.nextInt(CONNECTORS.length)]);
                    result.append("，");
                }
            }
            
            result.append(sentence);
            result.append("。");
        }
        
        return result.toString();
    }
    
    private boolean shouldAddConnector(String sentence) {
        // 简单规则：如果句子不是以连接词开头
        for (String connector : CONNECTORS) {
            if (sentence.startsWith(connector)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String extractSummary(String text, int targetLength, GenerationParams params) {
        if (!modelLoaded) {
            return "模型未加载，请先加载模型。";
        }
        
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        // 模拟摘要提取
        // 实际实现中这里会调用本地模型进行摘要提取
        List<String> sentences = extractSentences(text);
        
        if (sentences.isEmpty()) {
            return "";
        }
        
        // 简单的摘要策略：选择重要的句子
        // 1. 包含关键词的句子更重要
        // 2. 开头和结尾的句子通常更重要
        
        List<ScoredSentence> scoredSentences = new ArrayList<>();
        
        for (int i = 0; i < sentences.size(); i++) {
            String sentence = sentences.get(i);
            double score = calculateImportance(sentence, i, sentences.size());
            scoredSentences.add(new ScoredSentence(sentence, score, i));
        }
        
        // 按分数排序
        Collections.sort(scoredSentences, (a, b) -> Double.compare(b.score, a.score));
        
        // 选择最重要的句子，按原文顺序排列
        List<ScoredSentence> selected = new ArrayList<>();
        int totalLength = 0;
        
        for (ScoredSentence ss : scoredSentences) {
            if (totalLength + ss.sentence.length() <= targetLength) {
                selected.add(ss);
                totalLength += ss.sentence.length();
            }
        }
        
        // 按原文顺序排序
        Collections.sort(selected, (a, b) -> Integer.compare(a.index, b.index));
        
        // 组合成摘要
        StringBuilder summary = new StringBuilder();
        for (ScoredSentence ss : selected) {
            summary.append(ss.sentence);
            summary.append("。");
        }
        
        return summary.length() > 0 ? summary.toString() : sentences.get(0) + "。";
    }
    
    /**
     * 提取句子
     */
    private List<String> extractSentences(String text) {
        List<String> sentences = new ArrayList<>();
        // 按标点符号分割句子
        String[] parts = text.split("[。！？；\n]+");
        
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.length() > 5) { // 过滤太短的句子
                sentences.add(trimmed);
            }
        }
        
        return sentences;
    }
    
    /**
     * 计算句子重要性分数
     */
    private double calculateImportance(String sentence, int index, int total) {
        double score = 0.0;
        
        // 位置权重：开头和结尾的句子更重要
        if (index == 0) {
            score += 0.3;
        } else if (index == total - 1) {
            score += 0.2;
        }
        
        // 长度权重：适中长度的句子更重要
        int length = sentence.length();
        if (length > 10 && length < 100) {
            score += 0.2;
        }
        
        // 关键词权重
        String[] keywords = {"重要", "关键", "主要", "核心", "首先", "其次", "最后", "总之", "因此", "所以"};
        for (String keyword : keywords) {
            if (sentence.contains(keyword)) {
                score += 0.1;
            }
        }
        
        // 数字权重：包含数字的句子可能更重要
        if (Pattern.compile("\\d+").matcher(sentence).find()) {
            score += 0.1;
        }
        
        return score;
    }
    
    /**
     * 辅助类：带分数的句子
     */
    private static class ScoredSentence {
        String sentence;
        double score;
        int index;
        
        ScoredSentence(String sentence, double score, int index) {
            this.sentence = sentence;
            this.score = score;
            this.index = index;
        }
    }

    @Override
    public String getModelName() {
        return MODEL_NAME;
    }

    @Override
    public boolean isModelLoaded() {
        return modelLoaded;
    }

    @Override
    public boolean loadModel(String modelPath) {
        // 模拟模型加载
        // 实际实现中这里会加载本地模型文件
        this.modelPath = modelPath;
        this.modelLoaded = true;
        System.out.println("模型已加载: " + MODEL_NAME);
        return true;
    }

    @Override
    public void unloadModel() {
        this.modelLoaded = false;
        this.modelPath = null;
        System.out.println("模型已卸载");
    }
    
    /**
     * 获取当前模型路径
     */
    public String getModelPath() {
        return modelPath;
    }
}
