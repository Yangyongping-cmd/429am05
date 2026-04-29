package com.ailite.editor;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 文本编辑器核心类
 * 提供基础的文本编辑、导入、导出功能
 */
public class TextEditor {
    
    private String content;
    private File currentFile;
    private boolean modified;
    private LocalDateTime lastModifiedTime;
    
    public TextEditor() {
        this.content = "";
        this.currentFile = null;
        this.modified = false;
        this.lastModifiedTime = LocalDateTime.now();
    }
    
    /**
     * 从文件加载文本
     */
    public boolean loadFromFile(File file) throws IOException {
        return loadFromFile(file, StandardCharsets.UTF_8);
    }
    
    /**
     * 从文件加载文本（指定编码）
     */
    public boolean loadFromFile(File file, Charset charset) throws IOException {
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("文件不存在: " + file.getAbsolutePath());
        }
        
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), charset))) {
            char[] buffer = new char[4096];
            int len;
            while ((len = reader.read(buffer)) != -1) {
                sb.append(buffer, 0, len);
            }
        }
        
        this.content = sb.toString();
        this.currentFile = file;
        this.modified = false;
        this.lastModifiedTime = LocalDateTime.now();
        
        return true;
    }
    
    /**
     * 保存到当前文件
     */
    public boolean save() throws IOException {
        if (currentFile == null) {
            return false;
        }
        return saveToFile(currentFile);
    }
    
    /**
     * 保存到指定文件
     */
    public boolean saveToFile(File file) throws IOException {
        return saveToFile(file, StandardCharsets.UTF_8);
    }
    
    /**
     * 保存到指定文件（指定编码）
     */
    public boolean saveToFile(File file, Charset charset) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), charset))) {
            writer.write(content);
        }
        
        this.currentFile = file;
        this.modified = false;
        this.lastModifiedTime = LocalDateTime.now();
        
        return true;
    }
    
    /**
     * 另存为新文件
     */
    public boolean saveAs(File file) throws IOException {
        return saveToFile(file);
    }
    
    /**
     * 插入文本
     */
    public void insertText(int position, String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        
        int pos = Math.max(0, Math.min(position, content.length()));
        StringBuilder sb = new StringBuilder(content);
        sb.insert(pos, text);
        this.content = sb.toString();
        this.modified = true;
    }
    
    /**
     * 删除文本
     */
    public void deleteText(int start, int end) {
        if (start >= end) {
            return;
        }
        
        int s = Math.max(0, Math.min(start, content.length()));
        int e = Math.max(s, Math.min(end, content.length()));
        
        if (s < e) {
            StringBuilder sb = new StringBuilder(content);
            sb.delete(s, e);
            this.content = sb.toString();
            this.modified = true;
        }
    }
    
    /**
     * 替换文本
     */
    public void replaceText(int start, int end, String newText) {
        if (newText == null) {
            newText = "";
        }
        
        int s = Math.max(0, Math.min(start, content.length()));
        int e = Math.max(s, Math.min(end, content.length()));
        
        StringBuilder sb = new StringBuilder(content);
        sb.replace(s, e, newText);
        this.content = sb.toString();
        this.modified = true;
    }
    
    /**
     * 追加文本
     */
    public void appendText(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        this.content += text;
        this.modified = true;
    }
    
    /**
     * 清空内容
     */
    public void clear() {
        this.content = "";
        this.modified = true;
    }
    
    /**
     * 获取选中文本（如果有）
     */
    public String getSelectedText(int start, int end) {
        if (start >= end) {
            return "";
        }
        
        int s = Math.max(0, Math.min(start, content.length()));
        int e = Math.max(s, Math.min(end, content.length()));
        
        return content.substring(s, e);
    }
    
    /**
     * 查找文本
     */
    public int findText(String searchText, int startPosition) {
        if (searchText == null || searchText.isEmpty()) {
            return -1;
        }
        
        int start = Math.max(0, Math.min(startPosition, content.length()));
        return content.indexOf(searchText, start);
    }
    
    /**
     * 替换所有
     */
    public int replaceAll(String searchText, String replaceText) {
        if (searchText == null || searchText.isEmpty()) {
            return 0;
        }
        
        if (replaceText == null) {
            replaceText = "";
        }
        
        int count = 0;
        int index = 0;
        
        while ((index = content.indexOf(searchText, index)) != -1) {
            content = content.substring(0, index) + replaceText + content.substring(index + searchText.length());
            index += replaceText.length();
            count++;
        }
        
        if (count > 0) {
            this.modified = true;
        }
        
        return count;
    }
    
    /**
     * 撤销操作的占位方法
     * 实际应用中可以使用命令模式或历史记录实现
     */
    public void undo() {
        // TODO: 实现撤销功能
    }
    
    /**
     * 重做操作的占位方法
     */
    public void redo() {
        // TODO: 实现重做功能
    }
    
    // Getters and Setters
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content != null ? content : "";
        this.modified = true;
    }
    
    public File getCurrentFile() {
        return currentFile;
    }
    
    public void setCurrentFile(File currentFile) {
        this.currentFile = currentFile;
    }
    
    public boolean isModified() {
        return modified;
    }
    
    public void setModified(boolean modified) {
        this.modified = modified;
    }
    
    public LocalDateTime getLastModifiedTime() {
        return lastModifiedTime;
    }
    
    public String getLastModifiedTimeAsString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return lastModifiedTime.format(formatter);
    }
    
    public int getLineCount() {
        if (content.isEmpty()) {
            return 1;
        }
        return content.split("\n", -1).length;
    }
    
    public int getCharacterCount() {
        return content.length();
    }
    
    public int getWordCount() {
        if (content.isEmpty()) {
            return 0;
        }
        
        int count = 0;
        boolean inWord = false;
        
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            
            // 汉字
            if (c >= '\u4e00' && c <= '\u9fa5') {
                count++;
                inWord = false;
            }
            // 英文或数字
            else if (Character.isLetterOrDigit(c)) {
                if (!inWord) {
                    count++;
                    inWord = true;
                }
            }
            else {
                inWord = false;
            }
        }
        
        return count;
    }
}
