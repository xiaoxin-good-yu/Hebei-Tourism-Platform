package com.admin.controller;

import com.admin.client.AiClient;
import com.admin.domain.dto.*;
import com.admin.domain.po.Comment;
import com.admin.domain.po.Guide;
import com.admin.domain.po.PointsGoods;
import com.admin.domain.vo.*;
import com.admin.service.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.common.constants.RemarkConstants;
import com.common.domain.R;
import com.common.properties.AliOssProperties;
import com.common.utils.AliOssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Api(tags = "管理端接口")
@RestController
@RequestMapping("/travel/admin")
@RequiredArgsConstructor
@Slf4j
public class AdministrationController {

    private final UserService userService;

    private final CommentService commentService;

    private final ViewService viewService;

    private final HotelService hotelService;

    private final PointsGoodsService pointsGoodsService;

    private final AliOssProperties aliOssProperties;

    private final RestaurantService restaurantService;

    private final AiClient aiClient;

    private final GuideService guideService;

    @GetMapping("/total/user")
    @ApiOperation("查询平台用户总量")
    public R<TotalUserVO> queryTotalUser() {
        return R.ok(userService.queryTotalUser());
    }

    @GetMapping("/total/viewCount")
    @ApiOperation("统计本周景点总访问量")
    public R<TotalVO> queryTotalViewCount() {
        return R.ok(userService.queryTotalViewCount());
    }

    @GetMapping("/total/hotelCount")
    @ApiOperation("统计本周酒店总访问量")
    public R<TotalVO> queryTotalHotelCount() {
        return R.ok(userService.queryTotalHotelCount());
    }

    @GetMapping("/total/reviewRemark")
    @ApiOperation("统计待审核评论数")
    public R<Long> queryTotalReviewRemark() {
        return R.ok(commentService.queryTotalReviewRemark());
    }

    @GetMapping("/user/growthTrend")
    @ApiOperation("统计近七日用户增长趋势")
    public R<Map<LocalDate, Long>> queryUserGrowthTrend() {
        return R.ok(userService.queryUserGrowthTrend());
    }

    @GetMapping("/hotView/proportion")
    @ApiOperation("统计热门景点访问量占比")
    public R<List<Map<String, Long>>> queryHotViewProportion() {
        return R.ok(viewService.queryHotViewProportion());
    }

    @GetMapping("/hotView/top")
    @ApiOperation("统计景点点赞量排行top10")
    public R<List<TopVO>> queryHotViewTop() {
        return R.ok(viewService.queryHotViewTop());
    }

    @GetMapping("/hotHotel/top")
    @ApiOperation("统计酒店点赞量排行top10")
    public R<List<TopVO>> queryHotHotelTop() {
        return R.ok(hotelService.queryHotHotelTop());
    }

    @PostMapping("/remark/query")
    @ApiOperation("查询用户评论")
    public R<RemarkPageVO> queryUserRemark(@RequestBody RemarkDTO dto) {
        return R.ok(commentService.queryUserRemark(dto));
    }

    @PostMapping("/remark/approve/{id}")
    @ApiOperation("审核通过用户评论")
    public R<Void> approveUserRemark(@PathVariable Long id) {
        commentService.lambdaUpdate()
                .eq(Comment::getId, id)
                .set(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS)
                .update();
        return R.ok();
    }

    @PostMapping("/remark/refuse/{id}")
    @ApiOperation("审核拒绝用户评论")
    public R<Void> refuseUserRemark(@PathVariable Long id) {
        commentService.lambdaUpdate()
                .eq(Comment::getId, id)
                .set(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_REJECT)
                .update();
        return R.ok();
    }

    @PostMapping("/goods/query")
    @ApiOperation("查询商品列表")
    public R<GoodsPageVO> queryGoods(@RequestBody GoodsDTO dto) {
        return R.ok(pointsGoodsService.queryGoods(dto));
    }

