package com.ailite.template;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

/**
 * 模板管理器
 * 负责模板的加载、保存、使用等管理功能
 */
public class TemplateManager {
    
    private static final String TEMPLATES_FILE = "templates.json";
    private static final String CUSTOM_TEMPLATES_DIR = "custom_templates";
    
    private List<Template> templates;
    private Map<String, Template> templateMap;
    private Gson gson;
    private String dataDir;
    
    public TemplateManager() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.templates = new ArrayList<>();
        this.templateMap = new HashMap<>();
        this.dataDir = System.getProperty("user.home") + File.separator + ".ailite";
        
        initialize();
    }
    
    private void initialize() {
        templates.addAll(PresetTemplates.getAllPresets());
        
        for (Template template : templates) {
            templateMap.put(template.getId(), template);
        }
        
        loadCustomTemplates();
    }
    
    /**
     * 加载自定义模板
     */
    private void loadCustomTemplates() {
        File customDir = new File(dataDir, CUSTOM_TEMPLATES_DIR);
        if (!customDir.exists()) {
            return;
        }
        
        File[] files = customDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) {
            return;
        }
        
        for (File file : files) {
            try {
                Template template = loadTemplateFromFile(file);
                if (template != null && !templateMap.containsKey(template.getId())) {
                    templates.add(template);
                    templateMap.put(template.getId(), template);
                }
            } catch (Exception e) {
                System.err.println("加载模板失败: " + file.getName());
            }
        }
    }
    
    private Template loadTemplateFromFile(File file) throws IOException {
        try (Reader reader = new InputStreamReader(new FileInputStream(file), "UTF-8")) {
            return gson.fromJson(reader, Template.class);
        }
    }
    
    /**
     * 根据ID获取模板
     */
    public Template getTemplate(String id) {
        return templateMap.get(id);
    }
    
    /**
     * 获取所有模板
     */
    public List<Template> getAllTemplates() {
        return new ArrayList<>(templates);
    }
    
    /**
     * 根据分类获取模板
     */
    public List<Template> getTemplatesByCategory(String category) {
        List<Template> result = new ArrayList<>();
        for (Template template : templates) {
            if (category.equals(template.getCategory())) {
                result.add(template);
            }
        }
        return result;
    }
    
    /**
     * 搜索模板
     */
    public List<Template> searchTemplates(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return getAllTemplates();
        }
        
        String lowerKeyword = keyword.toLowerCase();
        List<Template> result = new ArrayList<>();
        
        for (Template template : templates) {
            if (template.getName().toLowerCase().contains(lowerKeyword) ||
                (template.getDescription() != null && 
                 template.getDescription().toLowerCase().contains(lowerKeyword)) ||
                (template.getCategory() != null && 
                 template.getCategory().toLowerCase().contains(lowerKeyword))) {
                result.add(template);
            }
        }
        
        return result;
    }
    
    /**
     * 获取收藏的模板
     */
    public List<Template> getFavoriteTemplates() {
        List<Template> result = new ArrayList<>();
        for (Template template : templates) {
            if (template.isFavorite()) {
                result.add(template);
            }
        }
        return result;
    }
    
    /**
     * 切换收藏状态
     */
    public boolean toggleFavorite(String templateId) {
        Template template = templateMap.get(templateId);
        if (template != null) {
            template.setFavorite(!template.isFavorite());
            saveTemplate(template);
            return template.isFavorite();
        }
        return false;
    }
    
    /**
     * 使用模板（填充变量）
     */
    public String applyTemplate(Template template, Map<String, String> values) {
        if (template == null || template.getContent() == null) {
            return "";
        }
        
        String result = template.getContent();
        
        for (TemplateVariable variable : template.getVariables()) {
            String placeholder = "{{" + variable.getName();
            
            String value = values.get(variable.getName());
            if (value == null) {
                value = variable.getDefaultValue();
            }
            if (value == null) {
                value = "";
            }
            
            int start = 0;
            while (true) {
                int pos = result.indexOf(placeholder, start);
                if (pos == -1) {
                    break;
                }
                
                int endPos = result.indexOf("}}", pos);
                if (endPos == -1) {
                    break;
                }
                
                String toReplace = result.substring(pos, endPos + 2);
                result = result.substring(0, pos) + value + result.substring(endPos + 2);
                start = pos + value.length();
            }
        }
        
        template.incrementUsage();
        saveTemplate(template);
        
        return result;
    }
    
    /**
     * 快速使用模板（只填关键变量）
     */
    public String quickApply(Template template, String... keyValues) {
        if (template == null || keyValues == null || keyValues.length == 0) {
            return template != null ? template.getContent() : "";
        }
        
        Map<String, String> values = new HashMap<>();
        List<TemplateVariable> requiredVars = new ArrayList<>();
        
        for (TemplateVariable var : template.getVariables()) {
            if (var.isRequired()) {
                requiredVars.add(var);
            }
        }
        
        for (int i = 0; i < Math.min(requiredVars.size(), keyValues.length); i++) {
            values.put(requiredVars.get(i).getName(), keyValues[i]);
        }
        
        return applyTemplate(template, values);
    }
    
    /**
     * 创建自定义模板
     */
    public Template createCustomTemplate(String name, String content, String category, String description) {
        String id = "custom_" + System.currentTimeMillis();
        
        Template template = new Template(id, name, content);
        template.setCategory(category != null ? category : "自定义");
        template.setDescription(description);
        template.extractVariables();
        
        templates.add(template);
        templateMap.put(id, template);
        
        saveTemplate(template);
        
        return template;
    }
    
    /**
     * 保存模板到文件
     */
    private void saveTemplate(Template template) {
        try {
            File customDir = new File(dataDir, CUSTOM_TEMPLATES_DIR);
            if (!customDir.exists()) {
                customDir.mkdirs();
            }
            
            File file = new File(customDir, template.getId() + ".json");
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
                gson.toJson(template, writer);
            }
        } catch (Exception e) {
            System.err.println("保存模板失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除自定义模板
     */
    public boolean deleteTemplate(String id) {
        Template template = templateMap.get(id);
        if (template == null) {
            return false;
        }
        
        if (id.startsWith("custom_")) {
            File customDir = new File(dataDir, CUSTOM_TEMPLATES_DIR);
            File file = new File(customDir, id + ".json");
            if (file.exists()) {
                file.delete();
            }
        }
        
        templates.remove(template);
        templateMap.remove(id);
        
        return true;
    }
    
    /**
     * 获取常用模板（按使用次数排序）
     */
    public List<Template> getFrequentlyUsed(int limit) {
        List<Template> sorted = new ArrayList<>(templates);
        sorted.sort((a, b) -> Integer.compare(b.getUsageCount(), a.getUsageCount()));
        
        if (sorted.size() > limit) {
            return sorted.subList(0, limit);
        }
        return sorted;
    }
    
    /**
     * 获取最近使用的模板
     */
    public List<Template> getRecentlyUsed(int limit) {
        List<Template> used = new ArrayList<>();
        for (Template template : templates) {
            if (template.getLastUsedAt() > 0) {
                used.add(template);
            }
        }
        
        used.sort((a, b) -> Long.compare(b.getLastUsedAt(), a.getLastUsedAt()));
        
        if (used.size() > limit) {
            return used.subList(0, limit);
        }
        return used;
    }
    
    /**
     * 获取所有分类
     */
    public Set<String> getAllCategories() {
        Set<String> categories = new LinkedHashSet<>();
        for (String cat : PresetTemplates.Category.getAllCategories()) {
            categories.add(cat);
        }
        for (Template template : templates) {
            if (template.getCategory() != null) {
                categories.add(template.getCategory());
            }
        }
        return categories;
    }
}
