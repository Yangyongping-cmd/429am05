package com.ailite.parser;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 文本解析器接口
 * 定义多格式文本解析的能力
 */
public interface TextParser {
    
    /**
     * 解析文本内容
     * @param content 原始文本内容
     * @return 解析结果
     */
    ParseResult parse(String content);
    
    /**
     * 从文件解析
     * @param file 文本文件
     * @return 解析结果
     * @throws IOException 文件读取错误
     */
    ParseResult parseFile(File file) throws IOException;
    
    /**
     * 获取支持的文件扩展名
     * @return 支持的扩展名列表
     */
    List<String> getSupportedExtensions();
    
    /**
     * 检查是否支持指定扩展名
     * @param extension 文件扩展名
     * @return true表示支持
     */
    default boolean supportsExtension(String extension) {
        if (extension == null) return false;
        String ext = extension.toLowerCase();
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        return getSupportedExtensions().contains(ext);
    }
    
    /**
     * 解析结果接口
     */
    interface ParseResult {
        /**
         * 获取原始文本内容
         */
        String getOriginalContent();
        
        /**
         * 获取解析后的纯文本（去除格式标记）
         */
        String getPlainText();
        
        /**
         * 获取结构化数据
         */
        Map<String, Object> getStructuredData();
        
        /**
         * 获取提取的关键信息
         */
        KeyInfo getKeyInfo();
        
        /**
         * 获取文档标题
         */
        String getTitle();
        
        /**
         * 获取文档摘要
         */
        String getSummary();
        
        /**
         * 获取段落列表
         */
        List<String> getParagraphs();
        
        /**
         * 获取文本分类
         */
        TextCategory getCategory();
    }
    
    /**
     * 关键信息类
     */
    class KeyInfo {
        private List<String> keywords;
        private List<String> names;
        private List<String> dates;
        private List<String> numbers;
        private List<String> urls;
        private List<String> emails;
        
        // Getters and Setters
        public List<String> getKeywords() {
            return keywords;
        }
        
        public void setKeywords(List<String> keywords) {
            this.keywords = keywords;
        }
        
        public List<String> getNames() {
            return names;
        }
        
        public void setNames(List<String> names) {
            this.names = names;
        }
        
        public List<String> getDates() {
            return dates;
        }
        
        public void setDates(List<String> dates) {
            this.dates = dates;
        }
        
        public List<String> getNumbers() {
            return numbers;
        }
        
        public void setNumbers(List<String> numbers) {
            this.numbers = numbers;
        }
        
        public List<String> getUrls() {
            return urls;
        }
        
        public void setUrls(List<String> urls) {
            this.urls = urls;
        }
        
        public List<String> getEmails() {
            return emails;
        }
        
        public void setEmails(List<String> emails) {
            this.emails = emails;
        }
    }
    
    /**
     * 文本分类枚举
     */
    enum TextCategory {
        /** 技术文档 */
        TECHNICAL_DOCUMENT,
        /** 日常笔记 */
        NOTE,
        /** 新闻文章 */
        NEWS,
        /** 博客文章 */
        BLOG,
        /** 学术论文 */
        ACADEMIC,
        /** 商务文档 */
        BUSINESS,
        /** 个人文档 */
        PERSONAL,
        /** 未知类型 */
        UNKNOWN
    }
}