    @PostMapping("/goods/update/status/{id}")
    @ApiOperation("商品上下架")
    public R<Void> updateGoodsStatus(@PathVariable Long id, @RequestParam Integer status) {
        pointsGoodsService.lambdaUpdate()
                .eq(PointsGoods::getId, id)
                .set(PointsGoods::getStatus, status)
                .update();
        return R.ok();
    }

    @PostMapping("/goods/update")
    @ApiOperation("编辑商品信息")
    public R<Void> updateGoods(@RequestBody GoodsChangeDTO dto) {
        pointsGoodsService.updateGoods(dto);
        return R.ok();
    }

    @PostMapping("/goods/detail/{id}")
    @ApiOperation("查询商品详情信息")
    public R<GoodsChangeDTO> GoodsDetailQuery(@PathVariable Long id) {
        return R.ok(pointsGoodsService.GoodsDetailQuery(id));
    }

    @PostMapping("/goods/add")
    @ApiOperation("新增商品信息")
    public R<Void> addGoods(@RequestBody GoodsChangeDTO dto) {
        pointsGoodsService.addGoods(dto);
        return R.ok();
    }

    @PostMapping("/goods/delete/{id}")
    @ApiOperation("删除商品")
    public R<Void> deleteGoods(@PathVariable Long id) {
        pointsGoodsService.removeGoods(id);
        return R.ok();
    }

    @PostMapping("/view/list")
    @ApiOperation("查询景点列表")
    public R<ViewPageVO> queryViewList(@RequestBody ViewDTO dto) {
        return R.ok(viewService.queryViewList(dto));
    }

    @PostMapping("/view/detail/{id}")
    @ApiOperation("查询景点详情信息")
    public R<ViewDetailVO> queryViewDetail(@PathVariable Integer id) {
        return R.ok(viewService.queryViewDetail(id));
    }

