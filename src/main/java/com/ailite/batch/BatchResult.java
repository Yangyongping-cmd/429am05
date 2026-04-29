package com.ailite.batch;

import java.util.ArrayList;
import java.util.List;

/**
 * 批处理结果
 */
public class BatchResult {
    
    private boolean success;
    private String message;
    private int totalFiles;
    private int successCount;
    private int failedCount;
    private long startTime;
    private long endTime;
    
    private List<FileResult> fileResults;
    
    public BatchResult() {
        this.fileResults = new ArrayList<>();
        this.startTime = System.currentTimeMillis();
    }
    
    public BatchResult(boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
    }
    
    /**
     * 添加文件处理结果
     */
    public void addFileResult(String fileName, boolean success, String message) {
        fileResults.add(new FileResult(fileName, success, message));
    }
    
    /**
     * 获取处理耗时
     */
    public long getDuration() {
        if (endTime > 0 && startTime > 0) {
            return endTime - startTime;
        }
        return 0;
    }
    
    /**
     * 标记完成
     */
    public void markComplete() {
        this.endTime = System.currentTimeMillis();
    }
    
    /**
     * 获取成功的文件列表
     */
    public List<String> getSuccessFiles() {
        List<String> files = new ArrayList<>();
        for (FileResult result : fileResults) {
            if (result.success) {
                files.add(result.fileName);
            }
        }
        return files;
    }
    
    /**
     * 获取失败的文件列表
     */
    public List<String> getFailedFiles() {
        List<String> files = new ArrayList<>();
        for (FileResult result : fileResults) {
            if (!result.success) {
                files.add(result.fileName);
            }
        }
        return files;
    }
    
    /**
     * 获取成功率
     */
    public double getSuccessRate() {
        if (totalFiles == 0) {
            return 0;
        }
        return (double) successCount / totalFiles * 100;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public int getTotalFiles() {
        return totalFiles;
    }
    
    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }
    
    public int getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }
    
    public int getFailedCount() {
        return failedCount;
    }
    
    public void setFailedCount(int failedCount) {
        this.failedCount = failedCount;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public List<FileResult> getFileResults() {
        return fileResults;
    }
    
    /**
     * 单个文件处理结果
     */
    public static class FileResult {
        public String fileName;
        public boolean success;
        public String message;
        public long duration;
        
        public FileResult(String fileName, boolean success, String message) {
            this.fileName = fileName;
            this.success = success;
            this.message = message;
        }
    }
}
