package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.*;
import com.peripheral.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * 订单控制器
 * 处理订单的创建、查询、发货、收货等操作
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private AddressMapper addressMapper;
    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 创建订单
     * @param params 包含addressId、items（商品ID和数量列表）、remark等
     */
    @PostMapping("/create")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> create(@RequestAttribute Long userId, @RequestBody Map<String, Object> params) {
        Long addressId = Long.valueOf(params.get("addressId").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");

        if (items == null || items.isEmpty()) {
            return Result.fail("请选择要购买的商品");
        }

        // 获取收货地址
        Address address = addressMapper.selectById(addressId);
        if (address == null) {
            return Result.fail("收货地址不存在");
        }
        String fullAddress = address.getProvince() + address.getCity() + address.getArea() + address.getDetailAddress();

        // 按商家分组创建订单（不同商家的商品生成不同订单）
        Map<Long, List<Map<String, Object>>> merchantItems = new HashMap<>();
        for (Map<String, Object> item : items) {
            Long goodsId = Long.valueOf(item.get("goodsId").toString());
            Goods goods = goodsMapper.selectById(goodsId);
            if (goods == null) {
                return Result.fail("商品不存在");
            }
            merchantItems.computeIfAbsent(goods.getMerchantId(), k -> new ArrayList<>()).add(item);
        }

        List<String> orderNos = new ArrayList<>();

        for (Map.Entry<Long, List<Map<String, Object>>> entry : merchantItems.entrySet()) {
            Long merchantId = entry.getKey();
            List<Map<String, Object>> merchantItemList = entry.getValue();

            // 生成订单号
            String orderNo = generateOrderNo(userId);

            // 先计算订单总金额
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<Map<String, Object>> checkedItems = new ArrayList<>();
            for (Map<String, Object> item : merchantItemList) {
                Long goodsId = Long.valueOf(item.get("goodsId").toString());
                Integer num = Integer.valueOf(item.get("num").toString());
                Goods goods = goodsMapper.selectById(goodsId);
                BigDecimal subtotal = goods.getPrice().multiply(new BigDecimal(num));
                totalAmount = totalAmount.add(subtotal);
                Map<String, Object> checked = new HashMap<>();
                checked.put("goodsId", goodsId);
                checked.put("num", num);
                checked.put("goods", goods);
                checked.put("subtotal", subtotal);
                checkedItems.add(checked);
            }

            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setUserId(userId);
            order.setMerchantId(merchantId);
            order.setOrderAmount(totalAmount);
            order.setPayStatus(0);
            order.setOrderStatus(0);
            order.setReceiver(address.getReceiver());
            order.setReceiverPhone(address.getPhone());
            order.setReceiverAddress(fullAddress);
            order.setRemark(remark);
            order.setCreateTime(new Date());
            orderMapper.insert(order);

            for (Map<String, Object> ci : checkedItems) {
                Long goodsId = (Long) ci.get("goodsId");
                Integer num = (Integer) ci.get("num");
                Goods goods = (Goods) ci.get("goods");
                BigDecimal subtotal = (BigDecimal) ci.get("subtotal");

                int rows = goodsMapper.reduceStock(goodsId, num);
                if (rows == 0) {
                    throw new RuntimeException(goods.getGoodsName() + " 库存不足");
                }

                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getId());
                orderItem.setGoodsId(goodsId);
                orderItem.setGoodsName(goods.getGoodsName());
                orderItem.setGoodsImage(goods.getImage());
                orderItem.setGoodsPrice(goods.getPrice());
                orderItem.setGoodsNum(num);
                orderItem.setSubtotal(subtotal);
                orderItemMapper.insert(orderItem);
            }

            orderNos.add(orderNo);
        }

        // 删除购物车中已下单的商品
        for (Map<String, Object> item : items) {
            Long goodsId = Long.valueOf(item.get("goodsId").toString());
            cartMapper.delete(new LambdaQueryWrapper<Cart>()
                    .eq(Cart::getUserId, userId).eq(Cart::getGoodsId, goodsId));
        }

        return Result.success("下单成功", orderNos);
    }

    /**
     * 模拟支付（直接更新订单状态）
     */
    @PutMapping("/pay/{id}")
    public Result<?> pay(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (order.getOrderStatus() != 0) {
            return Result.fail("订单状态异常");
        }
        Order update = new Order();
        update.setId(id);
        update.setPayStatus(1);
        update.setPayType(1);
        update.setOrderStatus(1); // 待发货
        update.setPayTime(new Date());
        orderMapper.updateById(update);
        return Result.success("支付成功");
    }

    /**
     * 用户查询订单列表
     */
    @GetMapping("/my/list")
    public Result<?> myList(@RequestAttribute Long userId,
                            @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size,
                            @RequestParam(required = false) Integer orderStatus) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (orderStatus != null) {
            wrapper.eq(Order::getOrderStatus, orderStatus);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(new Page<>(page, size), wrapper);
        fillOrderInfo(result.getRecords());
        return Result.success(result);
    }

    /**
     * 商家查询订单列表
     */
    @GetMapping("/merchant/list")
    public Result<?> merchantList(@RequestAttribute Long userId,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size,
                                  @RequestParam(required = false) Integer orderStatus,
                                  @RequestParam(required = false) String keyword) {
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId)
        );
        if (merchant == null) {
            return Result.fail("商家信息不存在");
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchant.getId());
        if (orderStatus != null) {
            wrapper.eq(Order::getOrderStatus, orderStatus);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Order::getOrderNo, keyword);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(new Page<>(page, size), wrapper);
        fillOrderInfo(result.getRecords());
        return Result.success(result);
    }

    /**
     * 管理员查询所有订单
     */
    @GetMapping("/admin/list")
    public Result<?> adminList(@RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size,
                               @RequestParam(required = false) Integer orderStatus,
                               @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (orderStatus != null) {
            wrapper.eq(Order::getOrderStatus, orderStatus);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Order::getOrderNo, keyword);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(new Page<>(page, size), wrapper);
        fillOrderInfo(result.getRecords());
        return Result.success(result);
    }

    /**
     * 订单详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        // 查询订单详情
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id)
        );
        order.setItems(items);
        // 填充用户和商家信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) order.setNickname(user.getNickname());
        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant != null) order.setShopName(merchant.getShopName());
        return Result.success(order);
    }

    /**
     * 商家发货
     */
    @PutMapping("/deliver/{id}")
    public Result<?> deliver(@PathVariable Long id, @RequestBody Order order) {
        Order existing = orderMapper.selectById(id);
        if (existing == null || existing.getOrderStatus() != 1) {
            return Result.fail("订单状态异常，无法发货");
        }
        Order update = new Order();
        update.setId(id);
        update.setLogisticsNo(order.getLogisticsNo());
        update.setLogisticsCompany(order.getLogisticsCompany());
        update.setOrderStatus(2); // 待收货
        update.setDeliverTime(new Date());
        orderMapper.updateById(update);
        return Result.success("发货成功");
    }

    /**
     * 用户确认收货
     */
    @PutMapping("/confirm/{id}")
    public Result<?> confirm(@PathVariable Long id) {
        Order existing = orderMapper.selectById(id);
        if (existing == null || existing.getOrderStatus() != 2) {
            return Result.fail("订单状态异常");
        }
        Order update = new Order();
        update.setId(id);
        update.setOrderStatus(3); // 已完成
        update.setFinishTime(new Date());
        orderMapper.updateById(update);
        return Result.success("确认收货成功");
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        Order existing = orderMapper.selectById(id);
        if (existing == null || existing.getOrderStatus() != 0) {
            return Result.fail("只有待支付的订单可以取消");
        }
        Order update = new Order();
        update.setId(id);
        update.setOrderStatus(5); // 已取消
        orderMapper.updateById(update);

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id)
        );
        for (OrderItem item : items) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods != null) {
                goods.setStock(goods.getStock() + item.getGoodsNum());
                goods.setSales(Math.max(0, goods.getSales() - item.getGoodsNum()));
                goodsMapper.updateById(goods);
            }
        }
        return Result.success("订单已取消");
    }

    /**
     * 填充订单的详情和关联信息
     */
    private void fillOrderInfo(List<Order> orders) {
        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            );
            order.setItems(items);
            User user = userMapper.selectById(order.getUserId());
            if (user != null) order.setNickname(user.getNickname());
            Merchant merchant = merchantMapper.selectById(order.getMerchantId());
            if (merchant != null) order.setShopName(merchant.getShopName());
        }
    }

    /**
     * 生成唯一订单号：时间戳 + 用户ID后4位 + 随机数3位
     */
    private String generateOrderNo(Long userId) {
        String time = String.valueOf(System.currentTimeMillis());
        String userPart = String.format("%04d", userId % 10000);
        String random = String.format("%03d", new Random().nextInt(999));
        return time + userPart + random;
    }
}
