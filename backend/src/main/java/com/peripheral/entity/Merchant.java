package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商家信息实体类
 */
@Data
@TableName("tb_merchant")
public class Merchant {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 关联用户ID */
    private Long userId;
    /** 店铺名称 */
    private String shopName;
    /** 店铺头像 */
    private String shopAvatar;
    /** 店铺简介 */
    private String shopIntro;
    /** 营业执照图片 */
    private String businessLicense;
    /** 联系人 */
    private String contactPerson;
    /** 联系电话 */
    private String contactPhone;
    /** 店铺状态：0-待审核 1-正常 2-驳回 3-禁用 */
    private Integer shopStatus;
    /** 审核备注 */
    private String auditRemark;
    /** 店铺余额 */
    private BigDecimal balance;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date auditTime;

    /** 关联的用户名（非数据库字段） */
    @TableField(exist = false)
    private String username;
}
