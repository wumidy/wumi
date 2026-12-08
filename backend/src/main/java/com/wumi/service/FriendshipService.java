package com.wumi.service;

import com.wumi.vo.ApplyVO;
import com.wumi.vo.FriendVO;

import java.util.List;

/** 好友服务：好友列表、搜索、申请与处理。 */
public interface FriendshipService {

    /** 好友列表（直接好友 ∪ 圈子成员） */
    List<FriendVO> friends();

    /** 按用户名搜索 */
    List<FriendVO> search(String keyword);

    /** 发送好友申请 */
    void apply(Long userId);

    /** 收到的好友申请列表 */
    List<ApplyVO> applies();

    /** 处理申请：agree / reject / ignore */
    void handle(Long requestId, String action);

    /** 删除好友（双向解除直接好友） */
    void deleteFriend(Long friendId);
}
