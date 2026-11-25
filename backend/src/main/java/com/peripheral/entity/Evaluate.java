package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 评价实体类
 */
@Data
@TableName("tb_evaluate")
public class Evaluate {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    private Long goodsId;
    private Long merchantId;
    /** 评分1-5 */
    private Integer score;
    /** 评价内容 */
    private String content;
    /** 评价图片 */
    private String images;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 用户昵称（非数据库字段） */
    @TableField(exist = false)
    private String nickname;
    /** 用户头像（非数据库字段） */
    @TableField(exist = false)
    private String avatar;
}
