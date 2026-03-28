package com.content.domain.dto;

import com.common.domain.query.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GuideQueryDTO extends PageQuery {

    private String title;

    private String category;
}
