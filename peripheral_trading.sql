-- ========================================
-- 基于Spring Boot的周边交易系统 数据库脚本
-- 数据库名: peripheral_trading
-- 字符集: utf8mb4
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS peripheral_trading DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE peripheral_trading;

-- ========================================
-- 1. 系统用户表
-- ========================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像路径',
    phone VARCHAR(11) COMMENT '手机号',
    email VARCHAR(50) COMMENT '邮箱',
    user_type TINYINT NOT NULL DEFAULT 2 COMMENT '用户类型：1-管理员 2-普通用户 3-商家',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-正常 1-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='系统用户表';

-- ========================================
-- 2. 角色表
-- ========================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) COMMENT '角色描述',
    status TINYINT DEFAULT 0 COMMENT '状态：0-正常 1-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB COMMENT='角色表';

-- ========================================
-- 3. 菜单表
-- ========================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID，0表示顶级菜单',
    path VARCHAR(100) COMMENT '路由路径',
    component VARCHAR(100) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '菜单图标',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    menu_type TINYINT COMMENT '菜单类型：0-目录 1-菜单 2-按钮',
    visible TINYINT DEFAULT 0 COMMENT '是否可见：0-显示 1-隐藏',
    status TINYINT DEFAULT 0 COMMENT '状态：0-正常 1-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB COMMENT='菜单表';

-- ========================================
-- 4. 用户角色关联表
-- ========================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- ========================================
-- 5. 角色菜单关联表
-- ========================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB COMMENT='角色菜单关联表';

-- ========================================
-- 6. 商家信息表
-- ========================================
DROP TABLE IF EXISTS tb_merchant;
CREATE TABLE tb_merchant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商家ID',
    user_id BIGINT NOT NULL COMMENT '关联用户ID',
    shop_name VARCHAR(50) NOT NULL COMMENT '店铺名称',
    shop_avatar VARCHAR(255) COMMENT '店铺头像',
    shop_intro VARCHAR(500) COMMENT '店铺简介',
    business_license VARCHAR(255) COMMENT '营业执照图片',
    contact_person VARCHAR(20) COMMENT '联系人',
    contact_phone VARCHAR(11) COMMENT '联系电话',
    shop_status TINYINT NOT NULL DEFAULT 0 COMMENT '店铺状态：0-待审核 1-正常 2-驳回 3-禁用',
    audit_remark VARCHAR(255) COMMENT '审核备注',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '店铺余额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    audit_time DATETIME COMMENT '审核时间',
    UNIQUE KEY uk_user_id (user_id),
    UNIQUE KEY uk_shop_name (shop_name)
) ENGINE=InnoDB COMMENT='商家信息表';

-- ========================================
-- 7. 商品分类表
-- ========================================
DROP TABLE IF EXISTS tb_category;
CREATE TABLE tb_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    category_name VARCHAR(30) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示一级分类',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB COMMENT='商品分类表';

-- ========================================
-- 8. 商品表
-- ========================================
DROP TABLE IF EXISTS tb_goods;
CREATE TABLE tb_goods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID',
    goods_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    price DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    sales INT DEFAULT 0 COMMENT '销量',
    intro TEXT COMMENT '商品介绍',
    image VARCHAR(255) COMMENT '商品主图',
    images VARCHAR(1000) COMMENT '商品图片集，多个用逗号分隔',
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核 1-通过 2-驳回',
    shelf_status TINYINT DEFAULT 0 COMMENT '上下架状态：0-下架 1-上架',
    audit_remark VARCHAR(255) COMMENT '审核备注',
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    audit_time DATETIME COMMENT '审核时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB COMMENT='商品表';

-- ========================================
-- 9. 订单表
-- ========================================
DROP TABLE IF EXISTS tb_order;
CREATE TABLE tb_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    order_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    pay_type TINYINT COMMENT '支付方式：1-微信 2-支付宝',
    pay_status TINYINT DEFAULT 0 COMMENT '支付状态：0-待支付 1-已支付',
    order_status TINYINT DEFAULT 0 COMMENT '订单状态：0-待支付 1-待发货 2-待收货 3-已完成 4-售后中 5-已取消',
    logistics_no VARCHAR(50) COMMENT '物流单号',
    logistics_company VARCHAR(30) COMMENT '物流公司',
    receiver VARCHAR(20) COMMENT '收货人',
    receiver_phone VARCHAR(11) COMMENT '收货电话',
    receiver_address VARCHAR(200) COMMENT '收货地址',
    remark VARCHAR(255) COMMENT '订单备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    pay_time DATETIME COMMENT '支付时间',
    deliver_time DATETIME COMMENT '发货时间',
    finish_time DATETIME COMMENT '完成时间',
    UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB COMMENT='订单表';

