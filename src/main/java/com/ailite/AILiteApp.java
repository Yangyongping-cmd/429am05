package com.ailite;

import com.ailite.batch.BatchProcessor;
import com.ailite.batch.BatchResult;
import com.ailite.batch.BatchTask;
import com.ailite.config.AppConfig;
import com.ailite.config.ConfigManager;
import com.ailite.diff.FileDiffManager;
import com.ailite.diff.TextDiffEngine;
import com.ailite.editor.TextEditor;
import com.ailite.editor.TextExporter;
import com.ailite.model.GenerationParams;
import com.ailite.model.LiteTextGenerator;
import com.ailite.parser.ParserFactory;
import com.ailite.parser.TextParser;
import com.ailite.template.Template;
import com.ailite.template.TemplateManager;
import com.ailite.template.TemplateVariable;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * AI-Lite 智能文本助手 - 命令行版本
 * 支持批处理、文件对比、模板系统
 */
public class AILiteApp {
    
    private static ConfigManager configManager;
    private static AppConfig appConfig;
    private static LiteTextGenerator textGenerator;
    private static TextEditor textEditor;
    private static TextExporter textExporter;
    private static ParserFactory parserFactory;
    private static BufferedReader reader;
    
    private static BatchProcessor batchProcessor;
    private static FileDiffManager diffManager;
    private static TemplateManager templateManager;
    
    public static void main(String[] args) {
        init();
        printWelcome();
        
        try {
            runMainLoop();
        } catch (IOException e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            shutdown();
        }
    }
    
    private static void init() {
        configManager = ConfigManager.getInstance();
        appConfig = configManager.getConfig();
        textGenerator = new LiteTextGenerator();
        textEditor = new TextEditor();
        textExporter = new TextExporter(appConfig.getExportConfig());
        parserFactory = new ParserFactory();
        reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        
        batchProcessor = new BatchProcessor();
        diffManager = new FileDiffManager();
        templateManager = new TemplateManager();
        
        if (appConfig.isAutoLoadModel()) {
            textGenerator.loadModel(appConfig.getModelPath());
        }
    }
    
