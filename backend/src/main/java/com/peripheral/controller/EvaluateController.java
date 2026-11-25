package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.Evaluate;
import com.peripheral.entity.Order;
import com.peripheral.entity.User;
import com.peripheral.mapper.EvaluateMapper;
import com.peripheral.mapper.OrderMapper;
import com.peripheral.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/evaluate")
public class EvaluateController {

    @Autowired
    private EvaluateMapper evaluateMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 根据商品ID查询评价列表
     */
    @GetMapping("/list/{goodsId}")
    public Result<?> listByGoods(@PathVariable Long goodsId,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size) {
        Page<Evaluate> result = evaluateMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Evaluate>()
                        .eq(Evaluate::getGoodsId, goodsId)
                        .orderByDesc(Evaluate::getCreateTime));
        // 填充用户昵称和头像
        for (Evaluate evaluate : result.getRecords()) {
            User user = userMapper.selectById(evaluate.getUserId());
            if (user != null) {
                evaluate.setNickname(user.getNickname());
                evaluate.setAvatar(user.getAvatar());
            }
        }
        return Result.success(result);
    }

    /**
     * 批量添加评价（为订单中每个商品分别评价），评价后更新订单状态为已评价
     */
    @PostMapping("/add")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> add(@RequestAttribute Long userId, @RequestBody List<Evaluate> evaluates) {
        if (evaluates == null || evaluates.isEmpty()) {
            return Result.error("评价内容不能为空");
        }
        Long orderId = evaluates.get(0).getOrderId();
        for (Evaluate evaluate : evaluates) {
            evaluate.setUserId(userId);
            evaluateMapper.insert(evaluate);
        }
        if (orderId != null) {
            Order update = new Order();
            update.setId(orderId);
            update.setOrderStatus(6);
            orderMapper.updateById(update);
        }
        return Result.success("评价成功");
    }

    /**
     * 删除评价（仅管理员或本人）
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@RequestAttribute Long userId,
                            @RequestAttribute Integer userType,
                            @PathVariable Long id) {
        Evaluate evaluate = evaluateMapper.selectById(id);
        if (evaluate == null) {
            return Result.error("评价不存在");
        }
        if (userType != 1 && !evaluate.getUserId().equals(userId)) {
            return Result.error("无权限删除");
        }
        evaluateMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
