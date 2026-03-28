package com.content.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.common.domain.R;
import com.content.domain.dto.GuideQueryDTO;
import com.content.domain.po.Guide;
import com.content.service.GuideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Tag(name = "旅游攻略接口")
@RestController
@RequestMapping("/travel/guide")
@RequiredArgsConstructor
public class GuideController {

    private final GuideService guideService;

    @Operation(summary = "前台分页查询旅游攻略列表")
    @PostMapping("/public/list")
    public R<Page<Guide>> getPublicGuideList(@RequestBody GuideQueryDTO dto) {
        Page<Guide> page = new Page<>(dto.getPageNo(), dto.getPageSize());
        LambdaQueryWrapper<Guide> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(dto.getTitle()), Guide::getTitle, dto.getTitle())
               .eq(StringUtils.hasText(dto.getCategory()), Guide::getCategory, dto.getCategory())
               .orderByDesc(Guide::getCreateTime);
        return R.ok(guideService.page(page, wrapper));
    }

    @Operation(summary = "获取旅游攻略详情")
    @GetMapping("/detail/{id}")
    public R<Guide> getGuideDetail(@PathVariable("id") Long id) {
        // 增加浏览量
        Guide guide = guideService.getById(id);
        if (guide != null) {
            guide.setViewCount(guide.getViewCount() + 1);
            guideService.updateById(guide);
        }
        return R.ok(guide);
    }
}
