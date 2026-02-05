package com.remark.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.remark.domain.dto.CommentDTO;
import com.remark.domain.po.Comment;
import com.remark.service.CommentService;
import com.remark.mapper.CommentMapper;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service实现
* @createDate 2026-02-03 16:46:52
*/
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService{

    @Override
    public Void publishComment(CommentDTO commentDTO) {
        return null;
    }
}




