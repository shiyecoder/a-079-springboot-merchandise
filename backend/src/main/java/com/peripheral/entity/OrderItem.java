package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单详情实体类
 */
@Data
@TableName("tb_order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 订单ID */
    private Long orderId;
    /** 商品ID */
    private Long goodsId;
    /** 商品名称 */
    private String goodsName;
    /** 商品图片 */
    private String goodsImage;
    /** 商品单价 */
    private BigDecimal goodsPrice;
    /** 商品数量 */
    private Integer goodsNum;
    /** 小计金额 */
    private BigDecimal subtotal;
}