-- ========================================
-- 10. 订单详情表
-- ========================================
DROP TABLE IF EXISTS tb_order_item;
CREATE TABLE tb_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '详情ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    goods_name VARCHAR(100) COMMENT '商品名称',
    goods_image VARCHAR(255) COMMENT '商品图片',
    goods_price DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    goods_num INT NOT NULL COMMENT '商品数量',
    subtotal DECIMAL(10,2) NOT NULL COMMENT '小计金额'
) ENGINE=InnoDB COMMENT='订单详情表';

-- ========================================
-- 11. 收货地址表
-- ========================================
DROP TABLE IF EXISTS tb_address;
CREATE TABLE tb_address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver VARCHAR(20) NOT NULL COMMENT '收货人',
    phone VARCHAR(11) NOT NULL COMMENT '联系电话',
    province VARCHAR(20) NOT NULL COMMENT '省份',
    city VARCHAR(20) NOT NULL COMMENT '城市',
    area VARCHAR(20) NOT NULL COMMENT '区县',
    detail_address VARCHAR(100) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认：0-否 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB COMMENT='收货地址表';

-- ========================================
-- 12. 购物车表
-- ========================================
DROP TABLE IF EXISTS tb_cart;
CREATE TABLE tb_cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    num INT NOT NULL DEFAULT 1 COMMENT '数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_goods (user_id, goods_id)
) ENGINE=InnoDB COMMENT='购物车表';

-- ========================================
-- 13. 收藏表
-- ========================================
DROP TABLE IF EXISTS tb_collect;
CREATE TABLE tb_collect (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY uk_user_goods (user_id, goods_id)
) ENGINE=InnoDB COMMENT='收藏表';

-- ========================================
-- 14. 评价表
-- ========================================
DROP TABLE IF EXISTS tb_evaluate;
CREATE TABLE tb_evaluate (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    score TINYINT NOT NULL COMMENT '评分1-5',
    content VARCHAR(500) COMMENT '评价内容',
    images VARCHAR(1000) COMMENT '评价图片',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间'
) ENGINE=InnoDB COMMENT='评价表';

-- ========================================
-- 15. 售后申请表
-- ========================================
DROP TABLE IF EXISTS tb_after_sale;
CREATE TABLE tb_after_sale (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '售后ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    after_sale_type TINYINT NOT NULL COMMENT '售后类型：1-退款 2-换货',
    reason VARCHAR(255) NOT NULL COMMENT '申请原因',
    handle_status TINYINT DEFAULT 0 COMMENT '处理状态：0-待处理 1-处理中 2-已同意 3-已驳回 4-已完成',
    handle_result VARCHAR(255) COMMENT '处理结果',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    handle_time DATETIME COMMENT '处理时间'
) ENGINE=InnoDB COMMENT='售后申请表';

-- ========================================
-- 16. 系统公告表
-- ========================================
DROP TABLE IF EXISTS tb_notice;
CREATE TABLE tb_notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '公告ID',
    title VARCHAR(100) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    status TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-已发布',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB COMMENT='系统公告表';

-- ========================================
-- 插入测试数据
-- ========================================

-- 角色数据
INSERT INTO sys_role (id, role_name, role_code, description) VALUES
(1, '管理员', 'ADMIN', '系统管理员，拥有所有权限'),
(2, '普通用户', 'USER', '普通消费者用户'),
(3, '商家', 'MERCHANT', '商品提供方，店铺运营者');

