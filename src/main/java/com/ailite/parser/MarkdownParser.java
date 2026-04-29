package com.ailite.parser;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

/**
 * Markdown文本解析器
 * 用于解析Markdown格式的文件
 */
public class MarkdownParser implements TextParser {
    
    private final KeyInfoExtractor keyInfoExtractor;
    private final TxtParser txtParser;
    
    // Markdown模式
    private static final Pattern HEADING_PATTERN = Pattern.compile("^(#{1,6})\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern CODE_BLOCK_PATTERN = Pattern.compile("```[\\s\\S]*?```");
    private static final Pattern INLINE_CODE_PATTERN = Pattern.compile("`[^`]+`");
    private static final Pattern LINK_PATTERN = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]+)\\]\\(([^)]+)\\)");
    private static final Pattern EMPHASIS_PATTERN = Pattern.compile("[*_]{1,3}([^*_]+)[*_]{1,3}");
    private static final Pattern LIST_ITEM_PATTERN = Pattern.compile("^([*+-]|\\d+\\.)\\s+(.+)$", Pattern.MULTILINE);
    private static final Pattern TABLE_PATTERN = Pattern.compile("^\\|.+\\|$\\n^\\|[\\-:|]+\\|$\\n(^\\|.+\\|$\\n?)+", Pattern.MULTILINE);
    
    public MarkdownParser() {
        this.keyInfoExtractor = new KeyInfoExtractor();
        this.txtParser = new TxtParser();
    }

    @Override
    public ParseResult parse(String content) {
        BaseParseResult result = new BaseParseResult();
        
        result.setOriginalContent(content);
        
        // 提取Markdown结构信息
        List<Heading> headings = extractHeadings(content);
        List<String> codeBlocks = extractCodeBlocks(content);
        List<Link> links = extractLinks(content);
        List<String> images = extractImages(content);
        List<ListItem> listItems = extractListItems(content);
        
        // 转换为纯文本
        String plainText = toPlainText(content);
        result.setPlainText(plainText);
        
        // 提取段落
        List<String> paragraphs = extractParagraphs(plainText);
        result.setParagraphs(paragraphs);
        
        // 提取标题（第一个一级标题或第一行）
        String title = extractTitle(content, headings);
        result.setTitle(title);
        
        // 生成摘要
        String summary = generateSummary(paragraphs);
        result.setSummary(summary);
        
        // 提取关键信息
        TextParser.KeyInfo keyInfo = keyInfoExtractor.extract(plainText);
        result.setKeyInfo(keyInfo);
        
        // 分类文本
        TextParser.TextCategory category = categorizeText(plainText, paragraphs);
        result.setCategory(category);
        
        // 添加结构化数据
        result.addStructuredData("headings", headings);
        result.addStructuredData("codeBlocks", codeBlocks);
        result.addStructuredData("links", links);
        result.addStructuredData("images", images);
        result.addStructuredData("listItems", listItems);
        result.addStructuredData("wordCount", countWords(plainText));
        result.addStructuredData("paragraphCount", paragraphs.size());
        result.addStructuredData("headingCount", headings.size());
        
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
        return Arrays.asList("md", "markdown", "mdown", "mkd");
    }
    
    /**
     * 提取标题
     */
    private List<Heading> extractHeadings(String content) {
        List<Heading> headings = new ArrayList<>();
        Matcher matcher = HEADING_PATTERN.matcher(content);
        
        while (matcher.find()) {
            int level = matcher.group(1).length();
            String text = matcher.group(2).trim();
            headings.add(new Heading(level, text, matcher.start()));
        }
        
        return headings;
    }
    
    /**
     * 提取代码块
     */
    private List<String> extractCodeBlocks(String content) {
        List<String> codeBlocks = new ArrayList<>();
        Matcher matcher = CODE_BLOCK_PATTERN.matcher(content);
        
        while (matcher.find()) {
            String code = matcher.group();
            // 去除 ``` 标记
            code = code.replaceAll("^```.*\\n", "").replaceAll("```$", "");
            codeBlocks.add(code.trim());
        }
        
        return codeBlocks;
    }
    
    /**
     * 提取链接
     */
    private List<Link> extractLinks(String content) {
        List<Link> links = new ArrayList<>();
        Matcher matcher = LINK_PATTERN.matcher(content);
        
        while (matcher.find()) {
            String text = matcher.group(1);
            String url = matcher.group(2);
            links.add(new Link(text, url));
        }
        
        return links;
    }
    
    /**
     * 提取图片
     */
    private List<String> extractImages(String content) {
        List<String> images = new ArrayList<>();
        Matcher matcher = IMAGE_PATTERN.matcher(content);
        
        while (matcher.find()) {
            String url = matcher.group(2);
            images.add(url);
        }
        
        return images;
    }
    
    /**
     * 提取列表项
     */
    private List<ListItem> extractListItems(String content) {
        List<ListItem> items = new ArrayList<>();
        Matcher matcher = LIST_ITEM_PATTERN.matcher(content);
        
        while (matcher.find()) {
            String marker = matcher.group(1);
            String text = matcher.group(2).trim();
            boolean isOrdered = Character.isDigit(marker.charAt(0));
            items.add(new ListItem(marker, text, isOrdered));
        }
        
        return items;
    }
    
    /**
     * 转换为纯文本
     */
    private String toPlainText(String content) {
        String plain = content;
        
        // 移除代码块（保留内容？或者移除？这里选择移除）
        plain = CODE_BLOCK_PATTERN.matcher(plain).replaceAll("");
        
        // 移除图片标记
        plain = IMAGE_PATTERN.matcher(plain).replaceAll("$1");
        
        // 转换链接为文本
        plain = LINK_PATTERN.matcher(plain).replaceAll("$1");
        
        // 移除行内代码标记
        plain = removeInlineCodeMarkers(plain);
        
        // 移除强调标记
        plain = EMPHASIS_PATTERN.matcher(plain).replaceAll("$1");
        
        // 移除标题标记
        plain = HEADING_PATTERN.matcher(plain).replaceAll("$2");
        
        // 移除列表标记
        plain = LIST_ITEM_PATTERN.matcher(plain).replaceAll("$2");
        
        // 移除表格（复杂处理）
        plain = TABLE_PATTERN.matcher(plain).replaceAll("");
        
        // 清理多余的空白
        plain = plain.replaceAll("\n{3,}", "\n\n");
        
        return plain.trim();
    }
    
    /**
     * 移除行内代码标记（Java 8兼容方式）
     */
    private String removeInlineCodeMarkers(String text) {
        java.util.regex.Matcher matcher = INLINE_CODE_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        
        while (matcher.find()) {
            String matched = matcher.group();
            String replacement = matched.replace("`", "");
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * 提取段落
     */
    private List<String> extractParagraphs(String content) {
        List<String> paragraphs = new ArrayList<>();
        
        String[] parts = content.split("\n\\s*\n");
        
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.length() > 0) {
                // 排除标题行 (# 开头)
                if (!trimmed.matches("^#{1,6}\\s+.*$") && 
                    !trimmed.matches("^[*\\-+]\\s+.*$") &&
                    !trimmed.matches("^\\d+\\.\\s+.*$")) {
                    trimmed = trimmed.replace("\n", " ");
                    paragraphs.add(trimmed);
                }
            }
        }
        
        return paragraphs;
    }
    
    /**
     * 提取标题
     */
    private String extractTitle(String content, List<Heading> headings) {
        // 首先找一级标题
        for (Heading heading : headings) {
            if (heading.level == 1) {
                return heading.text;
            }
        }
        
        // 然后找二级标题
        for (Heading heading : headings) {
            if (heading.level == 2) {
                return heading.text;
            }
        }
        
        // 否则用第一行
        String firstLine = content.split("\n")[0].trim();
        if (firstLine.length() > 0) {
            // 移除标题标记
            firstLine = firstLine.replaceAll("^#+\\s*", "");
            return firstLine;
        }
        
        return "未命名文档";
    }
    
    /**
     * 生成摘要
     */
    private String generateSummary(List<String> paragraphs) {
        if (paragraphs.isEmpty()) {
            return "";
        }
        
        StringBuilder summary = new StringBuilder();
        int maxLength = 200;
        
        for (String para : paragraphs) {
            if (summary.length() + para.length() <= maxLength) {
                if (summary.length() > 0) {
                    summary.append(" ");
                }
                summary.append(para);
            } else {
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
        String[] techKeywords = {"代码", "程序", "函数", "类", "接口", "算法", "数据结构", "API", "框架", "库", "安装", "配置", "使用"};
        
        // 博客关键词
        String[] blogKeywords = {"博客", "随笔", "感想", "思考", "总结", "分享", "心得", "体验"};
        
        // 统计关键词出现次数
        int techCount = countKeywords(content, techKeywords);
        int blogCount = countKeywords(content, blogKeywords);
        
        if (techCount >= 4) {
            return TextParser.TextCategory.TECHNICAL_DOCUMENT;
        } else if (blogCount >= 2) {
            return TextParser.TextCategory.BLOG;
        }
        
        if (paragraphs.size() < 5) {
            return TextParser.TextCategory.NOTE;
        }
        
        return TextParser.TextCategory.PERSONAL;
    }
    
    private int countKeywords(String content, String[] keywords) {
        int count = 0;
        for (String keyword : keywords) {
            if (content.contains(keyword)) {
                count++;
            }
        }
        return count;
    }
    
    private int countWords(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        
        int count = 0;
        boolean inEnglishWord = false;
        
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            
            if (c >= '\u4e00' && c <= '\u9fa5') {
                count++;
                inEnglishWord = false;
            }
            else if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                if (!inEnglishWord) {
                    count++;
                    inEnglishWord = true;
                }
            }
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
    
    // 辅助类
    public static class Heading {
        public int level;
        public String text;
        public int position;
        
        public Heading(int level, String text, int position) {
            this.level = level;
            this.text = text;
            this.position = position;
        }
    }
    
    public static class Link {
        public String text;
        public String url;
        
        public Link(String text, String url) {
            this.text = text;
            this.url = url;
        }
    }
    
    public static class ListItem {
        public String marker;
        public String text;
        public boolean isOrdered;
        
        public ListItem(String marker, String text, boolean isOrdered) {
            this.marker = marker;
            this.text = text;
            this.isOrdered = isOrdered;
        }
    }
}
