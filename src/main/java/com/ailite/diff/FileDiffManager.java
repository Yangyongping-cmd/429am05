package com.ailite.diff;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件对比管理器
 * 提供文件对比和差异可视化功能
 */
public class FileDiffManager {
    
    private TextDiffEngine diffEngine;
    
    public FileDiffManager() {
        this.diffEngine = new TextDiffEngine();
    }
    
    /**
     * 对比两个字符串
     */
    public DiffResult compareTexts(String original, String modified) {
        if (original == null || modified == null) {
            throw new IllegalArgumentException("文本不能为空");
        }
        
        List<TextDiffEngine.DiffLine> lines = diffEngine.compareLines(original, modified);
        List<TextDiffEngine.DiffWord> words = diffEngine.compareWords(original, modified);
        double similarity = diffEngine.calculateSimilarity(original, modified);
        
        int added = 0, deleted = 0, unchanged = 0, modifiedCount = 0;
        for (TextDiffEngine.DiffLine line : lines) {
            switch (line.type) {
                case ADDED: added++; break;
                case DELETED: deleted++; break;
                case MODIFIED: modifiedCount++; break;
                case UNCHANGED: unchanged++; break;
            }
        }
        
        DiffResult result = new DiffResult();
        result.setOriginalText(original);
        result.setModifiedText(modified);
        result.setSimilarity(similarity);
        result.setAddedLines(added);
        result.setDeletedLines(deleted);
        result.setModifiedLines(modifiedCount);
        result.setUnchangedLines(unchanged);
        result.setLineDiffs(convertLineDiffs(lines));
        result.setWordDiffs(convertWordDiffs(words));
        
        return result;
    }
    
    /**
     * 对比两个文件
     */
    public DiffResult compareFiles(File originalFile, File modifiedFile) throws IOException {
        if (!originalFile.exists() || !modifiedFile.exists()) {
            throw new IllegalArgumentException("文件不存在");
        }
        
        String original = readFile(originalFile);
        String modified = readFile(modifiedFile);
        
        DiffResult result = compareTexts(original, modified);
        result.setOriginalFile(originalFile);
        result.setModifiedFile(modifiedFile);
        
        return result;
    }
    
    /**
     * 生成HTML差异报告（带高亮）
     */
    public String generateHtmlDiffReport(DiffResult result) {
        return diffEngine.generateHtmlDiff(result.getOriginalText(), result.getModifiedText());
    }
    
