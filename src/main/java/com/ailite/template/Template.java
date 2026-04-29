package com.ailite.template;

import java.util.ArrayList;
import java.util.List;

/**
 * 模板定义
 */
public class Template {
    
    private String id;
    private String name;
    private String description;
    private String category;
    private String content;
    private List<TemplateVariable> variables;
    private String icon;
    private int usageCount;
    private boolean isFavorite;
    private long createdAt;
    private long lastUsedAt;
    
    public Template() {
        this.variables = new ArrayList<>();
        this.createdAt = System.currentTimeMillis();
        this.usageCount = 0;
        this.isFavorite = false;
    }
    
    public Template(String id, String name, String content) {
        this();
        this.id = id;
        this.name = name;
        this.content = content;
    }
    
    /**
     * 从内容自动提取变量
     * 变量格式: {{变量名:描述}} 或 {{变量名}}
     */
    public void extractVariables() {
        if (content == null || content.isEmpty()) {
            return;
        }
        
        variables.clear();
        
        String regex = "\\{\\{([^}]+)\\}\\}";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String fullMatch = matcher.group(1);
            String name;
            String description = "";
            boolean required = true;
            String defaultValue = null;
            
            int colonIndex = fullMatch.indexOf(':');
            if (colonIndex > 0) {
                name = fullMatch.substring(0, colonIndex).trim();
                description = fullMatch.substring(colonIndex + 1).trim();
                
                int questionIndex = name.indexOf('?');
                if (questionIndex > 0) {
                    name = name.substring(0, questionIndex).trim();
                    required = false;
                    if (questionIndex + 1 < name.length()) {
                        defaultValue = name.substring(questionIndex + 1).trim();
                    }
                }
            } else {
                name = fullMatch.trim();
            }
            
            if (!name.isEmpty() && !hasVariable(name)) {
                TemplateVariable var = new TemplateVariable(name, description, required);
                var.setDefaultValue(defaultValue);
                variables.add(var);
            }
        }
    }
    
    /**
     * 检查是否已有同名变量
     */
    private boolean hasVariable(String name) {
        for (TemplateVariable var : variables) {
            if (var.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 增加使用计数
     */
    public void incrementUsage() {
        this.usageCount++;
        this.lastUsedAt = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public List<TemplateVariable> getVariables() {
        return variables;
    }
    
    public void setVariables(List<TemplateVariable> variables) {
        this.variables = variables;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public void setIcon(String icon) {
        this.icon = icon;
    }
    
    public int getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }
    
    public boolean isFavorite() {
        return isFavorite;
    }
    
    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public long getLastUsedAt() {
        return lastUsedAt;
    }
}
