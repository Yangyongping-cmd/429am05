package com.ailite.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 文本生成器测试类
 */
public class LiteTextGeneratorTest {
    
    private LiteTextGenerator generator;
    
    @BeforeEach
    void setUp() {
        generator = new LiteTextGenerator();
    }
    
    @Test
    void testInitialState() {
        assertFalse(generator.isModelLoaded());
        assertEquals("LiteTextModel-v1.0", generator.getModelName());
    }
    
    @Test
    void testLoadModel() {
        assertTrue(generator.loadModel("/test/model/path"));
        assertTrue(generator.isModelLoaded());
        assertEquals("/test/model/path", generator.getModelPath());
    }
    
    @Test
    void testUnloadModel() {
        generator.loadModel("/test/path");
        assertTrue(generator.isModelLoaded());
        
        generator.unloadModel();
        assertFalse(generator.isModelLoaded());
        assertNull(generator.getModelPath());
    }
    
    @Test
    void testGenerateTextWithoutModel() {
        String result = generator.generateText("测试", new GenerationParams());
        assertEquals("模型未加载，请先加载模型。", result);
    }
    
    @Test
    void testGenerateTextWithModel() {
        generator.loadModel("/test/path");
        assertTrue(generator.isModelLoaded());
        
        String prompt = "请写一段关于AI的介绍";
        String result = generator.generateText(prompt, new GenerationParams());
        
        assertNotNull(result);
        assertTrue(result.length() > 0);
        assertTrue(result.contains(prompt));
    }
    
    @Test
    void testPolishText() {
        generator.loadModel("/test/path");
        
        String original = "这 是 一 段 测 试 文 本.";
        String result = generator.polishText(original, new GenerationParams());
        
        assertNotNull(result);
        assertTrue(result.length() > 0);
    }
    
    @Test
    void testExtractSummary() {
        generator.loadModel("/test/path");
        
        String longText = "这是一个很长的测试文本。第一段落是关于人工智能的介绍。人工智能是计算机科学的一个分支。" +
            "第二段落讲述了AI的应用场景。AI可以应用在医疗、金融、教育等多个领域。" +
            "第三段落展望了未来的发展。未来AI将更加智能化，为人类带来更多便利。";
        
        String summary = generator.extractSummary(longText, 50, new GenerationParams());
        
        assertNotNull(summary);
        assertTrue(summary.length() <= 100);
    }
    
    @Test
    void testGenerationParamsDefaults() {
        GenerationParams params = new GenerationParams();
        
        assertEquals(500, params.getMaxTokens());
        assertEquals(0.7, params.getTemperature(), 0.01);
        assertEquals(0.9, params.getTopP(), 0.01);
        assertEquals(50, params.getTopK());
        assertEquals(1.1, params.getRepetitionPenalty(), 0.01);
        assertEquals(GenerationParams.GenerationMode.BALANCED, params.getMode());
    }
    
    @Test
    void testGenerationParamsPresets() {
        GenerationParams creative = new GenerationParams(GenerationParams.GenerationMode.CREATIVE);
        assertEquals(1.2, creative.getTemperature(), 0.01);
        assertEquals(100, creative.getTopK());
        
        GenerationParams precise = new GenerationParams(GenerationParams.GenerationMode.PRECISE);
        assertEquals(0.3, precise.getTemperature(), 0.01);
        assertEquals(20, precise.getTopK());
        
        GenerationParams summary = new GenerationParams(GenerationParams.GenerationMode.SUMMARY);
        assertEquals(200, summary.getMaxTokens());
    }
    
    @Test
    void testTemperatureClamping() {
        GenerationParams params = new GenerationParams();
        
        params.setTemperature(-1.0);
        assertEquals(0.0, params.getTemperature(), 0.01);
        
        params.setTemperature(3.0);
        assertEquals(2.0, params.getTemperature(), 0.01);
        
        params.setTemperature(1.5);
        assertEquals(1.5, params.getTemperature(), 0.01);
    }
}
