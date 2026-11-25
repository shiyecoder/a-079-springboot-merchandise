package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品实体类
 */
@Data
@TableName("tb_goods")
public class Goods {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 商品名称 */
    private String goodsName;
    /** 分类ID */
    private Long categoryId;
    /** 商家ID */
    private Long merchantId;
    /** 商品单价 */
    private BigDecimal price;
    /** 库存数量 */
    private Integer stock;
    /** 销量 */
    private Integer sales;
    /** 商品介绍 */
    private String intro;
    /** 商品主图 */
    private String image;
    /** 商品图片集 */
    private String images;
    /** 审核状态：0-待审核 1-通过 2-驳回 */
    private Integer auditStatus;
    /** 上下架状态：0-下架 1-上架 */
    private Integer shelfStatus;
    /** 审核备注 */
    private String auditRemark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date publishTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date auditTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 分类名称（非数据库字段） */
    @TableField(exist = false)
    private String categoryName;
    /** 商家店铺名称（非数据库字段） */
    @TableField(exist = false)
    private String shopName;
    /** 是否已收藏（非数据库字段） */
    @TableField(exist = false)
    private Boolean collected;
}
