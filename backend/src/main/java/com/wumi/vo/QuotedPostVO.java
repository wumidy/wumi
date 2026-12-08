package com.wumi.vo;

import lombok.Data;

/** #引用帖子卡片 VO */
@Data
public class QuotedPostVO {
    private Long id;         // 原帖ID
    private Integer status;  // 0 可看 / 1 无权查看 / 2 原帖已删除
    private String username; // 原帖作者
    private String avatar;   // 原帖作者头像
    private String excerpt;  // 内容摘要（纯文本截断）
    private String thumbUrl; // 首图缩略图
}
