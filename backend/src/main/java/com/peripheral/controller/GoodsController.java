package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.*;
import com.peripheral.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 商品控制器
 * 包含商品的增删改查、审核、上下架等功能
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private CollectMapper collectMapper;

    /**
     * 分页查询商品列表（前台展示，仅查询已上架商品）
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) String sortField,
                          @RequestParam(required = false) String sortOrder) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getAuditStatus, 1).eq(Goods::getShelfStatus, 1);

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Goods::getGoodsName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        // 排序
        if ("sales".equals(sortField)) {
            wrapper.orderByDesc(Goods::getSales);
        } else if ("price".equals(sortField)) {
            if ("asc".equals(sortOrder)) {
                wrapper.orderByAsc(Goods::getPrice);
            } else {
                wrapper.orderByDesc(Goods::getPrice);
            }
        } else {
            wrapper.orderByDesc(Goods::getPublishTime);
        }

        Page<Goods> result = goodsMapper.selectPage(new Page<>(page, size), wrapper);
        // 填充分类名称和商家名称
        fillGoodsInfo(result.getRecords());
        return Result.success(result);
    }

    /**
     * 管理员/商家查询商品列表（包含所有状态）
     */
    @GetMapping("/manage/list")
    public Result<?> manageList(@RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) Integer auditStatus,
                                @RequestParam(required = false) Integer shelfStatus,
                                @RequestParam(required = false) Long merchantId,
                                @RequestAttribute Long userId,
                                @RequestAttribute Integer userType) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();

        // 商家只能查看自己的商品
        if (userType == 3) {
            Merchant merchant = merchantMapper.selectOne(
                    new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId)
            );
            if (merchant != null) {
                wrapper.eq(Goods::getMerchantId, merchant.getId());
            }
        }
        if (merchantId != null && userType == 1) {
            wrapper.eq(Goods::getMerchantId, merchantId);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Goods::getGoodsName, keyword);
        }
        if (auditStatus != null) {
            wrapper.eq(Goods::getAuditStatus, auditStatus);
        }
        if (shelfStatus != null) {
            wrapper.eq(Goods::getShelfStatus, shelfStatus);
        }
        wrapper.orderByDesc(Goods::getPublishTime);

        Page<Goods> result = goodsMapper.selectPage(new Page<>(page, size), wrapper);
        fillGoodsInfo(result.getRecords());
        return Result.success(result);
    }

    /**
     * 商品详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            return Result.fail("商品不存在");
        }
        // 分类名称
        Category category = categoryMapper.selectById(goods.getCategoryId());
        if (category != null) {
            goods.setCategoryName(category.getCategoryName());
        }
        // 商家名称
        Merchant merchant = merchantMapper.selectById(goods.getMerchantId());
        if (merchant != null) {
            goods.setShopName(merchant.getShopName());
        }
        return Result.success(goods);
    }

    /**
     * 发布商品（商家）
     */
    @PostMapping("/publish")
    public Result<?> publish(@RequestAttribute Long userId, @RequestBody Goods goods) {
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId)
        );
        if (merchant == null) {
            return Result.fail("商家信息不存在");
        }
        goods.setMerchantId(merchant.getId());
        goods.setAuditStatus(0); // 待审核
        goods.setShelfStatus(0); // 下架
        goods.setSales(0);
        goods.setPublishTime(new Date());
        goodsMapper.insert(goods);
        return Result.success("商品发布成功，请等待审核");
    }

    /**
     * 修改商品
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Goods goods) {
        goods.setUpdateTime(new Date());
        goodsMapper.updateById(goods);
        return Result.success("修改成功");
    }

    /**
     * 商品审核（管理员）
     */
    @PutMapping("/audit/{id}")
    public Result<?> audit(@PathVariable Long id, @RequestBody Goods goods) {
        Goods update = new Goods();
        update.setId(id);
        update.setAuditStatus(goods.getAuditStatus());
        update.setAuditRemark(goods.getAuditRemark());
        update.setAuditTime(new Date());
        // 审核通过自动上架
        if (goods.getAuditStatus() == 1) {
            update.setShelfStatus(1);
        }
        goodsMapper.updateById(update);
        return Result.success("审核操作成功");
    }

    /**
     * 商品上下架
     */
    @PutMapping("/shelf/{id}")
    public Result<?> updateShelf(@PathVariable Long id, @RequestBody Goods goods) {
        Goods update = new Goods();
        update.setId(id);
        update.setShelfStatus(goods.getShelfStatus());
        goodsMapper.updateById(update);
        return Result.success("操作成功");
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        goodsMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 填充商品的分类名称和商家名称
     */
    private void fillGoodsInfo(List<Goods> goodsList) {
        for (Goods goods : goodsList) {
            Category category = categoryMapper.selectById(goods.getCategoryId());
            if (category != null) {
                goods.setCategoryName(category.getCategoryName());
            }
            Merchant merchant = merchantMapper.selectById(goods.getMerchantId());
            if (merchant != null) {
                goods.setShopName(merchant.getShopName());
            }
        }
    }
}
