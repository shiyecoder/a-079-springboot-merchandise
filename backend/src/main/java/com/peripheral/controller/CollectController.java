package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.Collect;
import com.peripheral.entity.Goods;
import com.peripheral.mapper.CollectMapper;
import com.peripheral.mapper.GoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏控制器
 */
@RestController
@RequestMapping("/api/collect")
public class CollectController {

    @Autowired
    private CollectMapper collectMapper;
    @Autowired
    private GoodsMapper goodsMapper;

    /**
     * 收藏列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestAttribute Long userId,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size) {
        Page<Collect> result = collectMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Collect>().eq(Collect::getUserId, userId)
                        .orderByDesc(Collect::getCreateTime));
        for (Collect collect : result.getRecords()) {
            Goods goods = goodsMapper.selectById(collect.getGoodsId());
            collect.setGoods(goods);
        }
        return Result.success(result);
    }

    /**
     * 添加/取消收藏（切换）
     */
    @PostMapping("/toggle")
    public Result<?> toggle(@RequestAttribute Long userId, @RequestBody Collect collect) {
        Collect existing = collectMapper.selectOne(
                new LambdaQueryWrapper<Collect>()
                        .eq(Collect::getUserId, userId)
                        .eq(Collect::getGoodsId, collect.getGoodsId()));
        if (existing != null) {
            collectMapper.deleteById(existing.getId());
            return Result.success("已取消收藏");
        } else {
            collect.setUserId(userId);
            collectMapper.insert(collect);
            return Result.success("收藏成功");
        }
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/check/{goodsId}")
    public Result<?> check(@RequestAttribute Long userId, @PathVariable Long goodsId) {
        Long count = collectMapper.selectCount(
                new LambdaQueryWrapper<Collect>()
                        .eq(Collect::getUserId, userId)
                        .eq(Collect::getGoodsId, goodsId));
        return Result.success(count > 0);
    }
}