-- 菜单数据 - 管理员菜单
INSERT INTO sys_menu (id, menu_name, parent_id, path, component, icon, sort_order, menu_type) VALUES
-- 管理员菜单
(1, '首页', 0, '/admin/dashboard', 'admin/Dashboard', 'House', 1, 1),
(2, '用户管理', 0, '/admin/users', 'admin/UserList', 'User', 2, 1),
(3, '商家管理', 0, '/admin/merchants', 'admin/MerchantList', 'Shop', 3, 1),
(4, '分类管理', 0, '/admin/categories', 'admin/CategoryList', 'Menu', 4, 1),
(5, '商品管理', 0, '/admin/goods', 'admin/GoodsList', 'Goods', 5, 1),
(6, '商品审核', 0, '/admin/goods-audit', 'admin/GoodsAudit', 'DocumentChecked', 6, 1),
(7, '订单管理', 0, '/admin/orders', 'admin/OrderList', 'List', 7, 1),
(8, '售后管理', 0, '/admin/after-sale', 'admin/AfterSaleList', 'Service', 8, 1),
(9, '系统公告', 0, '/admin/notices', 'admin/NoticeList', 'Bell', 9, 1),
(10, '菜单管理', 0, '/admin/menus', 'admin/MenuList', 'Operation', 10, 1),
(11, '角色管理', 0, '/admin/roles', 'admin/RoleList', 'Avatar', 11, 1),
-- 用户菜单
(20, '商城首页', 0, '/user/home', 'user/Home', 'House', 1, 1),
(21, '购物车', 0, '/user/cart', 'user/Cart', 'ShoppingCart', 2, 1),
(22, '我的订单', 0, '/user/orders', 'user/OrderList', 'List', 3, 1),
(23, '我的收藏', 0, '/user/favorites', 'user/Favorites', 'Star', 4, 1),
(24, '收货地址', 0, '/user/addresses', 'user/AddressList', 'Location', 5, 1),
(25, '个人信息', 0, '/user/profile', 'user/Profile', 'User', 6, 1),
(26, '售后服务', 0, '/user/after-sale', 'user/AfterSale', 'Service', 7, 1),
(27, '系统公告', 0, '/user/notices', 'user/NoticeList', 'Bell', 8, 1),
-- 商家菜单
(30, '店铺首页', 0, '/merchant/dashboard', 'merchant/Dashboard', 'House', 1, 1),
(31, '商品管理', 0, '/merchant/goods', 'merchant/GoodsList', 'Goods', 2, 1),
(32, '订单管理', 0, '/merchant/orders', 'merchant/OrderList', 'List', 3, 1),
(33, '售后管理', 0, '/merchant/after-sale', 'merchant/AfterSale', 'Service', 4, 1),
(34, '店铺信息', 0, '/merchant/profile', 'merchant/Profile', 'Shop', 5, 1);

-- 角色菜单关联
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
-- 管理员拥有管理员菜单
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11),
-- 用户拥有用户菜单
(2, 20), (2, 21), (2, 22), (2, 23), (2, 24), (2, 25), (2, 26), (2, 27),
-- 商家拥有商家菜单
(3, 30), (3, 31), (3, 32), (3, 33), (3, 34);

-- 用户数据 (密码均为123456的MD5: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (id, username, password, nickname, phone, email, user_type, status, create_time) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@peripheral.com', 1, 0, '2025-10-01 08:00:00'),
(2, 'user1', 'e10adc3949ba59abbe56e057f20f883e', '动漫爱好者小王', '13800000002', 'user1@163.com', 2, 0, '2025-10-05 10:30:00'),
(3, 'user2', 'e10adc3949ba59abbe56e057f20f883e', '游戏达人小李', '13800000003', 'user2@163.com', 2, 0, '2025-10-08 14:20:00'),
(4, 'user3', 'e10adc3949ba59abbe56e057f20f883e', '手办收藏家阿杰', '13800000004', 'user3@qq.com', 2, 0, '2025-10-12 09:15:00'),
(5, 'user4', 'e10adc3949ba59abbe56e057f20f883e', '二次元小美', '13800000005', 'user4@qq.com', 2, 0, '2025-10-18 16:40:00'),
(6, 'user5', 'e10adc3949ba59abbe56e057f20f883e', '电影迷老张', '13800000006', 'user5@126.com', 2, 0, '2025-10-22 11:05:00'),
(7, 'user6', 'e10adc3949ba59abbe56e057f20f883e', '潮玩玩家小陈', '13800000007', 'user6@126.com', 2, 0, '2025-11-01 08:30:00'),
(8, 'user7', 'e10adc3949ba59abbe56e057f20f883e', '漫画迷小花', '13800000008', 'user7@163.com', 2, 0, '2025-11-05 13:20:00'),
(9, 'user8', 'e10adc3949ba59abbe56e057f20f883e', '模型爱好者大刘', '13800000009', 'user8@qq.com', 2, 0, '2025-11-10 15:45:00'),
(10, 'user9', 'e10adc3949ba59abbe56e057f20f883e', '游戏宅小郑', '13800000010', 'user9@163.com', 2, 0, '2025-11-15 10:10:00'),
(11, 'user10', 'e10adc3949ba59abbe56e057f20f883e', '动漫新人小吴', '13800000011', 'user10@qq.com', 2, 0, '2025-12-01 09:00:00'),
(12, 'merchant1', 'e10adc3949ba59abbe56e057f20f883e', '次元工坊', '13900000001', 'shop1@163.com', 3, 0, '2025-10-03 09:00:00'),
(13, 'merchant2', 'e10adc3949ba59abbe56e057f20f883e', '潮玩天地', '13900000002', 'shop2@163.com', 3, 0, '2025-10-06 10:30:00'),
(14, 'merchant3', 'e10adc3949ba59abbe56e057f20f883e', '手办星球', '13900000003', 'shop3@qq.com', 3, 0, '2025-10-10 14:00:00'),
(15, 'merchant4', 'e10adc3949ba59abbe56e057f20f883e', '游戏周边馆', '13900000004', 'shop4@qq.com', 3, 0, '2025-10-15 11:20:00'),
(16, 'merchant5', 'e10adc3949ba59abbe56e057f20f883e', '动漫精品屋', '13900000005', 'shop5@126.com', 3, 0, '2025-10-20 16:00:00');

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2), (3, 2), (4, 2), (5, 2), (6, 2), (7, 2), (8, 2), (9, 2), (10, 2), (11, 2),
(12, 3), (13, 3), (14, 3), (15, 3), (16, 3);

