package com.wumi.service;

import com.wumi.vo.StickerVO;

import java.util.List;

public interface StickerService {

    Long upload(String url, String tag);

    List<StickerVO> list();

    List<StickerVO> mine();
}
