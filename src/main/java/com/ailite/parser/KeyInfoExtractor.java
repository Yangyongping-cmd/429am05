package com.ailite.parser;

import java.util.*;
import java.util.regex.*;

/**
 * 关键信息提取器
 * 用于从文本中提取关键字、日期、数字、URL、邮箱等信息
 */
public class KeyInfoExtractor {
    
    /**
     * 常见停用词（用于关键词提取时过滤）
     */
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "的", "是", "在", "了", "和", "与", "或", "但", "而", "也",
        "这", "那", "有", "为", "以", "从", "到", "对", "被", "把",
        "我们", "他们", "它", "她", "他", "这个", "那个", "这些", "那些",
        "可以", "能够", "需要", "应该", "必须", "可能", "将会", "已经",
        "我", "你", "您", "他", "她", "它", "们", "吗", "呢", "啊", "吧"
    ));
    
    /**
     * 日期正则模式
     */
    private static final Pattern DATE_PATTERN = Pattern.compile(
        "(\\d{4}[-/年]\\d{1,2}[-/月]\\d{1,2}[日]?)" +
        "|(\\d{4}年\\d{1,2}月)" +
        "|(\\d{1,2}月\\d{1,2}日)"
    );
    
    /**
     * URL正则模式
     */
    private static final Pattern URL_PATTERN = Pattern.compile(
        "(https?://[\\w-]+(\\.[\\w-]+)+([\\w.,@?^=%&:/~+#-]*[\\w@?^=%&/~+#-])?)"
    );
    
    /**
     * 邮箱正则模式
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}"
    );
    
    /**
     * 数字正则模式（包含百分比、货币等）
     */
    private static final Pattern NUMBER_PATTERN = Pattern.compile(
        "\\b[+-]?\\d+(\\.\\d+)?(%)?\\b" +
        "|[一二三四五六七八九十百千万亿]+" +
        "(元|美元|欧元|英镑|人民币|%)?"
    );
    
    /**
     * 从文本中提取关键信息
     */
    public TextParser.KeyInfo extract(String text) {
        TextParser.KeyInfo keyInfo = new TextParser.KeyInfo();
        
        keyInfo.setKeywords(extractKeywords(text));
        keyInfo.setDates(extractDates(text));
        keyInfo.setNumbers(extractNumbers(text));
        keyInfo.setUrls(extractUrls(text));
        keyInfo.setEmails(extractEmails(text));
        keyInfo.setNames(extractNames(text));
        
        return keyInfo;
    }
    
    /**
     * 提取关键词
     * 使用简单的词频统计方法
     */
    private List<String> extractKeywords(String text) {
        Map<String, Integer> wordFreq = new HashMap<>();
        
        // 简单分词（按空格和标点分割）
        // 实际项目中应该使用专门的中文分词库如HanLP、Jieba等
        String[] words = text.split("[\\s，。！？；：、\"\"''（）()【】\\[\\]\\.\\,\\!\\?\\;\\:\\-\\+\\=\\*\\/\\d]+");
        
        for (String word : words) {
            if (word.length() >= 2 && !STOP_WORDS.contains(word)) {
                wordFreq.put(word, wordFreq.getOrDefault(word, 0) + 1);
            }
        }
        
        // 按频率排序
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(wordFreq.entrySet());
        entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        
        // 取前10个关键词
        List<String> keywords = new ArrayList<>();
        for (int i = 0; i < Math.min(10, entries.size()); i++) {
            keywords.add(entries.get(i).getKey());
        }
        
        return keywords;
    }
    
    /**
     * 提取日期
     */
    private List<String> extractDates(String text) {
        Set<String> dates = new LinkedHashSet<>();
        Matcher matcher = DATE_PATTERN.matcher(text);
        
        while (matcher.find()) {
            String match = matcher.group().trim();
            if (match.length() > 0) {
                dates.add(normalizeDate(match));
            }
        }
        
        return new ArrayList<>(dates);
    }
    
    /**
     * 标准化日期格式
     */
    private String normalizeDate(String date) {
        // 简单的标准化，实际项目中可以使用更完善的日期处理库
        return date
            .replace("年", "-")
            .replace("月", "-")
            .replace("日", "")
            .replace("/", "-");
    }
    
    /**
     * 提取URL
     */
    private List<String> extractUrls(String text) {
        Set<String> urls = new LinkedHashSet<>();
        Matcher matcher = URL_PATTERN.matcher(text);
        
        while (matcher.find()) {
            urls.add(matcher.group());
        }
        
        return new ArrayList<>(urls);
    }
    
    /**
     * 提取邮箱
     */
    private List<String> extractEmails(String text) {
        Set<String> emails = new LinkedHashSet<>();
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        
        while (matcher.find()) {
            emails.add(matcher.group());
        }
        
        return new ArrayList<>(emails);
    }
    
    /**
     * 提取数字
     */
    private List<String> extractNumbers(String text) {
        Set<String> numbers = new LinkedHashSet<>();
        Matcher matcher = NUMBER_PATTERN.matcher(text);
        
        while (matcher.find()) {
            String match = matcher.group();
            if (match.length() > 0 && !isStopWord(match)) {
                numbers.add(match);
            }
        }
        
        return new ArrayList<>(numbers);
    }
    
    /**
     * 提取人名（简单实现）
     * 实际项目中应该使用专门的NER（命名实体识别）库
     */
    private List<String> extractNames(String text) {
        List<String> names = new ArrayList<>();
        
        // 简单的人名识别模式：2-4个汉字，通常带有"先生"、"女士"、"教授"等称谓
        // 或者在特定上下文中
        String[] titles = {"先生", "女士", "小姐", "博士", "教授", "老师", "医生", "工程师"};
        
        for (String title : titles) {
            int index = text.indexOf(title);
            while (index != -1) {
                // 向前查找2-4个汉字
                int start = Math.max(0, index - 8);
                String context = text.substring(start, index);
                
                // 简单的模式匹配
                for (int len = 2; len <= 4; len++) {
                    if (context.length() >= len) {
                        String candidate = context.substring(context.length() - len);
                        if (isValidNameCandidate(candidate)) {
                            if (!names.contains(candidate + title)) {
                                names.add(candidate + title);
                            }
                            break;
                        }
                    }
                }
                
                index = text.indexOf(title, index + 1);
            }
        }
        
        return names;
    }
    
    /**
     * 检查是否是有效的人名候选
     */
    private boolean isValidNameCandidate(String candidate) {
        // 简单检查：都是汉字，且不是停用词
        if (candidate.length() < 2 || candidate.length() > 4) {
            return false;
        }
        
        for (char c : candidate.toCharArray()) {
            if (!isChineseChar(c)) {
                return false;
            }
        }
        
        return !STOP_WORDS.contains(candidate);
    }
    
    /**
     * 检查是否是汉字
     */
    private boolean isChineseChar(char c) {
        return c >= '\u4e00' && c <= '\u9fa5';
    }
    
    /**
     * 检查是否是停用词
     */
    private boolean isStopWord(String word) {
        return STOP_WORDS.contains(word);
    }
}