-- 商家信息
INSERT INTO tb_merchant (id, user_id, shop_name, shop_intro, contact_person, contact_phone, shop_status, balance, create_time, audit_time) VALUES
(1, 12, '次元工坊', '专营日系动漫手办模型，正版授权，品质保证', '张三', '13900000001', 1, 15680.50, '2025-10-03 09:00:00', '2025-10-04 10:00:00'),
(2, 13, '潮玩天地', '潮流玩具、盲盒、设计师联名款应有尽有', '李四', '13900000002', 1, 23450.80, '2025-10-06 10:30:00', '2025-10-07 09:30:00'),
(3, 14, '手办星球', '高端手办收藏店，全球限量版首发', '王五', '13900000003', 1, 8920.00, '2025-10-10 14:00:00', '2025-10-11 11:00:00'),
(4, 15, '游戏周边馆', '电竞外设与游戏周边一站式购物平台', '赵六', '13900000004', 1, 6780.30, '2025-10-15 11:20:00', '2025-10-16 14:00:00'),
(5, 16, '动漫精品屋', '动漫服饰、配饰、文创产品专营店', '孙七', '13900000005', 0, 0.00, '2025-10-20 16:00:00', NULL);

-- 商品分类
INSERT INTO tb_category (id, category_name, parent_id, sort_order) VALUES
(1, '手办模型', 0, 1),
(2, '潮流玩具', 0, 2),
(3, '动漫服饰', 0, 3),
(4, '游戏周边', 0, 4),
(5, '影视周边', 0, 5),
(6, '文创产品', 0, 6),
(7, '日系手办', 1, 1),
(8, '国产手办', 1, 2),
(9, '欧美手办', 1, 3),
(10, '盲盒', 2, 1),
(11, '潮玩摆件', 2, 2),
(12, 'Cosplay服装', 3, 1),
(13, '动漫T恤', 3, 2),
(14, '键鼠外设', 4, 1),
(15, '游戏手柄', 4, 2);

