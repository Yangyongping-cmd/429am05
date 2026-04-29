package com.ailite.batch;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 批处理任务
 * 包含批处理操作的配置和进度信息
 */
public class BatchTask {
    
    public enum TaskType {
        POLISH,      
        SUMMARIZE,   
        PARSE,       
        FORMAT_CONVERT,  
        EXPORT       
    }
    
    public enum TaskStatus {
        PENDING,    
        RUNNING,    
        COMPLETED,  
        FAILED      
    }
    
    private String taskId;
    private TaskType taskType;
    private List<FileItem> files;
    private String targetFormat;     
    private String outputDirectory;   
    private boolean keepOriginal;     
    private int progress;             
    private int totalFiles;          
    
    public BatchTask() {
        this.files = new ArrayList<>();
        this.progress = 0;
        this.keepOriginal = true;
    }
    
    public BatchTask(TaskType taskType) {
        this();
        this.taskType = taskType;
    }
    
    /**
     * 添加文件
     */
    public void addFile(File file) {
        if (file != null && file.exists()) {
            files.add(new FileItem(file));
            totalFiles = files.size();
        }
    }
    
    /**
     * 批量添加文件
     */
    public void addFiles(List<File> fileList) {
        if (fileList != null) {
            for (File file : fileList) {
                addFile(file);
            }
        }
    }
    
    /**
     * 添加目录中的所有文件
     */
    public void addDirectory(File directory, boolean recursive) {
        if (directory != null && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        addFile(file);
                    } else if (recursive && file.isDirectory()) {
                        addDirectory(file, recursive);
                    }
                }
            }
        }
    }
    
    /**
     * 获取待处理文件列表
     */
    public List<FileItem> getPendingFiles() {
        List<FileItem> pending = new ArrayList<>();
        for (FileItem item : files) {
            if (item.status == TaskStatus.PENDING) {
                pending.add(item);
            }
        }
        return pending;
    }
    
    /**
     * 更新进度
     */
    public synchronized void updateProgress(FileItem item, TaskStatus status, String message) {
        item.status = status;
        item.message = message;
        
        int completed = 0;
        for (FileItem f : files) {
            if (f.status == TaskStatus.COMPLETED || f.status == TaskStatus.FAILED) {
                completed++;
            }
        }
        
        if (totalFiles > 0) {
            this.progress = (int) ((completed * 100.0) / totalFiles);
        }
    }
    
    /**
     * 检查是否全部完成
     */
    public boolean isAllCompleted() {
        for (FileItem item : files) {
            if (item.status == TaskStatus.PENDING || item.status == TaskStatus.RUNNING) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 获取成功处理的文件数
     */
    public int getSuccessCount() {
        int count = 0;
        for (FileItem item : files) {
            if (item.status == TaskStatus.COMPLETED) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * 获取失败的文件数
     */
    public int getFailedCount() {
        int count = 0;
        for (FileItem item : files) {
            if (item.status == TaskStatus.FAILED) {
                count++;
            }
        }
        return count;
    }
    
    // Getters and Setters
    public String getTaskId() {
        return taskId;
    }
    
    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }
    
    public TaskType getTaskType() {
        return taskType;
    }
    
    public void setTaskType(TaskType taskType) {
        this.taskType = taskType;
    }
    
    public List<FileItem> getFiles() {
        return files;
    }
    
    public String getTargetFormat() {
        return targetFormat;
    }
    
    public void setTargetFormat(String targetFormat) {
        this.targetFormat = targetFormat;
    }
    
    public String getOutputDirectory() {
        return outputDirectory;
    }
    
    public void setOutputDirectory(String outputDirectory) {
        this.outputDirectory = outputDirectory;
    }
    
    public boolean isKeepOriginal() {
        return keepOriginal;
    }
    
    public void setKeepOriginal(boolean keepOriginal) {
        this.keepOriginal = keepOriginal;
    }
    
    public int getProgress() {
        return progress;
    }
    
    public int getTotalFiles() {
        return totalFiles;
    }
    
    /**
     * 文件项
     */
    public static class FileItem {
        public File file;
        public String fileName;
        public TaskStatus status;
        public String message;
        public long startTime;
        public long endTime;
        
        public FileItem(File file) {
            this.file = file;
            this.fileName = file.getName();
            this.status = TaskStatus.PENDING;
        }
        
        public long getDuration() {
            if (endTime > 0 && startTime > 0) {
                return endTime - startTime;
            }
            return 0;
        }
    }
}
