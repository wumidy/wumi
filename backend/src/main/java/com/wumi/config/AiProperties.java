package com.wumi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * DeepSeek 大模型配置（application.yml 的 deepseek.* 段）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "deepseek")
public class AiProperties {

    private String apiKey = "";
    private String baseUrl = "https://api.deepseek.com";
    private String model = "deepseek-chat";
    private int dailyChatLimit = 10;     // 每用户每天聊天次数
    private int dailySummonLimit = 3;    // 每用户每天召唤次数
    private int dailyAutoLimit = 10;     // 每天 AI 主动评论总条数
    private int recentPostLimit = 5;     // 总结帖子时附带最近动态条数
}