-- 商品数据
INSERT INTO tb_goods (id, goods_name, category_id, merchant_id, price, stock, sales, intro, image, audit_status, shelf_status, publish_time) VALUES
(1, '海贼王路飞四档GK手办', 7, 1, 299.00, 50, 128, '海贼王路飞四档弹跳人造型，高度约25cm，PVC材质，精细涂装', NULL, 1, 1, '2025-10-05 10:00:00'),
(2, '火影忍者鸣人仙人模式手办', 7, 1, 259.00, 30, 86, '火影忍者鸣人仙人模式战斗姿态，高约22cm，附底座', NULL, 1, 1, '2025-10-06 14:00:00'),
(3, '进击的巨人利威尔兵长手办', 7, 1, 349.00, 20, 52, '进击的巨人利威尔兵长立体机动装置姿态，高约28cm', NULL, 1, 1, '2025-10-08 09:00:00'),
(4, '鬼灭之刃炭治郎水之呼吸手办', 7, 1, 189.00, 80, 210, '鬼灭之刃灶门炭治郎水之呼吸特效版，高约20cm', NULL, 1, 1, '2025-10-10 11:00:00'),
(5, '原神可莉Q版手办', 8, 1, 128.00, 100, 315, '原神可莉Q版粘土人造型，高约10cm，可替换表情', NULL, 1, 1, '2025-10-12 15:00:00'),
(6, 'MOLLY太空系列盲盒', 10, 2, 69.00, 200, 520, 'MOLLY太空探索系列盲盒，共12款普通+1款隐藏', NULL, 1, 1, '2025-10-07 10:00:00'),
(7, 'DIMOO世界巡游系列盲盒', 10, 2, 59.00, 150, 380, 'DIMOO世界巡游系列盲盒，共12款+1款隐藏款', NULL, 1, 1, '2025-10-09 09:30:00'),
(8, 'SKULLPANDA夜之城系列', 10, 2, 79.00, 120, 290, 'SKULLPANDA夜之城系列盲盒，暗黑风格设计', NULL, 1, 1, '2025-10-11 14:00:00'),
(9, 'BE@RBRICK 400%积木熊', 11, 2, 899.00, 15, 28, 'BE@RBRICK 400%暴力熊联名款，高约28cm', NULL, 1, 1, '2025-10-13 16:00:00'),
(10, 'KAWS COMPANION摆件', 11, 2, 1299.00, 10, 15, 'KAWS COMPANION经典款摆件，高约30cm，限量版', NULL, 1, 1, '2025-10-15 11:00:00'),
(11, '初音未来景品手办', 7, 3, 158.00, 40, 95, '初音未来Racing Miku赛车版景品手办，高约18cm', NULL, 1, 1, '2025-10-12 10:00:00'),
(12, 'Saber Alter西装手办', 7, 3, 459.00, 15, 32, 'Fate系列Saber Alter西装造型手办，高约25cm', NULL, 1, 1, '2025-10-14 14:30:00'),
(13, '高达RG系列强袭自由', 8, 3, 239.00, 60, 145, '高达RG 1/144 强袭自由高达拼装模型', NULL, 1, 1, '2025-10-16 09:00:00'),
(14, '罗技G PRO X电竞鼠标', 14, 4, 549.00, 35, 78, '罗技G PRO X SUPERLIGHT无线电竞鼠标，63g超轻', NULL, 1, 1, '2025-10-17 10:00:00'),
(15, '雷蛇黑寡妇V3机械键盘', 14, 4, 799.00, 25, 42, '雷蛇黑寡妇V3机械键盘，绿轴，RGB灯效', NULL, 1, 1, '2025-10-19 11:30:00'),
(16, 'Xbox无线手柄极光蓝', 15, 4, 399.00, 40, 63, 'Xbox无线手柄极光蓝特别版，支持PC/Xbox', NULL, 1, 1, '2025-10-21 14:00:00'),
(17, 'PS5 DualSense手柄', 15, 4, 459.00, 30, 55, 'PS5 DualSense无线手柄，午夜黑色', NULL, 1, 1, '2025-10-23 09:30:00'),
(18, '漫威蜘蛛侠Cosplay服装', 12, 5, 358.00, 20, 18, '漫威蜘蛛侠紧身连体衣Cosplay服装，含面罩', NULL, 0, 0, '2025-10-25 15:00:00'),
(19, '原神甘雨角色T恤', 13, 1, 89.00, 150, 230, '原神甘雨官方授权印花T恤，纯棉面料', NULL, 1, 1, '2025-10-28 10:00:00'),
(20, '咒术回战五条悟手办', 7, 3, 279.00, 45, 112, '咒术回战五条悟无量空处特效版手办，高约23cm', NULL, 1, 1, '2025-11-01 09:00:00'),
(21, '间谍过家家阿尼亚粘土人', 8, 1, 99.00, 120, 280, '间谍过家家阿尼亚Q版粘土人，可换脸', NULL, 1, 1, '2025-11-03 14:00:00'),
(22, '鬼灭之刃祢豆子手办', 7, 3, 199.00, 55, 165, '鬼灭之刃灶门祢豆子竹筒造型手办', NULL, 1, 1, '2025-11-05 10:30:00'),
(23, '原神钟离先生手办', 8, 1, 168.00, 70, 198, '原神钟离Q版手办，含岩元素特效底座', NULL, 1, 1, '2025-11-08 11:00:00'),
(24, 'LABUBU精灵天使系列盲盒', 10, 2, 89.00, 180, 450, 'LABUBU精灵天使系列盲盒，共9款+1隐藏', NULL, 1, 1, '2025-11-10 16:00:00'),
(25, '赛博朋克2077强尼银手手办', 9, 3, 399.00, 25, 38, '赛博朋克2077强尼银手1/6比例手办', NULL, 1, 1, '2025-11-12 09:30:00');

