package com.remark.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.domain.dto.PageDTO;
import com.remark.domain.dto.CommentDTO;
import com.remark.domain.dto.LikeDTO;
import com.remark.domain.dto.ReplyDTO;
import com.remark.domain.po.Comment;
import com.remark.domain.vo.CommentVO;
import com.remark.domain.vo.ReplyVO;

import java.util.List;
import java.util.Set;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service
* @createDate 2026-02-06 12:09:32
*/
public interface CommentService extends IService<Comment> {

    Void publishComment(CommentDTO commentDTO);

    PageDTO<CommentVO> getCommentList(String targetId, Integer pageNum);

    PageDTO<ReplyVO> getSecondCommentList(String targetId, Long rootId, Integer pageNum);

    Void replyComment(ReplyDTO replyDTO);

    Void like(LikeDTO likeDTO);

    void reviewComment(Comment comment);

    void saveLikeCount();

    Set<Long> checkLike(List<Long> commentIdList);
}
