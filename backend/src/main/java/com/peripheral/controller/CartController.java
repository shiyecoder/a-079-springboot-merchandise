package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.Cart;
import com.peripheral.entity.Goods;
import com.peripheral.mapper.CartMapper;
import com.peripheral.mapper.GoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private GoodsMapper goodsMapper;

    /**
     * 查询购物车列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestAttribute Long userId,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size) {
        Page<Cart> result = cartMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId)
                        .orderByDesc(Cart::getCreateTime));
        // 填充商品信息
        for (Cart cart : result.getRecords()) {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            cart.setGoods(goods);
        }
        return Result.success(result);
    }

    /**
     * 加入购物车
     */
    @PostMapping("/add")
    public Result<?> add(@RequestAttribute Long userId, @RequestBody Cart cart) {
        // 检查是否已在购物车中
        Cart existing = cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getGoodsId, cart.getGoodsId()));
        if (existing != null) {
            // 已存在则增加数量
            existing.setNum(existing.getNum() + (cart.getNum() != null ? cart.getNum() : 1));
            cartMapper.updateById(existing);
        } else {
            cart.setUserId(userId);
            if (cart.getNum() == null) cart.setNum(1);
            cartMapper.insert(cart);
        }
        return Result.success("已加入购物车");
    }

    /**
     * 修改数量
     */
    @PutMapping("/update/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Cart cart) {
        Cart update = new Cart();
        update.setId(id);
        update.setNum(cart.getNum());
        cartMapper.updateById(update);
        return Result.success("修改成功");
    }

    /**
     * 删除购物车项
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        cartMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 获取购物车数量
     */
    @GetMapping("/count")
    public Result<?> count(@RequestAttribute Long userId) {
        Long count = cartMapper.selectCount(
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        return Result.success(count);
    }
}