-- 收货地址
INSERT INTO tb_address (id, user_id, receiver, phone, province, city, area, detail_address, is_default) VALUES
(1, 2, '王小明', '13800000002', '广东省', '深圳市', '南山区', '科技园南路XX号XX栋', 1),
(2, 2, '王小明', '13800000002', '广东省', '深圳市', '福田区', '深南大道XX号XX层', 0),
(3, 3, '李大强', '13800000003', '北京市', '北京市', '朝阳区', '望京SOHO塔XX层', 1),
(4, 4, '杰哥', '13800000004', '上海市', '上海市', '浦东新区', '陆家嘴XX路XX号', 1),
(5, 5, '小美同学', '13800000005', '浙江省', '杭州市', '西湖区', '文三路XX号XX幢', 1),
(6, 6, '张文学', '13800000006', '江苏省', '南京市', '鼓楼区', '中山路XX号', 1),
(7, 7, '陈潮人', '13800000007', '四川省', '成都市', '武侯区', '天府大道XX号', 1),
(8, 8, '花花', '13800000008', '湖北省', '武汉市', '洪山区', '光谷广场XX栋', 1),
(9, 9, '大刘', '13800000009', '湖南省', '长沙市', '岳麓区', '麓谷XX路XX号', 1),
(10, 10, '小郑同学', '13800000010', '广东省', '广州市', '天河区', '体育西路XX号', 1);

-- 订单数据
INSERT INTO tb_order (id, order_no, user_id, merchant_id, order_amount, pay_type, pay_status, order_status, logistics_no, logistics_company, receiver, receiver_phone, receiver_address, create_time, pay_time, deliver_time, finish_time) VALUES
(1, '20251015100001000001', 2, 1, 299.00, 1, 1, 3, 'SF1001001001', '顺丰快递', '王小明', '13800000002', '广东省深圳市南山区科技园南路XX号XX栋', '2025-10-15 10:00:00', '2025-10-15 10:05:00', '2025-10-16 09:00:00', '2025-10-19 15:00:00'),
(2, '20251018141002000001', 3, 1, 518.00, 2, 1, 3, 'YT2002002002', '圆通快递', '李大强', '13800000003', '北京市朝阳区望京SOHO塔XX层', '2025-10-18 14:10:00', '2025-10-18 14:15:00', '2025-10-19 10:00:00', '2025-10-22 11:00:00'),
(3, '20251020091003000001', 4, 2, 207.00, 1, 1, 3, 'ZT3003003003', '中通快递', '杰哥', '13800000004', '上海市浦东新区陆家嘴XX路XX号', '2025-10-20 09:10:00', '2025-10-20 09:12:00', '2025-10-21 08:00:00', '2025-10-24 16:00:00'),
(4, '20251025161004000001', 5, 1, 189.00, 2, 1, 3, 'SF4004004004', '顺丰快递', '小美同学', '13800000005', '浙江省杭州市西湖区文三路XX号XX幢', '2025-10-25 16:10:00', '2025-10-25 16:15:00', '2025-10-26 10:00:00', '2025-10-29 14:00:00'),
(5, '20251028111005000001', 6, 3, 459.00, 1, 1, 3, 'SF5005005005', '顺丰快递', '张文学', '13800000006', '江苏省南京市鼓楼区中山路XX号', '2025-10-28 11:10:00', '2025-10-28 11:12:00', '2025-10-29 09:00:00', '2025-11-01 10:00:00'),
(6, '20251101091006000001', 7, 2, 138.00, 1, 1, 2, 'YD6006006006', '韵达快递', '陈潮人', '13800000007', '四川省成都市武侯区天府大道XX号', '2025-11-01 09:10:00', '2025-11-01 09:15:00', '2025-11-02 10:00:00', NULL),
(7, '20251105101007000001', 2, 3, 279.00, 2, 1, 2, 'SF7007007007', '顺丰快递', '王小明', '13800000002', '广东省深圳市南山区科技园南路XX号XX栋', '2025-11-05 10:10:00', '2025-11-05 10:12:00', '2025-11-06 09:00:00', NULL),
(8, '20251108141008000001', 3, 1, 128.00, 1, 1, 1, NULL, NULL, '李大强', '13800000003', '北京市朝阳区望京SOHO塔XX层', '2025-11-08 14:10:00', '2025-11-08 14:15:00', NULL, NULL),
(9, '20251110161009000001', 8, 2, 267.00, 2, 1, 1, NULL, NULL, '花花', '13800000008', '湖北省武汉市洪山区光谷广场XX栋', '2025-11-10 16:10:00', '2025-11-10 16:12:00', NULL, NULL),
(10, '20251112091010000001', 9, 4, 549.00, 1, 1, 1, NULL, NULL, '大刘', '13800000009', '湖南省长沙市岳麓区麓谷XX路XX号', '2025-11-12 09:10:00', '2025-11-12 09:15:00', NULL, NULL),
(11, '20251115101011000001', 4, 1, 168.00, 2, 1, 3, 'SF8008008008', '顺丰快递', '杰哥', '13800000004', '上海市浦东新区陆家嘴XX路XX号', '2025-11-15 10:00:00', '2025-11-15 10:05:00', '2025-11-16 09:00:00', '2025-11-19 17:00:00'),
(12, '20251118141012000001', 5, 2, 89.00, 1, 1, 3, 'YT9009009009', '圆通快递', '小美同学', '13800000005', '浙江省杭州市西湖区文三路XX号XX幢', '2025-11-18 14:00:00', '2025-11-18 14:05:00', '2025-11-19 08:00:00', '2025-11-22 16:00:00'),
(13, '20251120091013000001', 10, 1, 297.00, 2, 1, 0, NULL, NULL, '小郑同学', '13800000010', '广东省广州市天河区体育西路XX号', '2025-11-20 09:00:00', NULL, NULL, NULL),
(14, '20251122161014000001', 2, 4, 799.00, 1, 1, 3, 'SF1010010100', '顺丰快递', '王小明', '13800000002', '广东省深圳市南山区科技园南路XX号XX栋', '2025-11-22 16:00:00', '2025-11-22 16:05:00', '2025-11-23 09:00:00', '2025-11-26 14:00:00'),
(15, '20251125101015000001', 7, 1, 99.00, 2, 1, 3, 'ZT1111011110', '中通快递', '陈潮人', '13800000007', '四川省成都市武侯区天府大道XX号', '2025-11-25 10:00:00', '2025-11-25 10:03:00', '2025-11-26 10:00:00', '2025-11-29 11:00:00');

