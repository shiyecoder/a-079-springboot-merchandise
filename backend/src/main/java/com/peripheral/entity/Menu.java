package com.peripheral.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
@TableName("sys_menu")
public class Menu {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 菜单名称 */
    private String menuName;
    /** 父菜单ID */
    private Long parentId;
    /** 路由路径 */
    private String path;
    /** 组件路径 */
    private String component;
    /** 菜单图标 */
    private String icon;
    /** 排序号 */
    private Integer sortOrder;
    /** 菜单类型：0-目录 1-菜单 2-按钮 */
    private Integer menuType;
    /** 是否可见：0-显示 1-隐藏 */
    private Integer visible;
    /** 状态 */
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 子菜单列表（非数据库字段） */
    @TableField(exist = false)
    private List<Menu> children;
}
