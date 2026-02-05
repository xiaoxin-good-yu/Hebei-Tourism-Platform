package com.remark.service;

import com.remark.domain.dto.CommentDTO;
import com.remark.domain.po.Comment;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service
* @createDate 2026-02-03 16:46:52
*/
public interface CommentService extends IService<Comment> {

    Void publishComment(CommentDTO commentDTO);
}
