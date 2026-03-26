package com.admin.service.impl;

import com.admin.domain.dto.GoodsChangeDTO;
import com.admin.domain.dto.GoodsDTO;
import com.admin.domain.po.PointsGoods;
import com.admin.domain.vo.GoodsPageVO;
import com.admin.domain.vo.GoodsVO;
import com.admin.mapper.PointsGoodsMapper;
import com.admin.service.PointsGoodsService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.exceptions.CommonException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
* @author 86151
* @description 针对表【points_goods(积分商城商品表)】的数据库操作Service实现
* @createDate 2026-03-22 21:04:56
*/
@Service
public class PointsGoodsServiceImpl extends ServiceImpl<PointsGoodsMapper, PointsGoods> implements PointsGoodsService{

    @Override
    public GoodsPageVO queryGoods(GoodsDTO dto) {
        GoodsPageVO goodsPageVO = new GoodsPageVO();

        int pageNo = dto.getPageNo();
        Page<PointsGoods> page = this.lambdaQuery()
                .eq(dto.getStatus() != null, PointsGoods::getStatus, dto.getStatus())
                .eq(dto.getType() != null, PointsGoods::getType, dto.getType())
                .like(dto.getName() != null, PointsGoods::getName, dto.getName())
                .eq(PointsGoods::getIsDeleted, 0)
                .page(new Page<>(pageNo, dto.getPageSize()));

        List<PointsGoods> records = page.getRecords();
        goodsPageVO.setTotal(page.getTotal());

        List<GoodsVO> goodsVOList = new ArrayList<>();
        for (PointsGoods record : records) {
            GoodsVO goodsVO = new GoodsVO();
            goodsVO.setId(record.getId());
            goodsVO.setName(record.getName());
            goodsVO.setPoints(record.getPoints());
            goodsVO.setStock(record.getStock());
            goodsVO.setExchangeCount(record.getExchangeCount());
            goodsVO.setStatus(record.getStatus());
            goodsVO.setType(record.getType());
            goodsVOList.add(goodsVO);
        }
        goodsPageVO.setGoodsVOList(goodsVOList);

        return goodsPageVO;
    }

    @Override
    public void updateGoods(GoodsChangeDTO dto) {
        PointsGoods pointsGoods = new PointsGoods();
        pointsGoods.setId(dto.getId());
        pointsGoods.setName(dto.getName());
        pointsGoods.setImage(dto.getImage());
        pointsGoods.setPoints(dto.getPoints());
        pointsGoods.setType(dto.getType());
        pointsGoods.setTag(dto.getTag());
        pointsGoods.setStock(dto.getStock());
        pointsGoods.setDescription(dto.getDescription());
        pointsGoods.setUpdateTime(LocalDateTime.now());
        this.updateById(pointsGoods);
    }

    @Override
    public GoodsChangeDTO GoodsDetailQuery(Long id) {
        PointsGoods pointsGoods = this.lambdaQuery()
                .eq(PointsGoods::getId, id).one();

        if (pointsGoods == null) {
            throw new CommonException("商品不存在");
        }

        GoodsChangeDTO goodsChangeDTO = new GoodsChangeDTO();
        goodsChangeDTO.setId(pointsGoods.getId());
        goodsChangeDTO.setName(pointsGoods.getName());
        goodsChangeDTO.setImage(pointsGoods.getImage());
        goodsChangeDTO.setPoints(pointsGoods.getPoints());
        goodsChangeDTO.setType(pointsGoods.getType());
        goodsChangeDTO.setTag(pointsGoods.getTag());
        goodsChangeDTO.setStock(pointsGoods.getStock());
        goodsChangeDTO.setDescription(pointsGoods.getDescription());
        return goodsChangeDTO;
    }

    @Override
    public void addGoods(GoodsChangeDTO dto) {
        PointsGoods pointsGoods = new PointsGoods();
        pointsGoods.setName(dto.getName());
        pointsGoods.setImage(dto.getImage());
        pointsGoods.setPoints(dto.getPoints());
        pointsGoods.setType(dto.getType());
        pointsGoods.setTag(dto.getTag());
        pointsGoods.setStock(dto.getStock());
        pointsGoods.setDescription(dto.getDescription());
        pointsGoods.setStatus(0); // 默认下架
        pointsGoods.setExchangeCount(0);
        pointsGoods.setCreateTime(LocalDateTime.now());
        pointsGoods.setUpdateTime(LocalDateTime.now());
        pointsGoods.setIsDeleted(0);
        this.save(pointsGoods);
    }

    @Override
    public void removeGoods(Long id) {
        PointsGoods pointsGoods = this.lambdaQuery()
                .eq(PointsGoods::getId, id).one();
        if (Objects.isNull(pointsGoods)) {
            throw new CommonException("商品不存在");
        }

        pointsGoods.setIsDeleted(1);
        this.updateById(pointsGoods);
    }
}




