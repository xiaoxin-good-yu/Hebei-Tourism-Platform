package com.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.admin.domain.po.Comment;
import com.admin.service.CommentService;
import com.admin.mapper.CommentMapper;
import org.springframework.stereotype.Service;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service实现
* @createDate 2026-03-22 21:04:20
*/
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment>
    implements CommentService{

}




