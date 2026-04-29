package com.ailite.parser;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 解析器工厂类
 * 用于根据文件格式创建对应的解析器
 */
public class ParserFactory {
    
    private final Map<String, TextParser> parsers;
    
    public ParserFactory() {
        this.parsers = new HashMap<>();
        registerDefaultParsers();
    }
    
    /**
     * 注册默认解析器
     */
    private void registerDefaultParsers() {
        TxtParser txtParser = new TxtParser();
        MarkdownParser markdownParser = new MarkdownParser();
        
        // 注册TXT解析器
        for (String ext : txtParser.getSupportedExtensions()) {
            parsers.put(ext.toLowerCase(), txtParser);
        }
        
        // 注册Markdown解析器
        for (String ext : markdownParser.getSupportedExtensions()) {
            parsers.put(ext.toLowerCase(), markdownParser);
        }
    }
    
    /**
     * 根据文件名获取解析器
     * @param fileName 文件名
     * @return 对应的解析器，如果没有匹配的则返回默认的TXT解析器
     */
    public TextParser getParser(String fileName) {
        String extension = getExtension(fileName);
        if (extension == null) {
            return new TxtParser();
        }
        
        TextParser parser = parsers.get(extension.toLowerCase());
        return parser != null ? parser : new TxtParser();
    }
    
    /**
     * 根据文件获取解析器
     * @param file 文件
     * @return 对应的解析器
     */
    public TextParser getParser(File file) {
        return getParser(file.getName());
    }
    
    /**
     * 注册自定义解析器
     * @param extension 文件扩展名
     * @param parser 解析器实例
     */
    public void registerParser(String extension, TextParser parser) {
        String ext = extension.toLowerCase();
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        parsers.put(ext, parser);
    }
    
    /**
     * 获取所有支持的扩展名
     * @return 支持的扩展名列表
     */
    public List<String> getSupportedExtensions() {
        List<String> extensions = new ArrayList<>(parsers.keySet());
        Collections.sort(extensions);
        return extensions;
    }
    
    /**
     * 检查是否支持指定扩展名
     * @param extension 文件扩展名
     * @return true表示支持
     */
    public boolean supportsExtension(String extension) {
        if (extension == null) return false;
        String ext = extension.toLowerCase();
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        return parsers.containsKey(ext);
    }
    
    /**
     * 获取文件扩展名
     */
    private String getExtension(String fileName) {
        if (fileName == null) return null;
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return null;
        }
        return fileName.substring(lastDot + 1);
    }
}
