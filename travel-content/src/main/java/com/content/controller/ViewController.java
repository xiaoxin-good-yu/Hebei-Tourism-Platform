package com.content.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.content.domain.vo.ViewDetailVO;
import com.content.domain.vo.ViewListVO;
import com.content.service.ViewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/travel/view")
@Slf4j
@RequiredArgsConstructor
@Api(tags = "景点接口")
public class ViewController {

    private final ViewService viewService;

    @ApiOperation("查询景点列表")
    @GetMapping("/list")
    public R<PageDTO<ViewListVO>> viewListQuery(@RequestParam(value = "name", required = false) String name,
                                                @RequestParam("pageNum") Integer pageNum,
                                                @RequestParam(value = "currentLocation") String currentLocation,
                                                @RequestParam(value = "type", required = false) Integer type,
                                                @RequestParam(value = "distanceType", required = false) Integer distanceType,
                                                @RequestParam(value = "sortType", required = false) Integer sortType) {
        return R.ok(viewService.viewListQuery(name, pageNum, currentLocation, type, distanceType, sortType));
    }

    @ApiOperation("景点详细信息")
    @GetMapping("/detail")
    public R<ViewDetailVO> viewDetailQuery(@RequestParam("viewId") String viewId) {
        return R.ok(viewService.viewDetailQuery(viewId));
    }

}
