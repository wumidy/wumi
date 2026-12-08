package com.wumi.service;

import com.wumi.dto.UpdateProfileRequest;
import com.wumi.vo.UserHomeVO;
import com.wumi.vo.UserVO;

/** 用户服务：个人信息、资料修改、主页与密码修改。 */
public interface UserService {

    /** 查询当前登录用户信息。 */
    UserVO me();

    /** 修改个人资料。 */
    void updateProfile(UpdateProfileRequest req);

    /** 查询用户主页（个人主页数据）。 */
    UserHomeVO home(Long userId);

    /** 修改密码。 */
    void changePassword(String oldPassword, String newPassword);
}
