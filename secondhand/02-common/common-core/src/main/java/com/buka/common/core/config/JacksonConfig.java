package com.buka.common.core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import java.text.SimpleDateFormat;

/**
 * Jackson配置类 - 解决Long类型精度丢失问题
 * 
 * 问题说明：
 * JavaScript的Number类型只能安全表示 -2^53 到 2^53 之间的整数（约16位）
 * Java的Long类型是64位，超过JavaScript安全范围时会丢失精度
 * 
 * 解决方案：
 * 将Long类型序列化为String类型，避免前端精度丢失
 */
@Configuration
@ConditionalOnClass(ObjectMapper.class)
public class JacksonConfig {

    /**
     * 配置ObjectMapper，将Long类型序列化为String
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // 设置日期格式
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        
        // 创建SimpleModule，注册Long类型的自定义序列化器
        SimpleModule simpleModule = new SimpleModule();
        // 将Long类型序列化为String
        simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
        simpleModule.addSerializer(long.class, ToStringSerializer.instance);
        
        objectMapper.registerModule(simpleModule);
        
        return objectMapper;
    }
}