    @ApiOperation("文件上传")
    @PostMapping("/upload")
    public R<String> upload(MultipartFile file) {
        log.info("文件上传: {}", file);

        AliOssUtil aliOssUtil = new AliOssUtil(
                aliOssProperties.getEndpoint(),
                aliOssProperties.getAccessKeyId(),
                aliOssProperties.getAccessKeySecret(),
                aliOssProperties.getBucketName());

        try {
            String originalFilename = file.getOriginalFilename();
            String substring = null;
            if (originalFilename != null) {
                substring = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String objectName = UUID.randomUUID() + substring;
            String pathFile = aliOssUtil.upload(file.getBytes(), objectName);
            return R.ok(pathFile);
        } catch (IOException e) {
            log.error("文件上传失败，{}", e.getMessage());
        }
        return R.error("文件上传失败");
    }

    @PostMapping("/view/update")
    @ApiOperation("编辑景点信息")
    public R<Void> updateView(@RequestBody ViewChangeDTO dto) {
        viewService.updateView(dto);
        return R.ok();
    }

    @PostMapping("/view/add")
    @ApiOperation("新增景点信息")
    public R<Void> addView(@RequestBody ViewChangeDTO dto) {
        viewService.addView(dto);
        return R.ok();
    }

    @PostMapping("/view/delete/{id}")
    @ApiOperation("删除景点信息")
    public R<Void> deleteView(@PathVariable Integer id) {
        viewService.deleteView(id);
        return R.ok();
    }

    @PostMapping("/hotel/list")
    @ApiOperation("查询酒店列表")
    public R<HotelPageVO> queryHotelList(@RequestBody HotelDTO dto) {
        return R.ok(hotelService.queryHotelList(dto));
    }

    @PostMapping("/hotel/detail/{id}")
    @ApiOperation("查询酒店详情信息")
    public R<HotelDetailVO> queryHotelDetail(@PathVariable Integer id) {
        return R.ok(hotelService.queryHotelDetail(id));
    }

    @PostMapping("/hotel/update")
    @ApiOperation("编辑酒店信息")
    public R<Void> updateHotel(@RequestBody HotelChangeDTO dto) {
        hotelService.updateHotel(dto);
        return R.ok();
    }

    @PostMapping("/hotel/add")
    @ApiOperation("新增酒店信息")
    public R<Void> addHotel(@RequestBody HotelChangeDTO dto) {
        hotelService.addHotel(dto);
        return R.ok();
    }

    @PostMapping("/hotel/delete/{id}")
    @ApiOperation("删除酒店信息")
    public R<Void> deleteHotel(@PathVariable Integer id) {
        hotelService.deleteHotel(id);
        return R.ok();
    }

    @PostMapping("/restaurant/list")
    @ApiOperation("查询餐厅列表")
    public R<RestaurantPageVO> queryRestaurantList(@RequestBody RestaurantDTO dto) {
        return R.ok(restaurantService.queryRestaurantList(dto));
    }

    @PostMapping("/restaurant/detail/{id}")
    @ApiOperation("查询餐厅详情")
    public R<RestaurantDetailVO> queryRestaurantDetail(@PathVariable Integer id) {
        return R.ok(restaurantService.queryRestaurantDetail(id));
    }

    @PostMapping("/restaurant/update")
    @ApiOperation("编辑餐厅信息")
    public R<Void> updateRestaurant(@RequestBody RestaurantChangeDTO dto) {
        restaurantService.updateRestaurant(dto);
        return R.ok();
    }

    @PostMapping("/restaurant/add")
    @ApiOperation("新增餐厅信息")
    public R<Void> addRestaurant(@RequestBody RestaurantChangeDTO dto) {
        restaurantService.addRestaurant(dto);
        return R.ok();
    }

    @PostMapping("/restaurant/delete/{id}")
    @ApiOperation("删除餐厅信息")
    public R<Void> deleteRestaurant(@PathVariable Integer id) {
        restaurantService.deleteRestaurant(id);
        return R.ok();
    }

    @PostMapping("/ai/refresh")
    @ApiOperation("更新ai知识库")
    public R<Void> refreshAi() {
        aiClient.refreshKnowledgeBase();
        return R.ok();
    }

    @PostMapping(value = "/rag/upload", consumes = "multipart/form-data")
    @ApiOperation("上传外部知识库文档")
    public R<Void> uploadKnowledgeFile(@RequestPart("file") MultipartFile file) {
        aiClient.uploadKnowledgeFile(file);
        return R.ok();
    }

    @Operation(summary = "后台分页查询旅游攻略列表")
    @PostMapping("/guide/list")
    public R<Page<Guide>> getGuideList(@RequestBody GuideQueryDTO dto) {
        Page<Guide> page = new Page<>(dto.getPageNo(), dto.getPageSize());
        LambdaQueryWrapper<Guide> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(dto.getTitle()), Guide::getTitle, dto.getTitle())
                .eq(StringUtils.hasText(dto.getCategory()), Guide::getCategory, dto.getCategory())
                .orderByDesc(Guide::getCreateTime);
        return R.ok(guideService.page(page, wrapper));
    }

    @Operation(summary = "新增旅游攻略")
    @PostMapping("/guide/add")
    public R<Void> addGuide(@RequestBody Guide guide) {
        guide.setCreateTime(LocalDateTime.now());
        guide.setUpdateTime(LocalDateTime.now());
        guideService.save(guide);
        return R.ok();
    }

    @Operation(summary = "更新旅游攻略")
    @PostMapping("/guide/update")
    public R<Void> updateGuide(@RequestBody Guide guide) {
        guide.setUpdateTime(LocalDateTime.now());
        guideService.updateById(guide);
        return R.ok();
    }

    @Operation(summary = "删除旅游攻略")
    @PostMapping("/guide/delete/{id}")
    public R<Void> deleteGuide(@PathVariable("id") Long id) {
        guideService.removeById(id);
        return R.ok();
    }

}
