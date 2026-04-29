package com.ailite.parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 基础解析结果实现类
 */
public class BaseParseResult implements TextParser.ParseResult {
    
    private String originalContent;
    private String plainText;
    private Map<String, Object> structuredData;
    private TextParser.KeyInfo keyInfo;
    private String title;
    private String summary;
    private List<String> paragraphs;
    private TextParser.TextCategory category;
    
    public BaseParseResult() {
        this.structuredData = new HashMap<>();
        this.keyInfo = new TextParser.KeyInfo();
        this.paragraphs = new ArrayList<>();
        this.category = TextParser.TextCategory.UNKNOWN;
    }
    
    @Override
    public String getOriginalContent() {
        return originalContent;
    }
    
    public void setOriginalContent(String originalContent) {
        this.originalContent = originalContent;
    }
    
    @Override
    public String getPlainText() {
        return plainText;
    }
    
    public void setPlainText(String plainText) {
        this.plainText = plainText;
    }
    
    @Override
    public Map<String, Object> getStructuredData() {
        return structuredData;
    }
    
    public void setStructuredData(Map<String, Object> structuredData) {
        this.structuredData = structuredData;
    }
    
    @Override
    public TextParser.KeyInfo getKeyInfo() {
        return keyInfo;
    }
    
    public void setKeyInfo(TextParser.KeyInfo keyInfo) {
        this.keyInfo = keyInfo;
    }
    
    @Override
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    @Override
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    @Override
    public List<String> getParagraphs() {
        return paragraphs;
    }
    
    public void setParagraphs(List<String> paragraphs) {
        this.paragraphs = paragraphs;
    }
    
    @Override
    public TextParser.TextCategory getCategory() {
        return category;
    }
    
    public void setCategory(TextParser.TextCategory category) {
        this.category = category;
    }
    
    /**
     * 添加结构化数据
     */
    public void addStructuredData(String key, Object value) {
        this.structuredData.put(key, value);
    }
}
