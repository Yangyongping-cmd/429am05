package com.ailite.editor;

import com.ailite.config.AppConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 文本导出器
 * 支持多种格式的文本导出
 */
public class TextExporter {
    
    private AppConfig.ExportConfig config;
    private final Gson gson;
    
    public TextExporter() {
        this.config = new AppConfig.ExportConfig();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }
    
    public TextExporter(AppConfig.ExportConfig config) {
        this.config = config != null ? config : new AppConfig.ExportConfig();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }
    
    /**
     * 导出格式枚举
     */
    public enum ExportFormat {
        TXT("txt", "文本文档"),
        MARKDOWN("md", "Markdown文档"),
        HTML("html", "HTML文档"),
        JSON("json", "JSON格式"),
        RTF("rtf", "RTF文档");
        
        private final String extension;
        private final String description;
        
        ExportFormat(String extension, String description) {
            this.extension = extension;
            this.description = description;
        }
        
        public String getExtension() {
            return extension;
        }
        
        public String getDescription() {
            return description;
        }
        
        /**
         * 根据扩展名获取格式
         */
        public static ExportFormat fromExtension(String extension) {
            if (extension == null) return TXT;
            String ext = extension.toLowerCase().replace(".", "");
            for (ExportFormat format : values()) {
                if (format.extension.equals(ext)) {
                    return format;
                }
            }
            return TXT;
        }
    }
    
    /**
     * 导出文本到文件
     */
    public boolean export(String content, File file, ExportFormat format) throws IOException {
        Charset charset = getCharset(config.getDefaultEncoding());
        
        switch (format) {
            case TXT:
                return exportAsTxt(content, file, charset);
            case MARKDOWN:
                return exportAsMarkdown(content, file, charset);
            case HTML:
                return exportAsHtml(content, file, charset);
            case JSON:
                return exportAsJson(content, file, charset);
            case RTF:
                return exportAsRtf(content, file, charset);
            default:
                return exportAsTxt(content, file, charset);
        }
    }
    
