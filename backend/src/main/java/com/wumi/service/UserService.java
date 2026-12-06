package com.wumi.service;

import com.wumi.dto.UpdateProfileRequest;
import com.wumi.vo.UserHomeVO;
import com.wumi.vo.UserVO;

public interface UserService {

    UserVO me();

    void updateProfile(UpdateProfileRequest req);

    UserHomeVO home(Long userId);

    void changePassword(String oldPassword, String newPassword);
}
