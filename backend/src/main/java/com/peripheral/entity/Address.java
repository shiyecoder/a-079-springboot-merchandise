package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 收货地址实体类
 */
@Data
@TableName("tb_address")
public class Address {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 收货人 */
    private String receiver;
    /** 联系电话 */
    private String phone;
    /** 省份 */
    private String province;
    /** 城市 */
    private String city;
    /** 区县 */
    private String area;
    /** 详细地址 */
    private String detailAddress;
    /** 是否默认：0-否 1-是 */
    private Integer isDefault;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
