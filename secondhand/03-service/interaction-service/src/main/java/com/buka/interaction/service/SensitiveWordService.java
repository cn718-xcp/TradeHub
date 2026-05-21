package com.buka.interaction.service;

import com.github.houbb.sensitive.word.api.IWordReplace;
import com.github.houbb.sensitive.word.api.IWordResult;
import com.github.houbb.sensitive.word.api.IWordContext;
import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

/**
 * 敏感词过滤服务
 */
@Service
public class SensitiveWordService {

    private SensitiveWordBs sensitiveWordBs;

    @PostConstruct
    public void init() {
        // 初始化敏感词工具类
        sensitiveWordBs = SensitiveWordBs.newInstance()
                .ignoreCase(true)      // 忽略大小写
                .ignoreWidth(true)     // 忽略半角全角
                .ignoreNumStyle(true)  // 忽略数字格式
                .ignoreChineseStyle(true) // 忽略中文格式
                .ignoreEnglishStyle(true) // 忽略英文格式
                .ignoreRepeat(false)   // 不忽略重复字符
                .enableNumCheck(false) // 是否启用数字检测
                .enableEmailCheck(false) // 是否启用邮箱检测
                .enableUrlCheck(false) // 是否启用链接检测
                .wordReplace(new IWordReplace() {
                    @Override
                    public void replace(StringBuilder stringBuilder, char[] chars, IWordResult wordResult, IWordContext wordContext) {
                        // 将敏感词替换为 ***
                        int length = wordResult.endIndex() - wordResult.startIndex();
                        for (int i = 0; i < length; i++) {
                            stringBuilder.append("*");
                        }
                    }
                })
                .init();
    }

    /**
     * 检查文本中是否包含敏感词
     * @param text 待检查的文本
     * @return true-包含敏感词，false-不包含敏感词
     */
    public boolean containsSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return sensitiveWordBs.contains(text);
    }

    /**
     * 过滤文本中的敏感词（替换为***）
     * @param text 待过滤的文本
     * @return 过滤后的文本
     */
    public String filter(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return sensitiveWordBs.replace(text);
    }

    /**
     * 验证文本是否包含敏感词，如果包含则抛出异常
     * @param text 待验证的文本
     * @throws IllegalArgumentException 如果包含敏感词
     */
    public void validate(String text) {
        if (containsSensitiveWord(text)) {
            throw new IllegalArgumentException("内容包含敏感词汇，请修改后重新提交");
        }
    }
}
