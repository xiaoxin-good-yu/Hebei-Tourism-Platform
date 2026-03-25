package com.admin.mapper;

import com.admin.domain.dto.RemarkDTO;
import com.admin.domain.po.Comment;
import com.admin.domain.vo.RemarkVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Mapper
* @createDate 2026-03-22 21:04:20
* @Entity com.admin.domain.po.Comment
*/
public interface CommentMapper extends BaseMapper<Comment> {

    List<RemarkVO> queryUserRemark(@Param("dto") RemarkDTO dto, @Param("pageNo") Integer pageNo);

    Long countUserRemark(@Param("dto") RemarkDTO dto);
}