-- 订单详情
INSERT INTO tb_order_item (order_id, goods_id, goods_name, goods_image, goods_price, goods_num, subtotal) VALUES
(1, 1, '海贼王路飞四档GK手办', NULL, 299.00, 1, 299.00),
(2, 2, '火影忍者鸣人仙人模式手办', NULL, 259.00, 2, 518.00),
(3, 6, 'MOLLY太空系列盲盒', NULL, 69.00, 3, 207.00),
(4, 4, '鬼灭之刃炭治郎水之呼吸手办', NULL, 189.00, 1, 189.00),
(5, 12, 'Saber Alter西装手办', NULL, 459.00, 1, 459.00),
(6, 6, 'MOLLY太空系列盲盒', NULL, 69.00, 2, 138.00),
(7, 20, '咒术回战五条悟手办', NULL, 279.00, 1, 279.00),
(8, 5, '原神可莉Q版手办', NULL, 128.00, 1, 128.00),
(9, 8, 'SKULLPANDA夜之城系列', NULL, 79.00, 2, 158.00),
(9, 7, 'DIMOO世界巡游系列盲盒', NULL, 59.00, 1, 59.00),
(9, 24, 'LABUBU精灵天使系列盲盒', NULL, 89.00, 1, 89.00),
(10, 14, '罗技G PRO X电竞鼠标', NULL, 549.00, 1, 549.00),
(11, 23, '原神钟离先生手办', NULL, 168.00, 1, 168.00),
(12, 24, 'LABUBU精灵天使系列盲盒', NULL, 89.00, 1, 89.00),
(13, 19, '原神甘雨角色T恤', NULL, 89.00, 1, 89.00),
(13, 4, '鬼灭之刃炭治郎水之呼吸手办', NULL, 189.00, 1, 189.00),
(13, 21, '间谍过家家阿尼亚粘土人', NULL, 99.00, 1, 99.00),
(14, 15, '雷蛇黑寡妇V3机械键盘', NULL, 799.00, 1, 799.00),
(15, 21, '间谍过家家阿尼亚粘土人', NULL, 99.00, 1, 99.00);

