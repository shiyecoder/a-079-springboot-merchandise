# 基于SpringBoot+Vue的周边交易系统的设计与实现

**项目编号** `A-079`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-079，基于SpringBoot+Vue的周边交易系统的设计与实现」。具体材料以回复为准。

## 项目简介

本系统是一个面向娱乐行业衍生周边产品的垂直交易平台，支持管理员、用户（消费者）、商家三种角色。系统采用前后端分离架构，后端使用Spring Boot + MyBatis + MySQL，前端使用Vue3 + Element Plus。

为管理员提供订单、商品、菜单、统计、分类、商家等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **管理员**　系统最高权限，负责全局监管、用户/商家管理、商品审核、数据统计。
- **用户**　消费者，浏览商品、购物、下单、评价、售后。
- **商家**　商品提供方，管理店铺、发布商品、处理订单、售后处理。

#### 核心功能

**公共功能**

- **注册**　支持用户和商家注册，填写用户名、密码、手机号等信息。
- **登录**　统一登录入口，根据角色跳转不同后台。
- **文件上传**　图片上传组件，文件保存到D盘根目录。
- **时间格式化**　全局统一时间格式处理。

近30天用户注册趋势折线图。

**订单管理**

全平台订单列表（分页、搜索、筛选）。提交订单（选择地址、确认商品）。

**个人中心**

个人信息编辑（头像上传、昵称、手机号等）。收货地址管理（增删改查、设置默认地址）。

**商品浏览**

首页商品展示（推荐商品、热门商品）。商品详情页（图片、价格、库存、介绍、评价）。

已完成订单的商品评价（评分+文字）。

店铺信息编辑（名称、头像、简介）。

商品发布（图片上传、填写信息）。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　订单ID / 用户ID / 商家ID / 售后类型：1-退款 2-换货 / 申请原因 / 处理状态：0-待处理 1-处理中 2-已同意 3-已驳回 4-已完成 / 处理结果 / 申请时间。
- **展示列**　关联用户ID / 店铺名称 / 店铺头像 / 店铺简介 / 营业执照图片 / 联系人 / 联系电话 / 店铺状态：0-待审核 1-正常 2-驳回 3-禁用。

- **展示列**　商品名称 / 分类ID / 商家ID / 商品单价 / 库存数量 / 销量 / 商品介绍 / 商品主图。

- **展示列**　菜单名称 / 父菜单ID，0表示顶级菜单 / 路由路径 / 组件路径 / 菜单图标 / 排序号 / 菜单类型：0-目录 1-菜单 2-按钮 / 是否可见：0-显示 1-隐藏。

**界面设计原则**

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。
- **适配**　管理端最小宽度 1280px。小程序适配 iPhone 与主流安卓机型安全区。

**安全设计**

- **认证机制**　登录成功后签发 Token，后续请求在请求头携带。服务端拦截器统一校验。
- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

**性能优化**

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。
- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:02](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/02.jpg)

[![演示视频 01:13](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/03.jpg)
[![演示视频 01:30](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/04.jpg)

[![演示视频 01:33](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/05.jpg)
[![演示视频 01:51](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/06.jpg)

[![演示视频 02:29](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-079/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 功能要点

- 公共功能

- 管理员功能模块

- 用户功能模块

- 商家功能模块

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-079」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
