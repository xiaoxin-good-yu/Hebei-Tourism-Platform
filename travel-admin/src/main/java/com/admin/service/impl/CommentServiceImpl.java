package com.admin.service.impl;

import com.admin.domain.dto.RemarkDTO;
import com.admin.domain.po.Comment;
import com.admin.domain.vo.RemarkPageVO;
import com.admin.domain.vo.RemarkVO;
import com.admin.mapper.CommentMapper;
import com.admin.service.CommentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.RemarkConstants;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service实现
* @createDate 2026-03-22 21:04:20
*/
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService{

    @Override
    public Long queryTotalReviewRemark() {
        return this.lambdaQuery()
                .eq(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_WAIT)
                .count();
    }

    @Override
    public RemarkPageVO queryUserRemark(RemarkDTO dto) {
        Long total = this.baseMapper.countUserRemark(dto);

        RemarkPageVO remarkPageVO = new RemarkPageVO();
        if (total == 0) {
            return remarkPageVO;
        }

        Integer pageNo = (dto.getPageNo() - 1) * dto.getPageSize();
        List<RemarkVO> remarkVOList = this.baseMapper.queryUserRemark(dto, pageNo);

        remarkPageVO.setTotal(total);
        remarkPageVO.setRemarkVOList(remarkVOList);
        return remarkPageVO;
    }
}




