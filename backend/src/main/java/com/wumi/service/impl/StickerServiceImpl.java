package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.UserContext;
import com.wumi.entity.Sticker;
import com.wumi.mapper.StickerMapper;
import com.wumi.service.OssService;
import com.wumi.service.StickerService;
import com.wumi.vo.StickerVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 表情包服务：上传（待审核）、全站已通过列表与我的表情包。
 */
@Service
public class StickerServiceImpl implements StickerService {

    private final StickerMapper stickerMapper;
    private final OssService ossService;

    public StickerServiceImpl(StickerMapper stickerMapper, OssService ossService) {
        this.stickerMapper = stickerMapper;
        this.ossService = ossService;
    }

    /** 上传表情包：默认待审核（status=0），标签最多 20 字。 */
    @Override
    public Long upload(String url, String tag) {
        Long userId = UserContext.getRequired();
        if (url == null || url.isBlank()) {
            throw new BusinessException("表情包图片不能为空");
        }
        String t = tag == null ? null : tag.trim();
        if (t != null && t.length() > 20) {
            throw new BusinessException("标签不能超过 20 字");
        }
        Sticker sticker = new Sticker();
        sticker.setUrl(url.trim());
        sticker.setUploaderId(userId);
        sticker.setStatus(0);
        sticker.setTag(t == null || t.isEmpty() ? null : t);
        sticker.setUseCount(0);
        stickerMapper.insert(sticker);
        return sticker.getId();
    }

    /** 全站已通过审核的表情包列表（按使用次数排序）。 */
    @Override
    public List<StickerVO> list() {
        return stickerMapper.findApproved().stream().map(this::toVO).toList();
    }

    /** 我上传的表情包（含所有审核状态）。 */
    @Override
    public List<StickerVO> mine() {
        Long userId = UserContext.getRequired();
        return stickerMapper.findByUser(userId).stream().map(this::toVO).toList();
    }

    private StickerVO toVO(Sticker s) {
        StickerVO vo = new StickerVO();
        vo.setId(s.getId());
        vo.setUrl(ossService.signUrl(s.getUrl()));
        vo.setTag(s.getTag());
        vo.setStatus(s.getStatus());
        vo.setUseCount(s.getUseCount());
        return vo;
    }
}
