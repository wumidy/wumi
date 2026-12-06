package com.wumi.service;

import java.util.Map;

public interface AdminService {

    Map<String, Object> audits(int pageNum, int pageSize);

    void approve(Long id);

    void reject(Long id);

    Map<String, Object> users(int pageNum, int pageSize);

    void updateStatus(Long id, int status);

    void resetPassword(Long id, String newPassword);

    Map<String, Object> posts(int pageNum, int pageSize);

    void deletePost(Long id);

    void deleteComment(Long id);
}
