package com.remark.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.remark.domain.dto.CommentDTO;
import com.remark.domain.dto.LikeDTO;
import com.remark.domain.dto.ReplyDTO;
import com.remark.domain.vo.CommentVO;
import com.remark.domain.vo.ReplyVO;
import com.remark.service.CommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/travel/remark")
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

    @ApiOperation("获取评论列表")
    @GetMapping("/list")
    public R<PageDTO<CommentVO>> getCommentList(@RequestParam("targetId") String targetId,
                                                @RequestParam(value = "pageNum") Integer pageNum) {
        return R.ok(commentService.getCommentList(targetId, pageNum));
    }

    @ApiOperation("获取二级评论列表")
    @GetMapping("/list/second")
    public R<PageDTO<ReplyVO>> getSecondCommentList(@RequestParam("targetId") String targetId,
                                                 @RequestParam("rootId") Long rootId,
                                                 @RequestParam(value = "pageNum") Integer pageNum) {
        return R.ok(commentService.getSecondCommentList(targetId, rootId, pageNum));
    }

    @ApiOperation("回复评论")
    @PostMapping("/reply")
    public R<Void> replyComment(@RequestBody ReplyDTO replyDTO) {
        return R.ok(commentService.replyComment(replyDTO));
    }

    @ApiOperation("点赞和取消点赞")
    @PostMapping("/like")
    public R<Void> like(@RequestBody LikeDTO likeDTO) {
        return R.ok(commentService.like(likeDTO));
    }

    @ApiOperation("判断自己是否对评论进行点赞")
    @GetMapping("/like/check")
    public R<Set<Long>> checkLike(@RequestParam("commentIdList") List<Long> commentIdList) {
        return R.ok(commentService.checkLike(commentIdList));
    }
}
