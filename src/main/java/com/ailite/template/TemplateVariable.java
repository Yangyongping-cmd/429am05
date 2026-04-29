package com.ailite.template;

/**
 * 模板变量
 */
public class TemplateVariable {
    
    public enum VariableType {
        TEXT,          
        DATE,          
        NUMBER,        
        EMAIL,         
        PHONE,         
        MULTI_LINE     
    }
    
    private String name;
    private String description;
    private boolean required;
    private String defaultValue;
    private VariableType type;
    private String value;
    
    public TemplateVariable() {
        this.type = VariableType.TEXT;
        this.required = true;
    }
    
    public TemplateVariable(String name, String description, boolean required) {
        this.name = name;
        this.description = description;
        this.required = required;
        this.type = VariableType.TEXT;
    }
    
    public TemplateVariable(String name, String description, boolean required, VariableType type) {
        this.name = name;
        this.description = description;
        this.required = required;
        this.type = type;
    }
    
    /**
     * 检查是否已填充值
     */
    public boolean isFilled() {
        if (!required) {
            return true;
        }
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * 获取实际值（带默认值）
     */
    public String getActualValue() {
        if (value != null && !value.isEmpty()) {
            return value;
        }
        if (defaultValue != null) {
            return defaultValue;
        }
        return "";
    }
    
    // Getters and Setters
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
    
    public boolean isRequired() {
        return required;
    }
    
    public void setRequired(boolean required) {
        this.required = required;
    }
    
    public String getDefaultValue() {
        return defaultValue;
    }
    
    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
    
    public VariableType getType() {
        return type;
    }
    
    public void setType(VariableType type) {
        this.type = type;
    }
    
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
}