    /**
     * 保存HTML差异报告到文件
     */
    public void saveHtmlDiffReport(DiffResult result, File outputFile) throws IOException {
        String html = generateHtmlDiffReport(result);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            writer.write(html);
        }
    }
    
    /**
     * 生成控制台格式的差异报告
     */
    public String generateConsoleDiffReport(DiffResult result) {
        return diffEngine.generateConsoleDiff(result.getOriginalText(), result.getModifiedText());
    }
    
    /**
     * 检查是否有差异
     */
    public boolean hasDifferences(DiffResult result) {
        return result.getAddedLines() > 0 || 
               result.getDeletedLines() > 0 || 
               result.getModifiedLines() > 0;
    }
    
    /**
     * 获取差异统计
     */
    public DiffStatistics getStatistics(DiffResult result) {
        DiffStatistics stats = new DiffStatistics();
        
        stats.setTotalLines(result.getUnchangedLines() + result.getAddedLines() + 
                           result.getDeletedLines() + result.getModifiedLines());
        stats.setChangedLines(result.getAddedLines() + result.getDeletedLines() + result.getModifiedLines());
        stats.setSimilarity(result.getSimilarity());
        
        if (stats.getTotalLines() > 0) {
            stats.setChangeRate((double) stats.getChangedLines() / stats.getTotalLines() * 100);
        }
        
        return stats;
    }
    
    /**
     * 并排对比显示（适合UI层使用）
     */
    public List<SideBySideLine> getSideBySideComparison(DiffResult result) {
        List<SideBySideLine> sideBySide = new ArrayList<>();
        
        for (LineDiff lineDiff : result.getLineDiffs()) {
            SideBySideLine line = new SideBySideLine();
            
            switch (lineDiff.type) {
                case UNCHANGED:
                    line.originalLine = lineDiff.content;
                    line.originalLineNum = lineDiff.originalLineNum;
                    line.modifiedLine = lineDiff.content;
                    line.modifiedLineNum = lineDiff.modifiedLineNum;
                    line.type = TextDiffEngine.DiffType.UNCHANGED;
                    break;
                    
                case ADDED:
                    line.originalLine = null;
                    line.originalLineNum = -1;
                    line.modifiedLine = lineDiff.content;
                    line.modifiedLineNum = lineDiff.modifiedLineNum;
                    line.type = TextDiffEngine.DiffType.ADDED;
                    break;
                    
                case DELETED:
                    line.originalLine = lineDiff.content;
                    line.originalLineNum = lineDiff.originalLineNum;
                    line.modifiedLine = null;
                    line.modifiedLineNum = -1;
                    line.type = TextDiffEngine.DiffType.DELETED;
                    break;
                    
                case MODIFIED:
                    line.originalLine = lineDiff.content;
                    line.originalLineNum = lineDiff.originalLineNum;
                    line.modifiedLine = lineDiff.content;
                    line.modifiedLineNum = lineDiff.modifiedLineNum;
                    line.type = TextDiffEngine.DiffType.MODIFIED;
                    break;
            }
            
            sideBySide.add(line);
        }
        
        return sideBySide;
    }
    
    // ===== 辅助方法 =====
    
    private String readFile(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        java.io.BufferedReader reader = new java.io.BufferedReader(
            new java.io.InputStreamReader(new java.io.FileInputStream(file), "UTF-8")
        );
        
        String line;
        while ((line = reader.readLine()) != null) {
            if (content.length() > 0) {
                content.append("\n");
            }
            content.append(line);
        }
        
        reader.close();
        return content.toString();
    }
    
    private List<LineDiff> convertLineDiffs(List<TextDiffEngine.DiffLine> lines) {
        List<LineDiff> result = new ArrayList<>();
        for (TextDiffEngine.DiffLine line : lines) {
            LineDiff diff = new LineDiff();
            diff.type = line.type;
            diff.content = line.content;
            diff.originalLineNum = line.originalLineNum;
            diff.modifiedLineNum = line.modifiedLineNum;
            result.add(diff);
        }
        return result;
    }
    
    private List<WordDiff> convertWordDiffs(List<TextDiffEngine.DiffWord> words) {
        List<WordDiff> result = new ArrayList<>();
        for (TextDiffEngine.DiffWord word : words) {
            WordDiff diff = new WordDiff();
            diff.type = word.type;
            diff.word = word.word;
            result.add(diff);
        }
        return result;
    }
    
    // ===== 数据类 =====
    
    public static class DiffResult {
        private File originalFile;
        private File modifiedFile;
        private String originalText;
        private String modifiedText;
        private double similarity;
        private int addedLines;
        private int deletedLines;
        private int modifiedLines;
        private int unchangedLines;
        private List<LineDiff> lineDiffs;
        private List<WordDiff> wordDiffs;
        
        // Getters and Setters
        public File getOriginalFile() { return originalFile; }
        public void setOriginalFile(File originalFile) { this.originalFile = originalFile; }
        public File getModifiedFile() { return modifiedFile; }
        public void setModifiedFile(File modifiedFile) { this.modifiedFile = modifiedFile; }
        public String getOriginalText() { return originalText; }
        public void setOriginalText(String originalText) { this.originalText = originalText; }
        public String getModifiedText() { return modifiedText; }
        public void setModifiedText(String modifiedText) { this.modifiedText = modifiedText; }
        public double getSimilarity() { return similarity; }
        public void setSimilarity(double similarity) { this.similarity = similarity; }
        public int getAddedLines() { return addedLines; }
        public void setAddedLines(int addedLines) { this.addedLines = addedLines; }
        public int getDeletedLines() { return deletedLines; }
        public void setDeletedLines(int deletedLines) { this.deletedLines = deletedLines; }
        public int getModifiedLines() { return modifiedLines; }
        public void setModifiedLines(int modifiedLines) { this.modifiedLines = modifiedLines; }
        public int getUnchangedLines() { return unchangedLines; }
        public void setUnchangedLines(int unchangedLines) { this.unchangedLines = unchangedLines; }
        public List<LineDiff> getLineDiffs() { return lineDiffs; }
        public void setLineDiffs(List<LineDiff> lineDiffs) { this.lineDiffs = lineDiffs; }
        public List<WordDiff> getWordDiffs() { return wordDiffs; }
        public void setWordDiffs(List<WordDiff> wordDiffs) { this.wordDiffs = wordDiffs; }
    }
    
    public static class LineDiff {
        public TextDiffEngine.DiffType type;
        public String content;
        public int originalLineNum;
        public int modifiedLineNum;
    }
    
    public static class WordDiff {
        public TextDiffEngine.DiffType type;
        public String word;
    }
    
    public static class SideBySideLine {
        public TextDiffEngine.DiffType type;
        public String originalLine;
        public String modifiedLine;
        public int originalLineNum;
        public int modifiedLineNum;
    }
    
    public static class DiffStatistics {
        private int totalLines;
        private int changedLines;
        private double changeRate;
        private double similarity;
        
        // Getters and Setters
        public int getTotalLines() { return totalLines; }
        public void setTotalLines(int totalLines) { this.totalLines = totalLines; }
        public int getChangedLines() { return changedLines; }
        public void setChangedLines(int changedLines) { this.changedLines = changedLines; }
        public double getChangeRate() { return changeRate; }
        public void setChangeRate(double changeRate) { this.changeRate = changeRate; }
        public double getSimilarity() { return similarity; }
        public void setSimilarity(double similarity) { this.similarity = similarity; }
    }
}
