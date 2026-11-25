package com.peripheral.controller;

import com.peripheral.common.Result;
import com.peripheral.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 统计数据控制器 - 管理员首页仪表盘
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private EvaluateMapper evaluateMapper;
    @Autowired
    private AfterSaleMapper afterSaleMapper;

    /**
     * 获取首页统计数据卡片
     */
    @GetMapping("/cards")
    public Result<?> cards() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.selectCount(null));
        data.put("merchantCount", merchantMapper.selectCount(null));
        data.put("goodsCount", goodsMapper.selectCount(null));
        data.put("orderCount", orderMapper.selectCount(null));
        return Result.success(data);
    }

    /**
     * 近12个月订单量与销售额统计（柱状图+折线图混合）
     */
    @GetMapping("/orderTrend")
    public Result<?> orderTrend() {
        List<Map<String, Object>> list = orderMapper.selectOrderTrend();
        return Result.success(list);
    }

    /**
     * 商品分类分布（饼图）
     */
    @GetMapping("/categoryDistribution")
    public Result<?> categoryDistribution() {
        List<Map<String, Object>> list = goodsMapper.selectCategoryDistribution();
        return Result.success(list);
    }

    /**
     * 销售额汇总（今日/本周/本月/总计）
     */
    @GetMapping("/revenueTrend")
    public Result<?> revenueTrend() {
        Map<String, Object> data = orderMapper.selectRevenueSummary();
        return Result.success(data);
    }

    /**
     * 订单状态分布（饼图）
     */
    @GetMapping("/orderStatusDistribution")
    public Result<?> orderStatusDistribution() {
        List<Map<String, Object>> list = orderMapper.selectOrderStatusDistribution();
        return Result.success(list);
    }

    /**
     * 热门商品排行TOP10（柱状图）
     */
    @GetMapping("/hotGoods")
    public Result<?> hotGoods() {
        List<Map<String, Object>> list = goodsMapper.selectHotGoods();
        return Result.success(list);
    }

    /**
     * 用户画像统计（类型分布 + 状态统计）
     */
    @GetMapping("/userTrend")
    public Result<?> userTrend() {
        Map<String, Object> result = new HashMap<>();
        result.put("typeDistribution", userMapper.selectUserTypeDistribution());
        result.put("stats", userMapper.selectUserStats());
        return Result.success(result);
    }

    /**
     * 商家销售排行TOP5
     */
    @GetMapping("/merchantRank")
    public Result<?> merchantRank() {
        List<Map<String, Object>> list = orderMapper.selectMerchantRank();
        return Result.success(list);
    }
}
