package com.buka.ai.service;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.buka.ai.config.RabbitMQConfig;
import com.buka.common.core.constant.MqTopicConstant;
import com.buka.common.pojo.dto.AuditResultDTO;
import com.buka.common.pojo.dto.ContentGenerateRequest;
import com.buka.common.pojo.dto.ContentGenerateResponse;
import com.buka.common.pojo.dto.PricingSuggestRequest;
import com.buka.common.pojo.dto.PricingSuggestResponse;
import com.buka.common.pojo.dto.ProductAuditDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIAuditService {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${dashscope.api-key}")
    private String apiKey;

    /**
     * 执行商品内容审核
     */
    public void auditProduct(ProductAuditDTO dto) {
        AuditResultDTO result = new AuditResultDTO();
        result.setProductId(dto.getProductId());

        try {
            // 1. 构造 Prompt (提示词工程)
            String prompt = String.format("""
                你是一个二手交易平台的内容审核员。请审核以下商品内容是否违规。
                违规类型包括：涉政、涉黄、涉暴、违禁品（枪支、药品等）、虚假宣传。
                
                商品标题：%s
                商品描述：%s
                
                请仅返回JSON格式，不要包含其他文字：
                {"status": 1, "rejectReason": ""}  (1表示通过)
                {"status": 2, "rejectReason": "具体原因"}  (2表示驳回)
                """, dto.getTitle(), dto.getDescription() == null ? "" : dto.getDescription());

            // 2. 调用通义千问 API (Qwen-Turbo 性价比最高)
            Generation gen = new Generation();
            System.setProperty("DASHSCOPE_API_KEY", apiKey);

            GenerationParam param = GenerationParam.builder()
                    .model("qwen-turbo")
                    .messages(Arrays.asList(
                            Message.builder().role(Role.SYSTEM.getValue()).content("You are a helpful assistant.").build(),
                            Message.builder().role(Role.USER.getValue()).content(prompt).build()
                    ))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .temperature(0.0f) // 设为0，结果最稳定
                    .build();

            GenerationResult response = gen.call(param);
            String text = response.getOutput().getChoices().get(0).getMessage().getContent();
            
            // 3. 解析 AI 返回的 JSON
            AuditResultDTO aiResult = objectMapper.readValue(text, AuditResultDTO.class);
            result.setStatus(aiResult.getStatus());
            result.setRejectReason(aiResult.getRejectReason());

        } catch (Exception e) {
            log.error("AI审核异常，商品ID: {}", dto.getProductId(), e);
            // 异常情况下转为人工审核
            result.setStatus(0); 
            result.setRejectReason("AI审核异常，转人工处理");
        }

        // 4. 发送审核结果回 Product 服务
        rabbitTemplate.convertAndSend(
                MqTopicConstant.EXCHANGE_AUDIT_RESULT,
                MqTopicConstant.ROUTING_KEY_AUDIT_RESULT,
                result
        );
        log.info("AI审核完成，商品ID: {}, 结果: {}", dto.getProductId(), result.getStatus());
    }

    /**
     * AI定价建议
     */
    public PricingSuggestResponse suggestPrice(PricingSuggestRequest request) {
        try {
            // 1. 构造 Prompt
            String prompt = String.format("""
                你是一个专业的二手商品定价专家。请根据以下商品信息给出合理的定价建议。
                
                商品信息：
                - 标题：%s
                - 描述：%s
                - 分类：%s
                - 原价：%s元
                - 新旧程度：%s
                - 地区：%s
                - 卖家期望价：%s元
                
                请综合考虑以下因素：
                1. 商品折旧率（根据新旧程度）
                2. 市场供需情况
                3. 品牌保值率
                4. 配件完整性
                5. 地区消费水平
                
                请仅返回JSON格式，不要包含其他文字或markdown标记：
                {
                    "suggestedPrice": 建议售价(数字),
                    "minPrice": 建议最低价(数字),
                    "maxPrice": 建议最高价(数字),
                    "reasoning": "定价理由说明",
                    "marketDemand": 市场热度(1-冷门,2-一般,3-热门,4-非常热门),
                    "quickSalePrice": 快速出售价格(数字)
                }
                """, 
                request.getTitle(),
                request.getDescription() == null ? "无" : request.getDescription(),
                request.getCategoryName() == null ? "未分类" : request.getCategoryName(),
                request.getOriginalPrice() == null ? "未知" : request.getOriginalPrice().toString(),
                request.getCondition() == null ? "未知" : request.getCondition(),
                request.getLocation() == null ? "未知" : request.getLocation(),
                request.getExpectedPrice() == null ? "无" : request.getExpectedPrice().toString()
            );

            // 2. 调用通义千问 API
            Generation gen = new Generation();
            System.setProperty("DASHSCOPE_API_KEY", apiKey);

            GenerationParam param = GenerationParam.builder()
                    .model("qwen-turbo")
                    .messages(Arrays.asList(
                            Message.builder().role(Role.SYSTEM.getValue()).content("You are a professional pricing expert.").build(),
                            Message.builder().role(Role.USER.getValue()).content(prompt).build()
                    ))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .temperature(0.1f) // 稍微增加一点创造性
                    .build();

            GenerationResult response = gen.call(param);
            String text = response.getOutput().getChoices().get(0).getMessage().getContent();
            
            log.info("AI定价原始响应: {}", text);
            
            // 3. 解析 AI 返回的 JSON
            return objectMapper.readValue(text, PricingSuggestResponse.class);

        } catch (Exception e) {
            log.error("AI定价建议异常", e);
            throw new RuntimeException("AI定价服务暂时不可用，请稍后重试");
        }
    }

    /**
     * AI商品文案生成
     */
    public ContentGenerateResponse generateContent(ContentGenerateRequest request) {
        try {
            // 1. 根据风格设置不同的提示词
            String styleDesc = switch (request.getStyle()) {
                case 1 -> "简洁专业风格：语言精炼，重点突出，适合理性买家";
                case 3 -> "活泼吸引风格：使用emoji和生动语言，吸引年轻买家";
                default -> "详细友好风格：信息全面，语气亲切，建立信任感";
            };

            // 2. 构造 Prompt
            String prompt = String.format("""
                你是一个专业的二手商品文案撰写专家。请根据以下商品信息生成优质的销售文案。
                
                商品信息：
                - 标题：%s
                - 分类：%s
                - 关键信息：%s
                - 新旧程度：%s
                - 购买时间：%s
                - 使用情况：%s
                - 瑕疵说明：%s
                - 配件清单：%s
                - 转手原因：%s
                
                文案风格要求：%s
                
                请生成以下内容：
                1. 优化后的商品标题（突出卖点，控制在30字以内）
                2. 详细的商品描述（结构清晰，包含商品状态、配件、转手原因等）
                3. 推荐标签（3-5个，用逗号分隔）
                
                请仅返回JSON格式，不要包含其他文字或markdown标记：
                {
                    "optimizedTitle": "优化后的标题",
                    "description": "完整的商品描述文案",
                    "tags": "标签1,标签2,标签3",
                    "styleDescription": "文案风格说明"
                }
                
                注意：
                - 描述要真实可信，不要夸大
                - 突出商品优势和性价比
                - 如果有瑕疵要如实说明，建立信任
                - 适当使用换行和符号让文案更易读
                """, 
                request.getTitle(),
                request.getCategoryName() == null ? "未分类" : request.getCategoryName(),
                request.getKeyFeatures(),
                request.getCondition() == null ? "未知" : request.getCondition(),
                request.getPurchaseTime() == null ? "未知" : request.getPurchaseTime(),
                request.getUsageDescription() == null ? "正常使用" : request.getUsageDescription(),
                request.getDefects() == null ? "无明显瑕疵" : request.getDefects(),
                request.getAccessories() == null ? "标准配件" : request.getAccessories(),
                request.getSellReason() == null ? "个人闲置" : request.getSellReason(),
                styleDesc
            );

            // 3. 调用通义千问 API
            Generation gen = new Generation();
            System.setProperty("DASHSCOPE_API_KEY", apiKey);

            GenerationParam param = GenerationParam.builder()
                    .model("qwen-turbo")
                    .messages(Arrays.asList(
                            Message.builder().role(Role.SYSTEM.getValue()).content("You are a professional copywriter for second-hand products.").build(),
                            Message.builder().role(Role.USER.getValue()).content(prompt).build()
                    ))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .temperature(0.7f) // 较高的温度增加创造性
                    .build();

            GenerationResult response = gen.call(param);
            String text = response.getOutput().getChoices().get(0).getMessage().getContent();
            
            log.info("AI文案生成原始响应: {}", text);
            
            // 4. 解析 AI 返回的 JSON
            ContentGenerateResponse result = objectMapper.readValue(text, ContentGenerateResponse.class);
            result.setStyleDescription(styleDesc.split("：")[0]);
            return result;

        } catch (Exception e) {
            log.error("AI文案生成异常", e);
            throw new RuntimeException("AI文案生成服务暂时不可用，请稍后重试");
        }
    }
}