package com.ailite.batch;

import com.ailite.editor.TextEditor;
import com.ailite.editor.TextExporter;
import com.ailite.model.GenerationParams;
import com.ailite.model.LiteTextGenerator;
import com.ailite.parser.ParserFactory;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 批处理执行器
 * 负责执行批量文件处理任务
 */
public class BatchProcessor {
    
    private LiteTextGenerator textGenerator;
    private TextEditor textEditor;
    private TextExporter textExporter;
    private ParserFactory parserFactory;
    
    private ExecutorService executorService;
    private int threadCount;
    
    private BatchProgressListener progressListener;
    
    public BatchProcessor() {
        this.textGenerator = new LiteTextGenerator();
        this.textEditor = new TextEditor();
        this.textExporter = new TextExporter();
        this.parserFactory = new ParserFactory();
        this.threadCount = Runtime.getRuntime().availableProcessors();
        this.executorService = Executors.newFixedThreadPool(threadCount);
    }
    
    public BatchProcessor(int threadCount) {
        this();
        this.threadCount = threadCount;
        this.executorService = Executors.newFixedThreadPool(threadCount);
    }
    
    /**
     * 执行批处理任务（同步）
     */
    public BatchResult execute(BatchTask task) throws InterruptedException {
        if (task == null || task.getFiles().isEmpty()) {
            return new BatchResult(false, "没有待处理的文件");
        }
        
        if (!textGenerator.isModelLoaded() && needsModel(task.getTaskType())) {
            return new BatchResult(false, "AI模型未加载，请先加载模型");
        }
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failedCount = new AtomicInteger(0);
        
        for (BatchTask.FileItem item : task.getFiles()) {
            try {
                item.startTime = System.currentTimeMillis();
                task.updateProgress(item, BatchTask.TaskStatus.RUNNING, "处理中...");
                
                boolean success = processFile(item, task);
                
                item.endTime = System.currentTimeMillis();
                
                if (success) {
                    successCount.incrementAndGet();
                    task.updateProgress(item, BatchTask.TaskStatus.COMPLETED, "处理完成");
                } else {
                    failedCount.incrementAndGet();
                    task.updateProgress(item, BatchTask.TaskStatus.FAILED, "处理失败");
                }
                
                if (progressListener != null) {
                    progressListener.onProgressUpdate(task);
                }
                
            } catch (Exception e) {
                item.endTime = System.currentTimeMillis();
                failedCount.incrementAndGet();
                task.updateProgress(item, BatchTask.TaskStatus.FAILED, "错误: " + e.getMessage());
                
                if (progressListener != null) {
                    progressListener.onProgressUpdate(task);
                }
            }
        }
        
        BatchResult result = new BatchResult(true, "批处理完成");
        result.setSuccessCount(successCount.get());
        result.setFailedCount(failedCount.get());
        result.setTotalFiles(task.getTotalFiles());
        
        return result;
    }
    
