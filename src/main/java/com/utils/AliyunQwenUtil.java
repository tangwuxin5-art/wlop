package com.utils;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 阿里云通义千问AI工具类
 */
@Component
public class AliyunQwenUtil {

    @Value("${ai.qwen.api-key:}")
    private String apiKey;

    @Value("${ai.qwen.model:qwen-turbo}")
    private String model;

    /**
     * 发送对话请求
     * @param question 用户问题
     * @return AI回答
     */
    public String chat(String question) {
        try {
            // 如果没有配置API密钥，返回模拟回复（测试用）
            if (apiKey == null || apiKey.isEmpty() || "your_api_key_here".equals(apiKey)) {
                return getMockResponse(question);
            }

            Generation gen = new Generation();

            Message systemMsg = Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content("你是一个专业的健康健身助手，擅长回答健身、饮食、健康管理等方面的问题。请用简洁、专业、友好的语气回答。")
                    .build();

            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(question)
                    .build();

            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(Arrays.asList(systemMsg, userMsg))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();

            GenerationResult result = gen.call(param);

            if (result != null && result.getOutput() != null
                    && result.getOutput().getChoices() != null
                    && !result.getOutput().getChoices().isEmpty()) {
                return result.getOutput().getChoices().get(0).getMessage().getContent();
            } else {
                return "抱歉，我暂时无法回答这个问题。";
            }

        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            e.printStackTrace();
            return "AI服务暂时不可用：" + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "发生错误：" + e.getMessage();
        }
    }

    /**
     * 模拟回复（测试用）
     */
    private String getMockResponse(String question) {
        if (question.contains("健身") || question.contains("运动")) {
            return "健身是一个很好的习惯！建议您每周至少进行150分钟的中等强度有氧运动，配合2-3次力量训练。记得运动前热身，运动后拉伸哦！";
        } else if (question.contains("饮食") || question.contains("吃")) {
            return "健康的饮食应该均衡搭配：蛋白质占20-30%，碳水化合物占45-65%，脂肪占20-35%。多吃蔬菜水果，少吃加工食品！";
        } else if (question.contains("减肥") || question.contains("减脂")) {
            return "科学减肥的关键是：控制饮食+规律运动。建议每天制造500-700千卡的热量缺口，这样每周可以减重0.5-1公斤，健康又持久！";
        } else if (question.contains("肌肉") || question.contains("增肌")) {
            return "增肌需要：1.充足的力量训练 2.足够的蛋白质摄入（每公斤体重1.6-2.2克）3.充足的休息（7-9小时睡眠）4.保持耐心，肌肉增长需要时间！";
        } else if (question.contains("BMI") || question.contains("体重指数")) {
            return "BMI计算公式：体重(kg) ÷ 身高²(m²)。正常范围是18.5-23.9。例如：体重60kg，身高1.7m，BMI=60÷(1.7×1.7)=20.76，属于正常范围。";
        } else if (question.contains("计划") || question.contains("安排")) {
            return "制定健身计划建议：1.明确目标（减脂/增肌/塑形）2.每周3-5次运动 3.有氧+力量结合 4.循序渐进 5.记录 progress。需要我帮您制定具体计划吗？";
        } else {
            return "我是您的智能健康助手！我可以回答关于健身、饮食、减肥、增肌、运动计划等方面的问题。请问有什么可以帮助您的吗？";
        }
    }
}