    /**
     * 导出为TXT格式
     */
    public boolean exportAsTxt(String content, File file, Charset charset) throws IOException {
        String exportedContent = content;
        
        if (config.isIncludeMetadata()) {
            exportedContent = addMetadataHeader(content, "TXT");
        }
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), charset))) {
            writer.write(exportedContent);
        }
        
        return true;
    }
    
    /**
     * 导出为Markdown格式
     */
    public boolean exportAsMarkdown(String content, File file, Charset charset) throws IOException {
        String exportedContent = content;
        
        if (config.isIncludeMetadata()) {
            exportedContent = addMarkdownFrontMatter(content);
        }
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), charset))) {
            writer.write(exportedContent);
        }
        
        return true;
    }
    
    /**
     * 导出为HTML格式
     */
    public boolean exportAsHtml(String content, File file, Charset charset) throws IOException {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"zh-CN\">\n");
        html.append("<head>\n");
        html.append("    <meta charset=\"").append(charset.name()).append("\">\n");
        html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("    <title>导出文档</title>\n");
        html.append("    <style>\n");
        html.append("        body { font-family: 'Microsoft YaHei', sans-serif; margin: 40px; line-height: 1.8; max-width: 900px; }\n");
        html.append("        h1, h2, h3 { color: #333; border-bottom: 2px solid #eee; padding-bottom: 10px; }\n");
        html.append("        pre { background: #f4f4f4; padding: 15px; border-radius: 5px; overflow-x: auto; }\n");
        html.append("        code { background: #f4f4f4; padding: 2px 6px; border-radius: 3px; font-family: Consolas, monospace; }\n");
        html.append("        .metadata { background: #f9f9f9; padding: 15px; border-left: 4px solid #666; margin-bottom: 20px; }\n");
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        
        if (config.isIncludeMetadata()) {
            html.append("<div class=\"metadata\">\n");
            html.append("<p><strong>导出时间：</strong>").append(getCurrentTime()).append("</p>\n");
            html.append("<p><strong>格式：</strong>HTML</p>\n");
            html.append("</div>\n");
        }
        
        html.append("<div class=\"content\">\n");
        html.append(convertToHtmlContent(content));
        html.append("</div>\n");
        html.append("</body>\n");
        html.append("</html>");
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), charset))) {
            writer.write(html.toString());
        }
        
        return true;
    }
    
    /**
     * 导出为JSON格式
     */
    public boolean exportAsJson(String content, File file, Charset charset) throws IOException {
        Map<String, Object> jsonMap = new HashMap<>();
        
        jsonMap.put("content", content);
        jsonMap.put("exportTime", getCurrentTime());
        jsonMap.put("characterCount", content.length());
        jsonMap.put("lineCount", content.split("\n", -1).length);
        
        if (config.isIncludeMetadata()) {
            jsonMap.put("format", "JSON");
            jsonMap.put("exporter", "AI-Lite Text Assistant");
        }
        
        String json = gson.toJson(jsonMap);
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), charset))) {
            writer.write(json);
        }
        
        return true;
    }
    
    /**
     * 导出为RTF格式
     */
    public boolean exportAsRtf(String content, File file, Charset charset) throws IOException {
        StringBuilder rtf = new StringBuilder();
        
        rtf.append("{\\rtf1\\ansi\\ansicpg936\\deff0\\deflang1033\\deflangfe2052");
        rtf.append("{\\fonttbl{\\f0\\fmodern\\fprq1\\fcharset134 Microsoft YaHei;}}");
        rtf.append("{\\colortbl;\\red0\\green0\\blue0;}");
        rtf.append("\\viewkind4\\uc1\\pard\\lang2052\\f0\\fs24 ");
        
        String rtfContent = escapeRtf(content);
        rtfContent = rtfContent.replace("\n", "\\par ");
        rtf.append(rtfContent);
        rtf.append("}");
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.US_ASCII))) {
            writer.write(rtf.toString());
        }
        
        return true;
    }
    
    /**
     * 转义RTF特殊字符
     */
    private String escapeRtf(String content) {
        if (content == null) return "";
        
        StringBuilder sb = new StringBuilder();
        for (char c : content.toCharArray()) {
            if (c == '\\' || c == '{' || c == '}') {
                sb.append('\\').append(c);
            } else if (c > 127) {
                sb.append("\\u").append((int) c).append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
    
    /**
     * 转换内容为HTML
     */
    private String convertToHtmlContent(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        String html = content;
        
        html = html.replace("&", "&amp;");
        html = html.replace("<", "&lt;");
        html = html.replace(">", "&gt;");
        
        html = html.replace("\n\n", "</p>\n<p>");
        html = "<p>" + html + "</p>";
        
        return html;
    }
    
    /**
     * 添加元数据头部
     */
    private String addMetadataHeader(String content, String format) {
        StringBuilder header = new StringBuilder();
        header.append("========================================\n");
        header.append("AI-Lite 智能文本助手 - 导出文档\n");
        header.append("========================================\n");
        header.append("导出时间: ").append(getCurrentTime()).append("\n");
        header.append("格式: ").append(format).append("\n");
        header.append("字符数: ").append(content.length()).append("\n");
        header.append("========================================\n\n");
        header.append(content);
        return header.toString();
    }
    
    /**
     * 添加Markdown Front Matter
     */
    private String addMarkdownFrontMatter(String content) {
        StringBuilder frontMatter = new StringBuilder();
        frontMatter.append("---\n");
        frontMatter.append("title: 导出文档\n");
        frontMatter.append("date: ").append(getCurrentTime()).append("\n");
        frontMatter.append("exporter: AI-Lite Text Assistant\n");
        frontMatter.append("---\n\n");
        frontMatter.append(content);
        return frontMatter.toString();
    }
    
    /**
     * 获取当前时间
     */
    private String getCurrentTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
    
    /**
     * 获取字符集
     */
    private Charset getCharset(String encoding) {
        try {
            return Charset.forName(encoding);
        } catch (Exception e) {
            return StandardCharsets.UTF_8;
        }
    }
    
    /**
     * 根据文件扩展名自动确定导出格式
     */
    public ExportFormat detectFormat(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot == -1) {
            return ExportFormat.TXT;
        }
        String extension = name.substring(lastDot + 1).toLowerCase();
        return ExportFormat.fromExtension(extension);
    }
    
    // Getters and Setters
    public AppConfig.ExportConfig getConfig() {
        return config;
    }
    
    public void setConfig(AppConfig.ExportConfig config) {
        this.config = config != null ? config : new AppConfig.ExportConfig();
    }
}
