package com.remark.controller;

import com.common.domain.R;
import com.remark.domain.dto.CommentDTO;
import com.remark.service.CommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/remark")
@Slf4j
@RequiredArgsConstructor
@Api(tags = "评论模块")
public class RemarkController {

    private final CommentService commentService;

    @ApiOperation("发表评论")
    @PostMapping("/publish")
    public R<Void> publishComment(@RequestBody CommentDTO commentDTO) {
        return R.ok(commentService.publishComment(commentDTO));
    }
}