    /**
     * 执行批处理任务（异步）
     */
    public void executeAsync(BatchTask task, BatchCompletionListener listener) {
        new Thread(() -> {
            try {
                BatchResult result = execute(task);
                if (listener != null) {
                    listener.onComplete(result);
                }
            } catch (InterruptedException e) {
                if (listener != null) {
                    listener.onError(e);
                }
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    /**
     * 处理单个文件
     */
    private boolean processFile(BatchTask.FileItem item, BatchTask task) {
        try {
            switch (task.getTaskType()) {
                case POLISH:
                    return polishFile(item, task);
                case SUMMARIZE:
                    return summarizeFile(item, task);
                case PARSE:
                    return parseFile(item, task);
                case FORMAT_CONVERT:
                    return convertFormat(item, task);
                case EXPORT:
                    return exportFile(item, task);
                default:
                    return false;
            }
        } catch (Exception e) {
            item.message = "异常: " + e.getMessage();
            return false;
        }
    }
    
    private boolean polishFile(BatchTask.FileItem item, BatchTask task) throws IOException {
        textEditor.loadFromFile(item.file);
        String original = textEditor.getContent();
        
        GenerationParams params = new GenerationParams(GenerationParams.GenerationMode.BALANCED);
        String polished = textGenerator.polishText(original, params);
        
        textEditor.setContent(polished);
        
        File outputFile = getOutputFile(item, task, "_polished");
        textEditor.saveAs(outputFile);
        
        return true;
    }
    
    private boolean summarizeFile(BatchTask.FileItem item, BatchTask task) throws IOException {
        textEditor.loadFromFile(item.file);
        String content = textEditor.getContent();
        
        GenerationParams params = new GenerationParams(GenerationParams.GenerationMode.SUMMARY);
        String summary = textGenerator.extractSummary(content, 200, params);
        
        File outputFile = getOutputFile(item, task, "_summary");
        textEditor.setContent(summary);
        textEditor.saveAs(outputFile);
        
        return true;
    }
    
    private boolean parseFile(BatchTask.FileItem item, BatchTask task) throws IOException {
        textEditor.loadFromFile(item.file);
        String content = textEditor.getContent();
        
        com.ailite.parser.TextParser parser = parserFactory.getParser(item.file);
        com.ailite.parser.TextParser.ParseResult result = parser.parse(content);
        
        StringBuilder output = new StringBuilder();
        output.append("=== 解析结果 ===\n");
        output.append("标题: ").append(result.getTitle()).append("\n");
        output.append("分类: ").append(result.getCategory()).append("\n");
        output.append("段落数: ").append(result.getParagraphs().size()).append("\n\n");
        
        com.ailite.parser.TextParser.KeyInfo keyInfo = result.getKeyInfo();
        if (!keyInfo.getKeywords().isEmpty()) {
            output.append("关键词: ").append(String.join(", ", keyInfo.getKeywords())).append("\n");
        }
        if (!keyInfo.getDates().isEmpty()) {
            output.append("日期: ").append(String.join(", ", keyInfo.getDates())).append("\n");
        }
        if (result.getSummary() != null && !result.getSummary().isEmpty()) {
            output.append("\n=== 摘要 ===\n").append(result.getSummary()).append("\n");
        }
        
        File outputFile = getOutputFile(item, task, "_parsed");
        textEditor.setContent(output.toString());
        textEditor.saveAs(outputFile);
        
        return true;
    }
    
    private boolean convertFormat(BatchTask.FileItem item, BatchTask task) throws IOException {
        textEditor.loadFromFile(item.file);
        
        String targetFormat = task.getTargetFormat();
        if (targetFormat == null || targetFormat.isEmpty()) {
            targetFormat = "txt";
        }
        
        TextExporter.ExportFormat format = TextExporter.ExportFormat.fromExtension(targetFormat);
        
        File outputFile = getOutputFile(item, task, "");
        String outputPath = outputFile.getAbsolutePath();
        
        int dotIndex = outputPath.lastIndexOf('.');
        if (dotIndex > 0) {
            outputPath = outputPath.substring(0, dotIndex) + "." + format.getExtension();
        }
        
        textExporter.export(textEditor.getContent(), new File(outputPath), format);
        
        return true;
    }
    
    private boolean exportFile(BatchTask.FileItem item, BatchTask task) throws IOException {
        return convertFormat(item, task);
    }
    
    /**
     * 获取输出文件
     */
    private File getOutputFile(BatchTask.FileItem item, BatchTask task, String suffix) {
        String outputDir = task.getOutputDirectory();
        if (outputDir == null || outputDir.isEmpty()) {
            outputDir = item.file.getParent();
        }
        
        String fileName = item.fileName;
        int dotIndex = fileName.lastIndexOf('.');
        String name = dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
        String ext = dotIndex > 0 ? fileName.substring(dotIndex) : ".txt";
        
        String targetFormat = task.getTargetFormat();
        if (targetFormat != null && !targetFormat.isEmpty()) {
            ext = "." + targetFormat;
        }
        
        String newFileName = name + suffix + ext;
        
        return new File(outputDir, newFileName);
    }
    
    /**
     * 检查是否需要AI模型
     */
    private boolean needsModel(BatchTask.TaskType type) {
        return type == BatchTask.TaskType.POLISH || 
               type == BatchTask.TaskType.SUMMARIZE;
    }
    
    /**
     * 关闭执行器
     */
    public void shutdown() {
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    
    // Getters and Setters
    public LiteTextGenerator getTextGenerator() {
        return textGenerator;
    }
    
    public void setTextGenerator(LiteTextGenerator textGenerator) {
        this.textGenerator = textGenerator;
    }
    
    public int getThreadCount() {
        return threadCount;
    }
    
    public BatchProgressListener getProgressListener() {
        return progressListener;
    }
    
    public void setProgressListener(BatchProgressListener progressListener) {
        this.progressListener = progressListener;
    }
    
    /**
     * 进度监听器
     */
    @FunctionalInterface
    public interface BatchProgressListener {
        void onProgressUpdate(BatchTask task);
    }
    
    /**
     * 完成监听器
     */
    public interface BatchCompletionListener {
        void onComplete(BatchResult result);
        void onError(Throwable throwable);
    }
}
