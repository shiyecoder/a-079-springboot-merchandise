package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单实体类
 */
@Data
@TableName("tb_order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 订单号 */
    private String orderNo;
    /** 用户ID */
    private Long userId;
    /** 商家ID */
    private Long merchantId;
    /** 订单总金额 */
    private BigDecimal orderAmount;
    /** 支付方式：1-微信 2-支付宝 */
    private Integer payType;
    /** 支付状态 */
    private Integer payStatus;
    /** 订单状态：0-待支付 1-待发货 2-待收货 3-已完成 4-售后中 5-已取消 6-已评价 7-售后完成 8-售后驳回 */
    private Integer orderStatus;
    /** 物流单号 */
    private String logisticsNo;
    /** 物流公司 */
    private String logisticsCompany;
    /** 收货人 */
    private String receiver;
    /** 收货电话 */
    private String receiverPhone;
    /** 收货地址 */
    private String receiverAddress;
    /** 订单备注 */
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date payTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date deliverTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;

    /** 订单详情列表（非数据库字段） */
    @TableField(exist = false)
    private List<OrderItem> items;
    /** 用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String nickname;
    /** 商家店铺名（非数据库字段） */
    @TableField(exist = false)
    private String shopName;
}
