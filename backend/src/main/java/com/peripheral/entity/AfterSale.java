package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 售后申请实体类
 */
@Data
@TableName("tb_after_sale")
public class AfterSale {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    private Long merchantId;
    /** 售后类型：1-退款 2-换货 */
    private Integer afterSaleType;
    /** 申请原因 */
    private String reason;
    /** 处理状态：0-待处理 1-处理中 2-已同意 3-已驳回 4-已完成 */
    private Integer handleStatus;
    /** 处理结果 */
    private String handleResult;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date applyTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date handleTime;

    /** 订单号（非数据库字段） */
    @TableField(exist = false)
    private String orderNo;
    /** 用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String nickname;
    /** 店铺名称（非数据库字段） */
    @TableField(exist = false)
    private String shopName;
}
