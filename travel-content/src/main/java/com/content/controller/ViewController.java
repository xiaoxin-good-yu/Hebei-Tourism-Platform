package com.content.controller;

import com.common.domain.R;
import com.common.domain.dto.PageDTO;
import com.content.domain.dto.ViewCollectDTO;
import com.content.domain.dto.ViewLikeDTO;
import com.content.domain.vo.ViewDetailVO;
import com.content.domain.vo.ViewHotVO;
import com.content.domain.vo.ViewListVO;
import com.content.service.ViewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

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
                                                @RequestParam(value = "currentLocation", required = false) String currentLocation,
                                                @RequestParam(value = "category", required = false) Integer category,
                                                @RequestParam(value = "distanceType", required = false) Integer distanceType,
                                                @RequestParam(value = "sortType", required = false) Integer sortType) {
        return R.ok(viewService.viewListQuery(name, pageNum, currentLocation, category, distanceType, sortType));
    }

    @ApiOperation("景点详细信息")
    @GetMapping("/detail")
    public R<ViewDetailVO> viewDetailQuery(@RequestParam("viewId") String viewId) {
        return R.ok(viewService.viewDetailQuery(viewId));
    }

    @ApiOperation("收藏景点")
    @PostMapping("/collect")
    public R<Void> collectView(@RequestBody ViewCollectDTO dto) {
        return R.ok(viewService.collectView(dto));
    }

    @ApiOperation("我的收藏")
    @GetMapping("/collect/list")
    public R<PageDTO<ViewListVO>> queryCollectedViews(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum) {
        return R.ok(viewService.queryCollectedViews(pageNum));
    }

    @ApiOperation("判断自己是否对景点进行收藏")
    @GetMapping("/collect/check")
    public R<Set<String>> checkCollection(@RequestParam("ViewIdList") List<String> ViewIdList) {
        return R.ok(viewService.checkCollection(ViewIdList));
    }

    @ApiOperation("查询热门景点列表")
    @GetMapping("/hot")
    public R<List<ViewHotVO>> viewHotListQuery() {
        return R.ok(viewService.viewHotListQuery());
    }

    @ApiOperation("点赞景点")
    @PostMapping("/like")
    public R<Void> likeView(@RequestBody ViewLikeDTO dto) {
        return R.ok(viewService.likeView(dto));
    }

    @ApiOperation("判断自己是否对景点进行点赞")
    @GetMapping("/like/check")
    public R<Boolean> checkLike(@RequestParam("ViewId") String ViewId) {
        return R.ok(viewService.checkLike(ViewId));
    }

    @GetMapping("/image")
    Map<String, String> getImageByViewIdSet(@RequestParam("targetIdSet") Set<String> targetIdSet) {
        return viewService.getImageByViewIdSet(targetIdSet);
    }

    @ApiOperation("统计用户浏览景点任务")
    @PostMapping("/report")
    public R<Void> reportView(@RequestParam("viewId") String viewId) {
        return R.ok(viewService.reportView(viewId));
    }

}
