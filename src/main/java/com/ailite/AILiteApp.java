package com.ailite;

import com.ailite.config.AppConfig;
import com.ailite.config.ConfigManager;
import com.ailite.editor.TextEditor;
import com.ailite.editor.TextExporter;
import com.ailite.model.GenerationParams;
import com.ailite.model.LiteTextGenerator;
import com.ailite.parser.ParserFactory;
import com.ailite.parser.TextParser;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * AI-Lite 智能文本助手 - 命令行版本
 * 不依赖JavaFX的轻量级入口
 */
public class AILiteApp {
    
    private static ConfigManager configManager;
    private static AppConfig appConfig;
    private static LiteTextGenerator textGenerator;
    private static TextEditor textEditor;
    private static TextExporter textExporter;
    private static ParserFactory parserFactory;
    private static BufferedReader reader;
    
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
        System.out.println("  0. 退出");
        System.out.println("========================================");
        System.out.print("请选择操作 (0-9): ");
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
        
        // 如果没有扩展名，自动添加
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
        System.out.println("\n感谢使用 AI-Lite 智能文本助手！");
    }
}
