package com.wumi.service;

import com.wumi.dto.LoginRequest;
import com.wumi.dto.RegisterRequest;
import com.wumi.vo.LoginVO;

public interface AuthService {

    void register(RegisterRequest req);

    LoginVO login(LoginRequest req);
}
