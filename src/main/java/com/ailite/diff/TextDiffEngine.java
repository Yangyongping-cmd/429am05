package com.ailite.diff;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本差异引擎
 * 使用 Myers 差分算法计算文本差异
 */
public class TextDiffEngine {
    
    public enum DiffType {
        UNCHANGED,  
        ADDED,      
        DELETED,    
        MODIFIED    
    }
    
    /**
     * 行级差异比较
     */
    public List<DiffLine> compareLines(String original, String modified) {
        String[] originalLines = splitLines(original);
        String[] modifiedLines = splitLines(modified);
        
        return compareLines(originalLines, modifiedLines);
    }
    
    /**
     * 行级差异比较（数组形式）
     */
    public List<DiffLine> compareLines(String[] original, String[] modified) {
        int m = original.length;
        int n = modified.length;
        
        int[][] dp = new int[m + 1][n + 1];
        
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (original[i].equals(modified[j])) {
                    dp[i][j] = dp[i + 1][j + 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
                }
            }
        }
        
        List<DiffLine> diffs = new ArrayList<>();
        int i = 0, j = 0;
        
        while (i < m || j < n) {
            if (i < m && j < n && original[i].equals(modified[j])) {
                diffs.add(new DiffLine(DiffType.UNCHANGED, original[i], j));
                i++;
                j++;
            } else if (j < n && (i >= m || dp[i][j + 1] >= dp[i + 1][j])) {
                diffs.add(new DiffLine(DiffType.ADDED, modified[j], j));
                j++;
            } else if (i < m) {
                diffs.add(new DiffLine(DiffType.DELETED, original[i], -1));
                i++;
            }
        }
        
