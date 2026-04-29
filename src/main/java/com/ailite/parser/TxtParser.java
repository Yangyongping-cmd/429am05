package com.ailite.parser;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * TXT文本解析器
 * 用于解析普通文本文件
 */
public class TxtParser implements TextParser {
    
    private final KeyInfoExtractor keyInfoExtractor;
    
    public TxtParser() {
        this.keyInfoExtractor = new KeyInfoExtractor();
    }

    @Override
    public ParseResult parse(String content) {
        BaseParseResult result = new BaseParseResult();
        
        result.setOriginalContent(content);
        result.setPlainText(content);
        
        // 提取段落
        List<String> paragraphs = extractParagraphs(content);
        result.setParagraphs(paragraphs);
        
        // 提取标题
        String title = extractTitle(content, paragraphs);
        result.setTitle(title);
        
        // 生成摘要
        String summary = generateSummary(paragraphs);
        result.setSummary(summary);
        
        // 提取关键信息
        TextParser.KeyInfo keyInfo = keyInfoExtractor.extract(content);
        result.setKeyInfo(keyInfo);
        
        // 分类文本
        TextParser.TextCategory category = categorizeText(content, paragraphs);
        result.setCategory(category);
        
        // 添加结构化数据
        result.addStructuredData("wordCount", countWords(content));
        result.addStructuredData("paragraphCount", paragraphs.size());
        result.addStructuredData("characterCount", content.length());
        
        return result;
    }

    @Override
    public ParseResult parseFile(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        
        return parse(content.toString());
    }

    @Override
    public List<String> getSupportedExtensions() {
        return Arrays.asList("txt", "text");
    }
    
    /**
     * 提取段落
     */
    private List<String> extractParagraphs(String content) {
        List<String> paragraphs = new ArrayList<>();
        
        // 按空行分割段落
        String[] parts = content.split("\n\\s*\n");
        
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.length() > 0) {
                // 合并换行符
                trimmed = trimmed.replace("\n", " ");
                paragraphs.add(trimmed);
            }
        }
        
        return paragraphs;
    }
    
    /**
     * 提取标题
     */
    private String extractTitle(String content, List<String> paragraphs) {
        // 简单策略：第一行如果较短，或者第一段
        String firstLine = content.split("\n")[0].trim();
        
        // 如果第一行较短且不是空行
        if (firstLine.length() > 0 && firstLine.length() < 50) {
            // 检查是否可能是标题
            if (isLikelyTitle(firstLine)) {
                return firstLine;
            }
        }
        
        // 否则取第一段的前50个字符
        if (!paragraphs.isEmpty()) {
            String firstPara = paragraphs.get(0);
            if (firstPara.length() > 50) {
                return firstPara.substring(0, 50) + "...";
            }
            return firstPara;
        }
        
        return "未命名文档";
    }
    
    /**
     * 检查是否可能是标题
     */
    private boolean isLikelyTitle(String line) {
        // 简单规则：没有常见的标题特征
        // 1. 不包含句号
        if (line.contains("。") || line.contains(".")) {
            return false;
        }
        
        // 2. 包含标题常用词汇
        String[] titleMarkers = {"【", "】", "标题", "第", "章", "节", "一、", "1. "};
        for (String marker : titleMarkers) {
            if (line.contains(marker)) {
                return true;
            }
        }
        
        // 3. 全角字符比例高
        int chineseCount = 0;
        for (char c : line.toCharArray()) {
            if (c >= '\u4e00' && c <= '\u9fa5') {
                chineseCount++;
            }
        }
        
        return chineseCount > line.length() * 0.5;
    }
    
    /**
     * 生成摘要
     */
    private String generateSummary(List<String> paragraphs) {
        if (paragraphs.isEmpty()) {
            return "";
        }
        
        // 简单策略：取前几段的合并
        StringBuilder summary = new StringBuilder();
        int maxLength = 200;
        
        for (String para : paragraphs) {
            if (summary.length() + para.length() <= maxLength) {
                if (summary.length() > 0) {
                    summary.append(" ");
                }
                summary.append(para);
            } else {
                // 部分添加
                int remaining = maxLength - summary.length();
                if (remaining > 20) {
                    if (summary.length() > 0) {
                        summary.append(" ");
                    }
                    summary.append(para, 0, Math.min(para.length(), remaining));
                    summary.append("...");
                }
                break;
            }
        }
        
        return summary.toString();
    }
    
    /**
     * 文本分类
     */
    private TextParser.TextCategory categorizeText(String content, List<String> paragraphs) {
        // 简单的基于关键词的分类
        
        // 技术文档关键词
        String[] techKeywords = {"代码", "程序", "函数", "类", "接口", "算法", "数据结构", "API", "框架", "库"};
        
        // 新闻关键词
        String[] newsKeywords = {"记者", "报道", "新闻", "今日", "昨日", "消息", "快讯", "本报讯", "据悉"};
        
        // 商务关键词
        String[] businessKeywords = {"公司", "企业", "市场", "投资", "合同", "协议", "项目", "合作", "商务", "业务"};
        
        // 学术关键词
        String[] academicKeywords = {"研究", "论文", "实验", "结论", "方法", "结果", "讨论", "摘要", "关键词", "参考文献"};
        
        // 统计关键词出现次数
        int techCount = countKeywords(content, techKeywords);
        int newsCount = countKeywords(content, newsKeywords);
        int businessCount = countKeywords(content, businessKeywords);
        int academicCount = countKeywords(content, academicKeywords);
        
        // 简单的分类决策
        if (academicCount >= 3) {
            return TextParser.TextCategory.ACADEMIC;
        } else if (techCount >= 3) {
            return TextParser.TextCategory.TECHNICAL_DOCUMENT;
        } else if (businessCount >= 3) {
            return TextParser.TextCategory.BUSINESS;
        } else if (newsCount >= 2) {
            return TextParser.TextCategory.NEWS;
        }
        
        // 默认：检查段落数少可能是笔记
        if (paragraphs.size() < 5) {
            return TextParser.TextCategory.NOTE;
        }
        
        return TextParser.TextCategory.PERSONAL;
    }
    
    /**
     * 统计关键词出现次数
     */
    private int countKeywords(String content, String[] keywords) {
        int count = 0;
        for (String keyword : keywords) {
            if (content.contains(keyword)) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * 统计词数
     */
    private int countWords(String content) {
        // 简单统计：汉字算一个词，英文按空格分割
        if (content == null || content.isEmpty()) {
            return 0;
        }
        
        int count = 0;
        boolean inEnglishWord = false;
        
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            
            // 汉字直接算一个词
            if (c >= '\u4e00' && c <= '\u9fa5') {
                count++;
                inEnglishWord = false;
            }
            // 英文单词
            else if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                if (!inEnglishWord) {
                    count++;
                    inEnglishWord = true;
                }
            }
            // 数字
            else if (c >= '0' && c <= '9') {
                if (!inEnglishWord) {
                    count++;
                    inEnglishWord = true;
                }
            }
            else {
                inEnglishWord = false;
            }
        }
        
        return count;
    }
}
