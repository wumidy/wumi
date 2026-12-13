package com.wumi.service;

import com.wumi.dto.LoginRequest;
import com.wumi.dto.RegisterRequest;
import org.springframework.web.multipart.MultipartFile;
import com.wumi.vo.LoginVO;

/** 认证服务：注册与登录。 */
public interface AuthService {

    /** 注册新用户。 */
    void register(RegisterRequest req, MultipartFile avatar);

    /** 登录并签发 JWT。 */
    LoginVO login(LoginRequest req);
}
