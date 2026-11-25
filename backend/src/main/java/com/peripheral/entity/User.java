package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统用户实体类
 * 管理员、普通用户、商家统一使用此表
 */
@Data
@TableName("sys_user")
public class User {
    /** 用户ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 头像 */
    private String avatar;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 用户类型：1-管理员 2-普通用户 3-商家 */
    private Integer userType;
    /** 状态：0-正常 1-禁用 */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 角色列表（非数据库字段） */
    @TableField(exist = false)
    private List<Role> roles;
    /** 商家信息（非数据库字段） */
    @TableField(exist = false)
    private Merchant merchantInfo;
}