-- 收藏数据
INSERT INTO tb_collect (user_id, goods_id) VALUES
(2, 1), (2, 5), (2, 6), (2, 20),
(3, 2), (3, 4), (3, 14),
(4, 3), (4, 9), (4, 12), (4, 25),
(5, 4), (5, 7), (5, 21),
(6, 5), (6, 10), (6, 15),
(7, 6), (7, 8), (7, 24),
(8, 11), (8, 22),
(9, 13), (9, 14), (9, 16);

-- 购物车数据
INSERT INTO tb_cart (user_id, goods_id, num) VALUES
(2, 3, 1), (2, 19, 2),
(3, 5, 1), (3, 7, 3),
(4, 1, 1),
(5, 6, 2), (5, 8, 1),
(10, 4, 1), (10, 21, 2);

-- 评价数据
INSERT INTO tb_evaluate (order_id, user_id, goods_id, merchant_id, score, content, create_time) VALUES
(1, 2, 1, 1, 5, '手办做工非常精细，涂装完美，路飞的四档姿态非常帅气！包装也很严实，没有任何损坏。', '2025-10-19 16:00:00'),
(2, 3, 2, 1, 4, '鸣人仙人模式手办整体不错，造型很还原，就是底座稍微有点松动，扣一星。', '2025-10-22 12:00:00'),
(3, 4, 6, 2, 5, 'MOLLY盲盒开到了隐藏款！太幸运了！包装完好，正品保证。', '2025-10-24 17:00:00'),
(4, 5, 4, 1, 5, '炭治郎水之呼吸特效做得太好了，灯光一打特别有氛围感。强烈推荐！', '2025-10-29 15:00:00'),
(5, 6, 12, 3, 4, 'Saber的西装造型很帅气，就是价格偏贵了一些。质量没问题。', '2025-11-01 11:00:00'),
(11, 4, 23, 1, 5, '钟离先生太帅了！Q版造型超级可爱，岩元素底座设计巧妙。', '2025-11-19 18:00:00'),
(12, 5, 24, 2, 5, 'LABUBU太可爱了！做工精细，颜色鲜艳，强烈推荐收藏！', '2025-11-22 17:00:00'),
(14, 2, 15, 4, 5, '雷蛇键盘手感一流，RGB灯效超级炫酷，打游戏的时候体验非常好。', '2025-11-26 15:00:00'),
(15, 7, 21, 1, 4, '阿尼亚粘土人很Q，可换脸设计很有趣味性，就是有点小。', '2025-11-29 12:00:00');

-- 售后数据
INSERT INTO tb_after_sale (order_id, user_id, merchant_id, after_sale_type, reason, handle_status, handle_result, apply_time, handle_time) VALUES
(2, 3, 1, 1, '收到的鸣人手办底座有松动，影响展示效果', 4, '已为您补发全新底座，请注意查收', '2025-10-23 10:00:00', '2025-10-24 09:00:00'),
(5, 6, 3, 2, '收到的Saber手办配件缺少一个零件', 2, '同意换货，请将商品寄回，运费由我们承担', '2025-11-02 14:00:00', '2025-11-03 10:00:00');

-- 系统公告
INSERT INTO tb_notice (title, content, status, create_time) VALUES
('欢迎来到周边交易系统', '欢迎各位动漫、游戏、影视爱好者来到周边交易系统！在这里您可以找到海量正版周边商品，享受安全便捷的购物体验。', 1, '2025-10-01 08:00:00'),
('双十一活动预告', '双十一大促即将开始！全场手办模型满300减50，盲盒买3送1，更多惊喜优惠等你来！活动时间：11月10日-11月12日。', 1, '2025-11-01 10:00:00'),
('关于商品正品保障的说明', '本平台所有商品均经过严格的资质审核，确保正品品质。如收到商品有任何质量问题，请在7天内发起售后申请，我们将第一时间为您处理。', 1, '2025-11-05 09:00:00'),
('新商家入驻公告', '近期多家优质周边商家入驻平台，包括专营日系手办的次元工坊、潮玩天地等，欢迎大家前来选购！', 1, '2025-11-10 14:00:00'),
('冬季上新预告', '冬季新品即将上架！包括限量版圣诞主题手办、冬季限定盲盒等，敬请期待。', 1, '2025-11-20 10:00:00');