        return mergeModifiedDiffs(diffs);
    }
    
    /**
     * 单词级差异比较
     */
    public List<DiffWord> compareWords(String original, String modified) {
        String[] originalWords = splitWords(original);
        String[] modifiedWords = splitWords(modified);
        
        List<DiffWord> diffs = new ArrayList<>();
        int m = originalWords.length;
        int n = modifiedWords.length;
        
        int[][] dp = new int[m + 1][n + 1];
        
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (originalWords[i].equals(modifiedWords[j])) {
                    dp[i][j] = dp[i + 1][j + 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
                }
            }
        }
        
        int i = 0, j = 0;
        while (i < m || j < n) {
            if (i < m && j < n && originalWords[i].equals(modifiedWords[j])) {
                diffs.add(new DiffWord(DiffType.UNCHANGED, originalWords[i]));
                i++;
                j++;
            } else if (j < n && (i >= m || dp[i][j + 1] >= dp[i + 1][j])) {
                diffs.add(new DiffWord(DiffType.ADDED, modifiedWords[j]));
                j++;
            } else if (i < m) {
                diffs.add(new DiffWord(DiffType.DELETED, originalWords[i]));
                i++;
            }
        }
        
        return diffs;
    }
    
    /**
     * 字符级差异比较
     */
    public List<DiffChar> compareChars(String original, String modified) {
        List<DiffChar> diffs = new ArrayList<>();
        
        char[] originalChars = original.toCharArray();
        char[] modifiedChars = modified.toCharArray();
        
        int m = originalChars.length;
        int n = modifiedChars.length;
        
        int[][] dp = new int[m + 1][n + 1];
        
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (originalChars[i] == modifiedChars[j]) {
                    dp[i][j] = dp[i + 1][j + 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
                }
            }
        }
        
        int i = 0, j = 0;
        while (i < m || j < n) {
            if (i < m && j < n && originalChars[i] == modifiedChars[j]) {
                diffs.add(new DiffChar(DiffType.UNCHANGED, originalChars[i]));
                i++;
                j++;
            } else if (j < n && (i >= m || dp[i][j + 1] >= dp[i + 1][j])) {
                diffs.add(new DiffChar(DiffType.ADDED, modifiedChars[j]));
                j++;
            } else if (i < m) {
                diffs.add(new DiffChar(DiffType.DELETED, originalChars[i]));
                i++;
            }
        }
        
        return diffs;
    }
    
    /**
     * 计算相似度百分比
     */
    public double calculateSimilarity(String original, String modified) {
        List<DiffLine> diffs = compareLines(original, modified);
        
        int unchanged = 0;
        int total = 0;
        
        for (DiffLine diff : diffs) {
            if (diff.type == DiffType.UNCHANGED) {
                unchanged++;
            }
            if (diff.type != DiffType.DELETED) {
                total++;
            }
        }
        
        if (total == 0) {
            return 0;
        }
        
        return (double) unchanged / total * 100;
    }
    
    /**
     * 生成HTML格式的差异报告（带高亮）
     */
    public String generateHtmlDiff(String original, String modified) {
        List<DiffLine> diffs = compareLines(original, modified);
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html>\n");
        html.append("<head>\n");
        html.append("  <meta charset=\"UTF-8\">\n");
        html.append("  <title>文本差异对比</title>\n");
        html.append("  <style>\n");
        html.append("    body { font-family: 'Microsoft YaHei', Arial, sans-serif; margin: 20px; }\n");
        html.append("    .diff-container { display: flex; gap: 0; border: 1px solid #ddd; border-radius: 4px; }\n");
        html.append("    .diff-column { flex: 1; }\n");
        html.append("    .header { background: #f5f5f5; padding: 10px; font-weight: bold; border-bottom: 1px solid #ddd; }\n");
        html.append("    .line { padding: 2px 8px; font-family: 'Courier New', monospace; font-size: 14px; min-height: 20px; white-space: pre-wrap; word-wrap: break-word; }\n");
        html.append("    .line-number { display: inline-block; width: 40px; color: #999; text-align: right; padding-right: 10px; user-select: none; }\n");
        html.append("    .unchanged { background: #fff; }\n");
        html.append("    .added { background: #e6ffed; border-left: 3px solid #28a745; }\n");
        html.append("    .deleted { background: #ffeef0; border-left: 3px solid #d73a49; text-decoration: line-through; }\n");
        html.append("    .modified { background: #fff8e1; border-left: 3px solid #ff9800; }\n");
        html.append("    .empty { background: #fafafa; }\n");
        html.append("    .stats { margin-top: 15px; padding: 10px; background: #f8f9fa; border-radius: 4px; }\n");
        html.append("    .stat-item { display: inline-block; margin-right: 20px; }\n");
        html.append("    .added-text { color: #28a745; font-weight: bold; }\n");
        html.append("    .deleted-text { color: #d73a49; font-weight: bold; }\n");
        html.append("    .similarity { color: #666; }\n");
        html.append("  </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        
        html.append("  <h2>文本差异对比</h2>\n");
        
        html.append("  <div class=\"diff-container\">\n");
        
        html.append("    <div class=\"diff-column\">\n");
        html.append("      <div class=\"header\">原文</div>\n");
        for (DiffLine diff : diffs) {
            if (diff.type == DiffType.ADDED) {
                html.append("      <div class=\"line empty\"><span class=\"line-number\"></span></div>\n");
            } else {
                String typeClass = getTypeClass(diff.type);
                String lineNum = diff.type == DiffType.DELETED ? "" : String.valueOf(diff.originalLineNum + 1);
                html.append("      <div class=\"line ").append(typeClass).append("\">");
                html.append("<span class=\"line-number\">").append(lineNum).append("</span>");
                html.append(escapeHtml(diff.content));
                html.append("</div>\n");
            }
        }
        html.append("    </div>\n");
        
        html.append("    <div class=\"diff-column\">\n");
        html.append("      <div class=\"header\">修改后</div>\n");
        for (DiffLine diff : diffs) {
            if (diff.type == DiffType.DELETED) {
                html.append("      <div class=\"line empty\"><span class=\"line-number\"></span></div>\n");
            } else {
                String typeClass = getTypeClass(diff.type);
                String lineNum = diff.type == DiffType.ADDED ? "" : String.valueOf(diff.modifiedLineNum + 1);
                html.append("      <div class=\"line ").append(typeClass).append("\">");
                html.append("<span class=\"line-number\">").append(lineNum).append("</span>");
                html.append(escapeHtml(diff.content));
                html.append("</div>\n");
            }
        }
        html.append("    </div>\n");
        
        html.append("  </div>\n");
        
        int added = 0, deleted = 0, unchanged = 0;
        for (DiffLine diff : diffs) {
            if (diff.type == DiffType.ADDED) added++;
            else if (diff.type == DiffType.DELETED) deleted++;
            else if (diff.type == DiffType.UNCHANGED) unchanged++;
        }
        
        double similarity = calculateSimilarity(original, modified);
        
        html.append("  <div class=\"stats\">\n");
        html.append("    <span class=\"stat-item added-text\">新增: +").append(added).append(" 行</span>\n");
        html.append("    <span class=\"stat-item deleted-text\">删除: -").append(deleted).append(" 行</span>\n");
        html.append("    <span class=\"stat-item\">未修改: ").append(unchanged).append(" 行</span>\n");
        html.append("    <span class=\"stat-item similarity\">相似度: ").append(String.format("%.1f", similarity)).append("%</span>\n");
        html.append("  </div>\n");
        
        html.append("</body>\n");
        html.append("</html>\n");
        
        return html.toString();
    }
    
    /**
     * 生成控制台格式的差异报告
     */
    public String generateConsoleDiff(String original, String modified) {
        List<DiffLine> diffs = compareLines(original, modified);
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== 文本差异对比 ===\n");
        sb.append("\n");
        
        int added = 0, deleted = 0;
        
        for (DiffLine diff : diffs) {
            switch (diff.type) {
                case UNCHANGED:
                    sb.append("  ").append(diff.content).append("\n");
                    break;
                case ADDED:
                    sb.append("+ ").append(diff.content).append("\n");
                    added++;
                    break;
                case DELETED:
                    sb.append("- ").append(diff.content).append("\n");
                    deleted++;
                    break;
                case MODIFIED:
                    sb.append("~ ").append(diff.content).append("\n");
                    break;
            }
        }
        
        sb.append("\n=== 统计 ===\n");
        sb.append("新增: ").append(added).append(" 行\n");
        sb.append("删除: ").append(deleted).append(" 行\n");
        sb.append("相似度: ").append(String.format("%.1f", calculateSimilarity(original, modified))).append("%\n");
        
        return sb.toString();
    }
    
    // ===== 辅助方法 =====
    
    private String[] splitLines(String text) {
        if (text == null || text.isEmpty()) {
            return new String[0];
        }
        return text.split("\\r?\\n");
    }
    
    private String[] splitWords(String text) {
        if (text == null || text.isEmpty()) {
            return new String[0];
        }
        List<String> words = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        
        for (char c : text.toCharArray()) {
            if (Character.isWhitespace(c) || isPunctuation(c)) {
                if (current.length() > 0) {
                    words.add(current.toString());
                    current.setLength(0);
                }
                if (Character.isWhitespace(c)) {
                    words.add(" ");
                } else {
                    words.add(String.valueOf(c));
                }
            } else {
                current.append(c);
            }
        }
        
        if (current.length() > 0) {
            words.add(current.toString());
        }
        
        return words.toArray(new String[0]);
    }
    
    private boolean isPunctuation(char c) {
        return ",.?!;:，。？！；：、()（）[]【】{}《》\"\"''".indexOf(c) >= 0;
    }
    
    private List<DiffLine> mergeModifiedDiffs(List<DiffLine> diffs) {
        List<DiffLine> result = new ArrayList<>();
        
        for (int i = 0; i < diffs.size(); i++) {
            DiffLine current = diffs.get(i);
            
            if (current.type == DiffType.DELETED && i + 1 < diffs.size()) {
                DiffLine next = diffs.get(i + 1);
                if (next.type == DiffType.ADDED) {
                    result.add(new DiffLine(DiffType.MODIFIED, next.content, next.modifiedLineNum));
                    i++;
                    continue;
                }
            }
            
            result.add(current);
        }
        
        return result;
    }
    
    private String getTypeClass(DiffType type) {
        switch (type) {
            case ADDED: return "added";
            case DELETED: return "deleted";
            case MODIFIED: return "modified";
            default: return "unchanged";
        }
    }
    
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    
    // ===== 数据类 =====
    
    public static class DiffLine {
        public DiffType type;
        public String content;
        public int originalLineNum;
        public int modifiedLineNum;
        
        public DiffLine(DiffType type, String content, int lineNum) {
            this.type = type;
            this.content = content;
            if (type == DiffType.DELETED) {
                this.originalLineNum = -1;
                this.modifiedLineNum = lineNum;
            } else {
                this.originalLineNum = lineNum;
                this.modifiedLineNum = lineNum;
            }
        }
    }
    
    public static class DiffWord {
        public DiffType type;
        public String word;
        
        public DiffWord(DiffType type, String word) {
            this.type = type;
            this.word = word;
        }
    }
    
    public static class DiffChar {
        public DiffType type;
        public char character;
        
        public DiffChar(DiffType type, char character) {
            this.type = type;
            this.character = character;
        }
    }
}
