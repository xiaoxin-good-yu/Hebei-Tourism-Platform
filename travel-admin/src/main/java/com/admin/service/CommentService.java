package com.admin.service;

import com.admin.domain.dto.RemarkDTO;
import com.admin.domain.po.Comment;
import com.admin.domain.vo.RemarkPageVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service
* @createDate 2026-03-22 21:04:20
*/
public interface CommentService extends IService<Comment> {

    Long queryTotalReviewRemark();

    RemarkPageVO queryUserRemark(RemarkDTO dto);
}
