package com.wumi.service;

import com.wumi.vo.StickerVO;

import java.util.List;

/** 表情包服务：上传、公开列表与我的表情包。 */
public interface StickerService {

    /** 上传表情包（提交审核），返回表情包 ID。 */
    Long upload(String url, String tag);

    /** 查询已审核通过的公开表情包列表。 */
    List<StickerVO> list();

    /** 查询我的表情包列表。 */
    List<StickerVO> mine();
}
