package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.AfterSale;
import com.peripheral.entity.Merchant;
import com.peripheral.entity.Order;
import com.peripheral.mapper.AfterSaleMapper;
import com.peripheral.mapper.MerchantMapper;
import com.peripheral.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 售后控制器
 */
@RestController
@RequestMapping("/api/afterSale")
public class AfterSaleController {

    @Autowired
    private AfterSaleMapper afterSaleMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private MerchantMapper merchantMapper;

    /**
     * 用户申请售后
     */
    @PostMapping("/apply")
    public Result<?> apply(@RequestAttribute Long userId, @RequestBody AfterSale afterSale) {
        afterSale.setUserId(userId);
        afterSale.setHandleStatus(0);
        afterSaleMapper.insert(afterSale);
        if (afterSale.getOrderId() != null) {
            Order update = new Order();
            update.setId(afterSale.getOrderId());
            update.setOrderStatus(4);
            orderMapper.updateById(update);
        }
        return Result.success("售后申请提交成功");
    }

    /**
     * 用户的售后列表
     */
    @GetMapping("/myList")
    public Result<?> myList(@RequestAttribute Long userId,
                            @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(afterSaleMapper.selectPageWithOrder(
                new Page<>(page, size), userId, null, null));
    }

    /**
     * 商家售后列表
     */
    @GetMapping("/merchantList")
    public Result<?> merchantList(@RequestAttribute Long userId,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size,
                                  @RequestParam(required = false) Integer status) {
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId));
        if (merchant == null) {
            return Result.fail("商家信息不存在");
        }
        return Result.success(afterSaleMapper.selectPageWithOrder(
                new Page<>(page, size), null, merchant.getId(), status));
    }

    /**
     * 管理员售后列表
     */
    @GetMapping("/adminList")
    public Result<?> adminList(@RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size,
                               @RequestParam(required = false) Integer status) {
        return Result.success(afterSaleMapper.selectPageWithOrder(
                new Page<>(page, size), null, null, status));
    }

    /**
     * 根据订单ID查询售后记录
     */
    @GetMapping("/byOrder/{orderId}")
    public Result<?> getByOrderId(@PathVariable Long orderId) {
        AfterSale afterSale = afterSaleMapper.selectOne(
                new LambdaQueryWrapper<AfterSale>()
                        .eq(AfterSale::getOrderId, orderId)
                        .orderByDesc(AfterSale::getApplyTime)
                        .last("LIMIT 1"));
        if (afterSale != null && afterSale.getOrderId() != null) {
            Order order = orderMapper.selectById(afterSale.getOrderId());
            if (order != null) {
                afterSale.setOrderNo(order.getOrderNo());
            }
        }
        return Result.success(afterSale);
    }

    /**
     * 处理售后
     */
    @PutMapping("/handle")
    public Result<?> handle(@RequestBody AfterSale afterSale) {
        AfterSale existing = afterSaleMapper.selectById(afterSale.getId());
        if (existing == null) {
            return Result.error("售后记录不存在");
        }
        existing.setHandleStatus(afterSale.getHandleStatus());
        existing.setHandleResult(afterSale.getHandleResult());
        afterSaleMapper.updateById(existing);
        if (existing.getOrderId() != null) {
            Order update = new Order();
            update.setId(existing.getOrderId());
            if (afterSale.getHandleStatus() == 1) {
                update.setOrderStatus(7);
            } else if (afterSale.getHandleStatus() == 2) {
                update.setOrderStatus(8);
            }
            orderMapper.updateById(update);
        }
        return Result.success("处理成功");
    }
}
