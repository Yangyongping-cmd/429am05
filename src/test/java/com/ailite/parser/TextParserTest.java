package com.ailite.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * 文本解析器测试类
 */
public class TextParserTest {
    
    private TxtParser txtParser;
    private MarkdownParser mdParser;
    private ParserFactory parserFactory;
    
    @BeforeEach
    void setUp() {
        txtParser = new TxtParser();
        mdParser = new MarkdownParser();
        parserFactory = new ParserFactory();
    }
    
    @Test
    void testSupportedExtensions() {
        List<String> txtExtensions = txtParser.getSupportedExtensions();
        assertTrue(txtExtensions.contains("txt"));
        assertTrue(txtExtensions.contains("text"));
        
        List<String> mdExtensions = mdParser.getSupportedExtensions();
        assertTrue(mdExtensions.contains("md"));
        assertTrue(mdExtensions.contains("markdown"));
    }
    
    @Test
    void testSupportsExtension() {
        assertTrue(txtParser.supportsExtension("txt"));
        assertTrue(txtParser.supportsExtension(".TXT"));
        assertFalse(txtParser.supportsExtension("md"));
        
        assertTrue(mdParser.supportsExtension("md"));
        assertTrue(mdParser.supportsExtension("MARKDOWN"));
    }
    
    @Test
    void testSimpleTextParsing() {
        String content = "这是第一段落。\n\n这是第二段落。";
        
        TextParser.ParseResult result = txtParser.parse(content);
        
        assertEquals(content, result.getOriginalContent());
        assertNotNull(result.getPlainText());
        assertNotNull(result.getParagraphs());
        assertEquals(2, result.getParagraphs().size());
    }
    
    @Test
    void testTitleExtraction() {
        String content = "这是标题\n\n这是正文内容的第一个段落。\n\n这是第二个段落。";
        
        TextParser.ParseResult result = txtParser.parse(content);
        
        assertEquals("这是标题", result.getTitle());
    }
    
    @Test
    void testSummaryGeneration() {
        StringBuilder longContent = new StringBuilder();
        longContent.append("第一段：这是关于人工智能的介绍。人工智能是计算机科学的一个重要分支。");
        longContent.append("\n\n");
        longContent.append("第二段：AI的应用非常广泛。从自动驾驶到智能助手，从医疗诊断到金融分析。");
        longContent.append("\n\n");
        longContent.append("第三段：未来的发展前景非常广阔。我们期待AI为人类带来更多便利。");
        
        TextParser.ParseResult result = txtParser.parse(longContent.toString());
        
        assertNotNull(result.getSummary());
        assertFalse(result.getSummary().isEmpty());
    }
    
    @Test
    void testKeyInfoExtraction() {
        String content = "张三先生在2024-01-15发布了一篇文章。联系方式：test@example.com，" +
            "访问网址：https://www.example.com。价格是99.99元。";
        
        TextParser.ParseResult result = txtParser.parse(content);
        TextParser.KeyInfo keyInfo = result.getKeyInfo();
        
        assertNotNull(keyInfo);
        
        List<String> dates = keyInfo.getDates();
        assertFalse(dates.isEmpty());
        
        List<String> emails = keyInfo.getEmails();
        assertTrue(emails.contains("test@example.com"));
        
        List<String> urls = keyInfo.getUrls();
        assertTrue(urls.contains("https://www.example.com"));
    }
    
    @Test
    void testTextCategorization() {
        String technicalContent = "这个代码实现了一个算法。函数的参数是int类型。类的接口定义如下。API文档说明。";
        
        TextParser.ParseResult result = txtParser.parse(technicalContent);
        
        // 应该被分类为技术文档或类似的
        assertNotNull(result.getCategory());
        System.out.println("Category: " + result.getCategory());
    }
    
    @Test
    void testMarkdownHeadingExtraction() {
        String markdown = "# 一级标题\n\n## 二级标题\n\n### 三级标题\n\n正文内容。";
        
        TextParser.ParseResult result = mdParser.parse(markdown);
        
        assertEquals("一级标题", result.getTitle());
        assertEquals(4, result.getParagraphs().size());
    }
    
    @Test
    void testMarkdownLinkExtraction() {
        String markdown = "这是[链接文本](https://example.com)的示例。";
        
        TextParser.ParseResult result = mdParser.parse(markdown);
        
        // 链接应该被提取到结构化数据中
        assertNotNull(result.getStructuredData());
        assertTrue(result.getStructuredData().containsKey("links"));
    }
    
    @Test
    void testParserFactory() {
        assertNotNull(parserFactory);
        
        TextParser txtParserFromFactory = parserFactory.getParser("document.txt");
        assertNotNull(txtParserFromFactory);
        assertTrue(txtParserFromFactory.supportsExtension("txt"));
        
        TextParser mdParserFromFactory = parserFactory.getParser("notes.md");
        assertNotNull(mdParserFromFactory);
        assertTrue(mdParserFromFactory.supportsExtension("md"));
    }
    
    @Test
    void testParserFactorySupportedExtensions() {
        List<String> extensions = parserFactory.getSupportedExtensions();
        
        assertFalse(extensions.isEmpty());
        assertTrue(extensions.contains("txt"));
        assertTrue(extensions.contains("md"));
    }
    
    @Test
    void testEmptyContent() {
        TextParser.ParseResult result = txtParser.parse("");
        
        assertEquals("", result.getOriginalContent());
        assertEquals("", result.getPlainText());
        assertEquals(0, result.getParagraphs().size());
        assertEquals("未命名文档", result.getTitle());
    }
    
    @Test
    void testWordCount() {
        StringBuilder content = new StringBuilder();
        content.append("这是一个测试。"); // 5个中文词
        content.append("This is a test."); // 4个英文词
        
        TextParser.ParseResult result = txtParser.parse(content.toString());
        
        assertNotNull(result.getStructuredData());
        System.out.println("Word count: " + result.getStructuredData().get("wordCount"));
    }
}