    private static void printWelcome() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("   AI-Lite 智能文本助手 v1.0.0");
        System.out.println("========================================");
        System.out.println();
        System.out.println("功能特性:");
        System.out.println("  • 轻量AI文本生成");
        System.out.println("  • 段落润色");
        System.out.println("  • 摘要提取");
        System.out.println("  • 智能文本解析");
        System.out.println("  • 多格式导入导出");
        System.out.println("  • 批量文件处理");
        System.out.println("  • 文本差异对比");
        System.out.println("  • 快速模板系统");
        System.out.println();
        System.out.println("本地部署，保护隐私，无需联网");
        System.out.println();
        printMenu();
    }
    
    private static void printMenu() {
        System.out.println("========================================");
        System.out.println("主菜单:");
        System.out.println("  1. AI文本生成");
        System.out.println("  2. 段落润色");
        System.out.println("  3. 摘要提取");
        System.out.println("  4. 智能文本解析");
        System.out.println("  5. 加载本地模型");
        System.out.println("  6. 打开文件");
        System.out.println("  7. 保存文件");
        System.out.println("  8. 导出文件");
        System.out.println("  9. 显示当前文本");
        System.out.println(" 10. 批量文件处理");
        System.out.println(" 11. 文本差异对比");
        System.out.println(" 12. 使用模板");
        System.out.println("  0. 退出");
        System.out.println("========================================");
        System.out.print("请选择操作 (0-12): ");
    }
    
    private static void runMainLoop() throws IOException {
        while (true) {
            String input = reader.readLine();
            if (input == null) {
                break;
            }
            
            input = input.trim();
            if (input.isEmpty()) {
                printMenu();
                continue;
            }
            
            switch (input) {
                case "1":
                    handleGenerateText();
                    break;
                case "2":
                    handlePolishText();
                    break;
                case "3":
                    handleExtractSummary();
                    break;
                case "4":
                    handleParseText();
                    break;
                case "5":
                    handleLoadModel();
                    break;
                case "6":
                    handleOpenFile();
                    break;
                case "7":
                    handleSaveFile();
                    break;
                case "8":
                    handleExportFile();
                    break;
                case "9":
                    displayCurrentText();
                    break;
                case "10":
                    handleBatchProcessing();
                    break;
                case "11":
                    handleTextDiff();
                    break;
                case "12":
                    handleTemplateSystem();
                    break;
                case "0":
                    if (confirmExit()) {
                        return;
                    }
                    break;
                default:
                    System.out.println("无效的选择，请重新输入。");
                    printMenu();
            }
        }
    }
    
    // ===== 原有方法（保持不变）=====
    
    private static void handleGenerateText() throws IOException {
        if (!checkModelLoaded()) {
            printMenu();
            return;
        }
        
        System.out.println("\n=== AI文本生成 ===");
        System.out.print("请输入提示词: ");
        String prompt = reader.readLine();
        
        if (prompt == null || prompt.trim().isEmpty()) {
            System.out.println("提示词不能为空。");
            printMenu();
            return;
        }
        
        GenerationParams params = getGenerationParams();
        String result = textGenerator.generateText(prompt, params);
        
        System.out.println("\n生成结果:");
        System.out.println("----------------------------------------");
        System.out.println(result);
        System.out.println("----------------------------------------");
        
        System.out.print("\n是否添加到当前文本? (y/n): ");
        String choice = reader.readLine();
        if (choice != null && choice.toLowerCase().startsWith("y")) {
            if (!textEditor.getContent().isEmpty()) {
                textEditor.appendText("\n");
            }
            textEditor.appendText(result);
            System.out.println("已添加到当前文本。");
        }
        
        printMenu();
    }
    
    private static void handlePolishText() throws IOException {
        if (!checkModelLoaded()) {
            printMenu();
            return;
        }
        
        System.out.println("\n=== 段落润色 ===");
        
        String textToPolish = textEditor.getContent();
        if (textToPolish.isEmpty()) {
            System.out.print("请输入要润色的文本: ");
            textToPolish = reader.readLine();
            if (textToPolish == null || textToPolish.trim().isEmpty()) {
                System.out.println("文本不能为空。");
                printMenu();
                return;
            }
        } else {
            System.out.println("将润色当前文本 (" + textToPolish.length() + " 字符)");
            System.out.print("是否继续? (y/n): ");
            String choice = reader.readLine();
            if (choice == null || !choice.toLowerCase().startsWith("y")) {
                printMenu();
                return;
            }
        }
        
        GenerationParams params = getGenerationParams();
        String result = textGenerator.polishText(textToPolish, params);
        
        System.out.println("\n润色结果:");
        System.out.println("----------------------------------------");
        System.out.println(result);
        System.out.println("----------------------------------------");
        
        System.out.print("\n是否查看差异? (y/n): ");
        String diffChoice = reader.readLine();
        if (diffChoice != null && diffChoice.toLowerCase().startsWith("y")) {
            showTextDiff(textToPolish, result);
        }
        
        System.out.print("\n是否替换当前文本? (y/n): ");
        String choice = reader.readLine();
        if (choice != null && choice.toLowerCase().startsWith("y")) {
            textEditor.setContent(result);
            System.out.println("已更新当前文本。");
        }
        
        printMenu();
    }
    
    private static void handleExtractSummary() throws IOException {
        if (!checkModelLoaded()) {
            printMenu();
            return;
        }
        
        System.out.println("\n=== 摘要提取 ===");
        
        String text = textEditor.getContent();
        if (text.isEmpty()) {
            System.out.print("请输入要提取摘要的文本: ");
            text = reader.readLine();
            if (text == null || text.trim().isEmpty()) {
                System.out.println("文本不能为空。");
                printMenu();
                return;
            }
        }
        
        System.out.print("请输入目标摘要长度 (默认150字符): ");
        String lengthInput = reader.readLine();
        int targetLength = 150;
        if (lengthInput != null && !lengthInput.trim().isEmpty()) {
            try {
                targetLength = Integer.parseInt(lengthInput.trim());
            } catch (NumberFormatException e) {
                System.out.println("使用默认值 150。");
            }
        }
        
        GenerationParams params = new GenerationParams(GenerationParams.GenerationMode.SUMMARY);
        String summary = textGenerator.extractSummary(text, targetLength, params);
        
        System.out.println("\n提取的摘要:");
        System.out.println("----------------------------------------");
        System.out.println(summary);
        System.out.println("----------------------------------------");
        
        printMenu();
    }
    
    private static void handleParseText() throws IOException {
        System.out.println("\n=== 智能文本解析 ===");
        
        String text = textEditor.getContent();
        if (text.isEmpty()) {
            System.out.print("请输入要解析的文本: ");
            text = reader.readLine();
            if (text == null || text.trim().isEmpty()) {
                System.out.println("文本不能为空。");
                printMenu();
                return;
            }
        }
        
        TextParser.ParseResult result = parserFactory.getParser("txt").parse(text);
        
        System.out.println("\n解析结果:");
        System.out.println("----------------------------------------");
        System.out.println("标题: " + result.getTitle());
        System.out.println("分类: " + result.getCategory());
        System.out.println("段落数: " + result.getParagraphs().size());
        
        TextParser.KeyInfo keyInfo = result.getKeyInfo();
        if (!keyInfo.getKeywords().isEmpty()) {
            System.out.println("关键词: " + String.join(", ", keyInfo.getKeywords()));
        }
        if (!keyInfo.getDates().isEmpty()) {
            System.out.println("日期: " + String.join(", ", keyInfo.getDates()));
        }
        if (!keyInfo.getNumbers().isEmpty()) {
            System.out.println("数字: " + String.join(", ", keyInfo.getNumbers()));
        }
        if (!keyInfo.getUrls().isEmpty()) {
            System.out.println("URL: " + String.join(", ", keyInfo.getUrls()));
        }
        if (!keyInfo.getEmails().isEmpty()) {
            System.out.println("邮箱: " + String.join(", ", keyInfo.getEmails()));
        }
        
        if (result.getSummary() != null && !result.getSummary().isEmpty()) {
            System.out.println("\n摘要: " + result.getSummary());
        }
        System.out.println("----------------------------------------");
        
        printMenu();
    }
    
    private static void handleLoadModel() throws IOException {
        System.out.println("\n=== 加载本地模型 ===");
        System.out.println("当前模型状态: " + (textGenerator.isModelLoaded() ? "已加载" : "未加载"));
        
        if (textGenerator.isModelLoaded()) {
            System.out.print("是否重新加载? (y/n): ");
            String choice = reader.readLine();
            if (choice == null || !choice.toLowerCase().startsWith("y")) {
                printMenu();
                return;
            }
        }
        
        System.out.print("请输入模型路径 (直接回车使用默认路径): ");
        String path = reader.readLine();
        
        if (path == null || path.trim().isEmpty()) {
            path = "./models/lite-model";
        }
        
        boolean success = textGenerator.loadModel(path);
        if (success) {
            appConfig.setModelPath(path);
            configManager.saveCurrentConfig();
            System.out.println("模型加载成功: " + textGenerator.getModelName());
        } else {
            System.out.println("模型加载失败。");
        }
        
        printMenu();
    }
    
    private static void handleOpenFile() throws IOException {
        System.out.println("\n=== 打开文件 ===");
        System.out.print("请输入文件路径: ");
        String path = reader.readLine();
        
        if (path == null || path.trim().isEmpty()) {
            System.out.println("路径不能为空。");
            printMenu();
            return;
        }
        
        File file = new File(path.trim());
        if (!file.exists() || !file.isFile()) {
            System.out.println("文件不存在: " + path);
            printMenu();
            return;
        }
        
        try {
            textEditor.loadFromFile(file);
            System.out.println("文件打开成功: " + file.getAbsolutePath());
            System.out.println("文件大小: " + textEditor.getContent().length() + " 字符");
            System.out.println("行数: " + textEditor.getLineCount());
        } catch (IOException e) {
            System.out.println("打开文件失败: " + e.getMessage());
        }
        
        printMenu();
    }
    
    private static void handleSaveFile() throws IOException {
        System.out.println("\n=== 保存文件 ===");
        
        if (textEditor.getCurrentFile() != null) {
            System.out.println("当前文件: " + textEditor.getCurrentFile().getAbsolutePath());
            System.out.print("是否保存到当前文件? (y/n): ");
            String choice = reader.readLine();
            if (choice != null && choice.toLowerCase().startsWith("y")) {
                try {
                    textEditor.save();
                    System.out.println("文件保存成功。");
                } catch (IOException e) {
                    System.out.println("保存失败: " + e.getMessage());
                }
                printMenu();
                return;
            }
        }
        
        System.out.print("请输入保存路径: ");
        String path = reader.readLine();
        
        if (path == null || path.trim().isEmpty()) {
            System.out.println("路径不能为空。");
            printMenu();
            return;
        }
        
        File file = new File(path.trim());
        try {
            textEditor.saveAs(file);
            System.out.println("文件保存成功: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("保存失败: " + e.getMessage());
        }
        
        printMenu();
    }
    
    private static void handleExportFile() throws IOException {
        System.out.println("\n=== 导出文件 ===");
        System.out.println("支持的导出格式:");
        System.out.println("  1. TXT  - 文本文档");
        System.out.println("  2. MD   - Markdown文档");
        System.out.println("  3. HTML - HTML文档");
        System.out.println("  4. JSON - JSON格式");
        System.out.println("  5. RTF  - RTF文档");
        System.out.print("请选择格式 (1-5): ");
        
        String choice = reader.readLine();
        TextExporter.ExportFormat format;
        
        switch (choice) {
            case "1": format = TextExporter.ExportFormat.TXT; break;
            case "2": format = TextExporter.ExportFormat.MARKDOWN; break;
            case "3": format = TextExporter.ExportFormat.HTML; break;
            case "4": format = TextExporter.ExportFormat.JSON; break;
            case "5": format = TextExporter.ExportFormat.RTF; break;
            default:
                System.out.println("无效选择，使用默认TXT格式。");
                format = TextExporter.ExportFormat.TXT;
        }
        
        System.out.print("请输入导出路径: ");
        String path = reader.readLine();
        
        if (path == null || path.trim().isEmpty()) {
            System.out.println("路径不能为空。");
            printMenu();
            return;
        }
        
        File file = new File(path.trim());
        if (!path.contains(".")) {
            file = new File(path.trim() + "." + format.getExtension());
        }
        
        try {
            textExporter.export(textEditor.getContent(), file, format);
            System.out.println("文件导出成功: " + file.getAbsolutePath());
            System.out.println("格式: " + format.getDescription());
        } catch (IOException e) {
            System.out.println("导出失败: " + e.getMessage());
        }
        
        printMenu();
    }
    
    private static void displayCurrentText() {
        System.out.println("\n=== 当前文本 ===");
        
        String content = textEditor.getContent();
        if (content.isEmpty()) {
            System.out.println("(当前文本为空)");
        } else {
            System.out.println("----------------------------------------");
            if (content.length() > 1000) {
                System.out.println(content.substring(0, 1000));
                System.out.println("\n... (文本过长，仅显示前1000字符)");
                System.out.println("总长度: " + content.length() + " 字符");
            } else {
                System.out.println(content);
            }
            System.out.println("----------------------------------------");
            System.out.println("字符数: " + textEditor.getCharacterCount());
            System.out.println("词数: " + textEditor.getWordCount());
            System.out.println("行数: " + textEditor.getLineCount());
        }
        
        if (textEditor.getCurrentFile() != null) {
            System.out.println("关联文件: " + textEditor.getCurrentFile().getAbsolutePath());
        }
        
        printMenu();
    }
    
    // ===== 新增功能：批处理 =====
    
    private static void handleBatchProcessing() throws IOException {
        System.out.println("\n=== 批量文件处理 ===");
        System.out.println("请选择处理类型:");
        System.out.println("  1. 批量润色");
        System.out.println("  2. 批量提取摘要");
        System.out.println("  3. 批量解析");
        System.out.println("  4. 批量格式转换");
        System.out.print("请选择 (1-4): ");
        
        String typeChoice = reader.readLine();
        BatchTask.TaskType taskType;
        
        switch (typeChoice) {
            case "1":
                taskType = BatchTask.TaskType.POLISH;
                if (!checkModelLoaded()) {
                    printMenu();
                    return;
                }
                break;
            case "2":
                taskType = BatchTask.TaskType.SUMMARIZE;
                if (!checkModelLoaded()) {
                    printMenu();
                    return;
                }
                break;
            case "3":
                taskType = BatchTask.TaskType.PARSE;
                break;
            case "4":
                taskType = BatchTask.TaskType.FORMAT_CONVERT;
                break;
            default:
                System.out.println("无效选择。");
                printMenu();
                return;
        }
        
        BatchTask task = new BatchTask(taskType);
        
        System.out.print("请输入文件或目录路径 (多个路径用分号分隔): ");
        String pathsInput = reader.readLine();
        
        if (pathsInput == null || pathsInput.trim().isEmpty()) {
            System.out.println("路径不能为空。");
            printMenu();
            return;
        }
        
        String[] paths = pathsInput.split(";");
        for (String path : paths) {
            File file = new File(path.trim());
            if (file.exists()) {
                if (file.isFile()) {
                    task.addFile(file);
                } else if (file.isDirectory()) {
                    System.out.print("是否包含子目录? (y/n): ");
                    String recursive = reader.readLine();
                    boolean recurse = recursive != null && recursive.toLowerCase().startsWith("y");
                    task.addDirectory(file, recurse);
                }
            }
        }
        
        if (task.getFiles().isEmpty()) {
            System.out.println("没有找到有效的文件。");
            printMenu();
            return;
        }
        
        System.out.println("已选择 " + task.getFiles().size() + " 个文件");
        
        if (taskType == BatchTask.TaskType.FORMAT_CONVERT) {
            System.out.println("支持的目标格式: txt, md, html, json");
            System.out.print("请输入目标格式: ");
            String targetFormat = reader.readLine();
            if (targetFormat != null && !targetFormat.trim().isEmpty()) {
                task.setTargetFormat(targetFormat.trim().toLowerCase());
            }
        }
        
        System.out.print("请输入输出目录 (直接回车使用原目录): ");
        String outputDir = reader.readLine();
        if (outputDir != null && !outputDir.trim().isEmpty()) {
            File dir = new File(outputDir.trim());
            if (!dir.exists()) {
                dir.mkdirs();
            }
            task.setOutputDirectory(outputDir.trim());
        }
        
        System.out.println("\n开始批量处理...");
        
        try {
            BatchResult result = batchProcessor.execute(task);
            
            System.out.println("\n=== 处理完成 ===");
            System.out.println("总文件数: " + result.getTotalFiles());
            System.out.println("成功: " + result.getSuccessCount());
            System.out.println("失败: " + result.getFailedCount());
            System.out.println("成功率: " + String.format("%.1f", result.getSuccessRate()) + "%");
            
            if (result.getFailedCount() > 0) {
                System.out.println("\n失败的文件:");
                for (String fileName : result.getFailedFiles()) {
                    System.out.println("  - " + fileName);
                }
            }
            
        } catch (InterruptedException e) {
            System.out.println("处理被中断: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
        
        printMenu();
    }
    
    // ===== 新增功能：文本对比 =====
    
    private static void handleTextDiff() throws IOException {
        System.out.println("\n=== 文本差异对比 ===");
        System.out.println("请选择对比方式:");
        System.out.println("  1. 输入两段文本");
        System.out.println("  2. 比较两个文件");
        System.out.println("  3. 比较原文与润色结果");
        System.out.print("请选择 (1-3): ");
        
        String choice = reader.readLine();
        
        if ("1".equals(choice)) {
            System.out.print("请输入原文 (按 Ctrl+D 或空行结束): ");
            String original = readMultiLine();
            
            System.out.print("请输入修改后的文本 (按 Ctrl+D 或空行结束): ");
            String modified = readMultiLine();
            
            if (original != null && modified != null) {
                showTextDiff(original, modified);
            }
        } else if ("2".equals(choice)) {
            System.out.print("请输入第一个文件路径: ");
            String path1 = reader.readLine();
            
            System.out.print("请输入第二个文件路径: ");
            String path2 = reader.readLine();
            
            if (path1 != null && path2 != null) {
                File file1 = new File(path1.trim());
                File file2 = new File(path2.trim());
                
                if (file1.exists() && file2.exists()) {
                    try {
                        FileDiffManager.DiffResult result = diffManager.compareFiles(file1, file2);
                        showDiffResult(result);
                    } catch (IOException e) {
                        System.out.println("读取文件失败: " + e.getMessage());
                    }
                } else {
                    System.out.println("文件不存在。");
                }
            }
        } else if ("3".equals(choice)) {
            String current = textEditor.getContent();
            if (current.isEmpty()) {
                System.out.println("当前没有文本，请先打开文件或输入文本。");
                printMenu();
                return;
            }
            
            System.out.println("将使用当前文本作为原文");
            System.out.print("请输入润色后的文本 (按 Ctrl+D 或空行结束): ");
            String modified = readMultiLine();
            
            if (modified != null) {
                showTextDiff(current, modified);
            }
        } else {
            System.out.println("无效选择。");
        }
        
        printMenu();
    }
    
    private static String readMultiLine() throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isEmpty() && sb.length() > 0) {
                break;
            }
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(line);
        }
        return sb.toString();
    }
    
    private static void showTextDiff(String original, String modified) {
        FileDiffManager.DiffResult result = diffManager.compareTexts(original, modified);
        showDiffResult(result);
    }
    
    private static void showDiffResult(FileDiffManager.DiffResult result) {
        System.out.println("\n=== 差异统计 ===");
        System.out.println("相似度: " + String.format("%.1f", result.getSimilarity()) + "%");
        System.out.println("新增行: " + result.getAddedLines());
        System.out.println("删除行: " + result.getDeletedLines());
        System.out.println("修改行: " + result.getModifiedLines());
        
        if (diffManager.hasDifferences(result)) {
            System.out.println("\n=== 控制台差异报告 ===");
            String consoleDiff = diffManager.generateConsoleDiffReport(result);
            System.out.println(consoleDiff);
            
            try {
                System.out.print("\n是否导出HTML差异报告? (y/n): ");
                String exportChoice = reader.readLine();
                if (exportChoice != null && exportChoice.toLowerCase().startsWith("y")) {
                    System.out.print("请输入导出路径: ");
                    String exportPath = reader.readLine();
                    if (exportPath != null && !exportPath.trim().isEmpty()) {
                        File outputFile = new File(exportPath.trim());
                        diffManager.saveHtmlDiffReport(result, outputFile);
                        System.out.println("HTML报告已导出: " + outputFile.getAbsolutePath());
                    }
                }
            } catch (IOException e) {
                System.out.println("导出失败: " + e.getMessage());
            }
        } else {
            System.out.println("\n两个文本完全相同。");
        }
    }
    
    // ===== 新增功能：模板系统 =====
    
    private static void handleTemplateSystem() throws IOException {
        System.out.println("\n=== 模板系统 ===");
        System.out.println("请选择操作:");
        System.out.println("  1. 浏览模板");
        System.out.println("  2. 搜索模板");
        System.out.println("  3. 使用常用模板");
        System.out.println("  4. 创建自定义模板");
        System.out.print("请选择 (1-4): ");
        
        String choice = reader.readLine();
        
        if ("1".equals(choice)) {
            browseTemplates();
        } else if ("2".equals(choice)) {
            searchTemplates();
        } else if ("3".equals(choice)) {
            showFrequentlyUsed();
        } else if ("4".equals(choice)) {
            createCustomTemplate();
        } else {
            System.out.println("无效选择。");
        }
        
        printMenu();
    }
    
    private static void browseTemplates() throws IOException {
        Set<String> categories = templateManager.getAllCategories();
        
        System.out.println("\n=== 模板分类 ===");
        int i = 1;
        for (String category : categories) {
            System.out.println("  " + i + ". " + category);
            i++;
        }
        System.out.println("  0. 查看全部");
        System.out.print("请选择分类: ");
        
        String choice = reader.readLine();
        List<Template> templates;
        
        if ("0".equals(choice)) {
            templates = templateManager.getAllTemplates();
        } else {
            try {
                int idx = Integer.parseInt(choice) - 1;
                String[] cats = categories.toArray(new String[0]);
                if (idx >= 0 && idx < cats.length) {
                    templates = templateManager.getTemplatesByCategory(cats[idx]);
                } else {
                    templates = templateManager.getAllTemplates();
                }
            } catch (NumberFormatException e) {
                templates = templateManager.getAllTemplates();
            }
        }
        
        selectAndUseTemplate(templates);
    }
    
    private static void searchTemplates() throws IOException {
        System.out.print("请输入搜索关键词: ");
        String keyword = reader.readLine();
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }
        
        List<Template> templates = templateManager.searchTemplates(keyword.trim());
        
        if (templates.isEmpty()) {
            System.out.println("没有找到匹配的模板。");
        } else {
            selectAndUseTemplate(templates);
        }
    }
    
    private static void showFrequentlyUsed() throws IOException {
        List<Template> templates = templateManager.getFrequentlyUsed(10);
        
        if (templates.isEmpty()) {
            System.out.println("还没有使用过模板，显示全部模板。");
            templates = templateManager.getAllTemplates();
        } else {
            System.out.println("\n=== 常用模板 (Top 10) ===");
        }
        
        selectAndUseTemplate(templates);
    }
    
    private static void selectAndUseTemplate(List<Template> templates) throws IOException {
        if (templates.isEmpty()) {
            System.out.println("没有可用的模板。");
            return;
        }
        
        System.out.println("\n=== 可用模板 ===");
        for (int i = 0; i < templates.size(); i++) {
            Template t = templates.get(i);
            String icon = t.getIcon() != null ? t.getIcon() + " " : "";
            System.out.println("  " + (i + 1) + ". " + icon + t.getName());
            if (t.getDescription() != null && !t.getDescription().isEmpty()) {
                System.out.println("     " + t.getDescription());
            }
        }
        System.out.print("请选择模板编号: ");
        
        String choice = reader.readLine();
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < templates.size()) {
                useTemplate(templates.get(idx));
            } else {
                System.out.println("无效选择。");
            }
        } catch (NumberFormatException e) {
            System.out.println("无效输入。");
        }
    }
    
    private static void useTemplate(Template template) throws IOException {
        System.out.println("\n=== 使用模板: " + template.getName() + " ===");
        System.out.println(template.getDescription());
        System.out.println();
        
        List<TemplateVariable> variables = template.getVariables();
        Map<String, String> values = new HashMap<>();
        
        if (variables.isEmpty()) {
            System.out.println("该模板没有变量。");
            String result = template.getContent();
            System.out.println("\n=== 模板内容 ===");
            System.out.println(result);
            
            System.out.print("\n是否应用到当前文本? (y/n): ");
            String apply = reader.readLine();
            if (apply != null && apply.toLowerCase().startsWith("y")) {
                textEditor.setContent(result);
                System.out.println("已应用到当前文本。");
            }
            return;
        }
        
        System.out.println("请填写以下变量 (直接回车使用默认值):");
        System.out.println();
        
        for (TemplateVariable var : variables) {
            String required = var.isRequired() ? " [必填]" : " [可选]";
            String defaultValue = var.getDefaultValue() != null ? 
                " (默认: " + var.getDefaultValue() + ")" : "";
            
            System.out.print("  " + var.getName() + required + defaultValue + ": ");
            if (var.getDescription() != null && !var.getDescription().isEmpty()) {
                System.out.println("\n    说明: " + var.getDescription());
                System.out.print("  输入值: ");
            }
            
            String value = reader.readLine();
            if (value != null && !value.trim().isEmpty()) {
                values.put(var.getName(), value);
            }
        }
        
        String result = templateManager.applyTemplate(template, values);
        
        System.out.println("\n=== 生成结果 ===");
        System.out.println("----------------------------------------");
        System.out.println(result);
        System.out.println("----------------------------------------");
        
        System.out.print("\n是否应用到当前文本? (y/n): ");
        String apply = reader.readLine();
        if (apply != null && apply.toLowerCase().startsWith("y")) {
            textEditor.setContent(result);
            System.out.println("已应用到当前文本。");
        }
    }
    
    private static void createCustomTemplate() throws IOException {
        System.out.println("\n=== 创建自定义模板 ===");
        System.out.println("提示: 使用 {{变量名:描述}} 格式定义变量");
        System.out.println("      可选变量: {{变量名?:默认值:描述}}");
        System.out.println();
        
        System.out.print("模板名称: ");
        String name = reader.readLine();
        if (name == null || name.trim().isEmpty()) {
            System.out.println("模板名称不能为空。");
            return;
        }
        
        System.out.print("模板分类 (默认: 自定义): ");
        String category = reader.readLine();
        if (category == null || category.trim().isEmpty()) {
            category = "自定义";
        }
        
        System.out.print("模板描述: ");
        String description = reader.readLine();
        
        System.out.println("请输入模板内容 (输入空行结束):");
        String content = readMultiLine();
        
        if (content == null || content.trim().isEmpty()) {
            System.out.println("模板内容不能为空。");
            return;
        }
        
        Template template = templateManager.createCustomTemplate(
            name.trim(), content, category.trim(), description);
        
        System.out.println("\n模板创建成功!");
        System.out.println("模板ID: " + template.getId());
        System.out.println("变量数: " + template.getVariables().size());
        
        if (!template.getVariables().isEmpty()) {
            System.out.println("检测到的变量:");
            for (TemplateVariable var : template.getVariables()) {
                String req = var.isRequired() ? " [必填]" : " [可选]";
                System.out.println("  - " + var.getName() + req);
            }
        }
    }
    
    // ===== 辅助方法 =====
    
    private static boolean checkModelLoaded() {
        if (textGenerator.isModelLoaded()) {
            return true;
        }
        
        System.out.println("\n警告: AI模型尚未加载。");
        System.out.println("请先选择菜单 5 加载模型。");
        return false;
    }
    
    private static GenerationParams getGenerationParams() {
        return appConfig.toGenerationParams();
    }
    
    private static boolean confirmExit() throws IOException {
        if (textEditor.isModified()) {
            System.out.print("\n当前文本有未保存的更改，确定要退出吗? (y/n): ");
            String choice = reader.readLine();
            return choice != null && choice.toLowerCase().startsWith("y");
        }
        return true;
    }
    
    private static void shutdown() {
        if (textGenerator.isModelLoaded()) {
            textGenerator.unloadModel();
        }
        if (batchProcessor != null) {
            batchProcessor.shutdown();
        }
        System.out.println("\n感谢使用 AI-Lite 智能文本助手！");
    }
}
