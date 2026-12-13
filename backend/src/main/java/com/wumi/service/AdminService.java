package com.wumi.service;

import com.wumi.dto.AdminContentQuery;

import java.util.Map;

/** 管理后台服务：审核、用户管理与内容管理。 */
public interface AdminService {

    /** 分页查询待审核列表。 */
    Map<String, Object> audits(int pageNum, int pageSize);

    /** 审核通过。 */
    void approve(Long id);

    /** 审核驳回。 */
    void reject(Long id);

    /** 分页查询用户列表。 */
    Map<String, Object> users(int pageNum, int pageSize);

    /** 修改用户状态（封禁/解封）。 */
    void updateStatus(Long id, int status);

    /** 重置用户密码。 */
    void resetPassword(Long id, String newPassword);

    /** 分页查询动态列表。 */
    Map<String, Object> posts(AdminContentQuery query);

    /** 删除动态（硬删除并级联）。 */
    void deletePost(Long id);

    /** 删除评论。 */
    void deleteComment(Long id);

    /** 分页查询表情包审核列表。 */
    Map<String, Object> stickerAudits(int pageNum, int pageSize, Integer status);

    /** 表情包审核通过。 */
    void approveSticker(Long id);

    /** 表情包审核驳回。 */
    void rejectSticker(Long id);
}
