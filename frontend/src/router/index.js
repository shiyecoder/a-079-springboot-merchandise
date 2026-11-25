import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { title: '登录' } },
  { path: '/register', component: () => import('../views/Register.vue'), meta: { title: '注册' } },
  {
    path: '/admin',
    component: () => import('../views/layout/AdminLayout.vue'),
    meta: { requireAuth: true, role: 1 },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'users', component: () => import('../views/admin/UserList.vue'), meta: { title: '用户管理' } },
      { path: 'merchants', component: () => import('../views/admin/MerchantList.vue'), meta: { title: '商家管理' } },
      { path: 'categories', component: () => import('../views/admin/CategoryList.vue'), meta: { title: '分类管理' } },
      { path: 'goods', component: () => import('../views/admin/GoodsList.vue'), meta: { title: '商品管理' } },
      { path: 'orders', component: () => import('../views/admin/OrderList.vue'), meta: { title: '订单管理' } },
      { path: 'afterSale', component: () => import('../views/admin/AfterSaleList.vue'), meta: { title: '售后管理' } },
      { path: 'notices', component: () => import('../views/admin/NoticeList.vue'), meta: { title: '公告管理' } },
      { path: 'menus', component: () => import('../views/admin/MenuList.vue'), meta: { title: '菜单管理' } },
      { path: 'roles', component: () => import('../views/admin/RoleList.vue'), meta: { title: '角色管理' } },
      { path: 'profile', component: () => import('../views/admin/Profile.vue'), meta: { title: '个人中心' } },
    ]
  },
  {
    path: '/user',
    component: () => import('../views/layout/UserLayout.vue'),
    meta: { requireAuth: true, role: 2 },
    children: [
      { path: '', redirect: '/user/home' },
      { path: 'home', component: () => import('../views/user/Home.vue'), meta: { title: '首页' } },
      { path: 'goods/:id', component: () => import('../views/user/GoodsDetail.vue'), meta: { title: '商品详情' } },
      { path: 'cart', component: () => import('../views/user/Cart.vue'), meta: { title: '购物车' } },
      { path: 'orders', component: () => import('../views/user/OrderList.vue'), meta: { title: '我的订单' } },
      { path: 'favorites', component: () => import('../views/user/Favorites.vue'), meta: { title: '我的收藏' } },
      { path: 'address', component: () => import('../views/user/AddressList.vue'), meta: { title: '收货地址' } },
      { path: 'profile', component: () => import('../views/user/Profile.vue'), meta: { title: '个人信息' } },
      { path: 'afterSale', component: () => import('../views/user/AfterSale.vue'), meta: { title: '售后服务' } },
      { path: 'notices', component: () => import('../views/user/NoticeList.vue'), meta: { title: '公告' } },
    ]
  },
  {
    path: '/merchant',
    component: () => import('../views/layout/MerchantLayout.vue'),
    meta: { requireAuth: true, role: 3 },
    children: [
      { path: '', redirect: '/merchant/dashboard' },
      { path: 'dashboard', component: () => import('../views/merchant/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'goods', component: () => import('../views/merchant/GoodsList.vue'), meta: { title: '商品管理' } },
      { path: 'orders', component: () => import('../views/merchant/OrderList.vue'), meta: { title: '订单管理' } },
      { path: 'afterSale', component: () => import('../views/merchant/AfterSale.vue'), meta: { title: '售后管理' } },
      { path: 'profile', component: () => import('../views/merchant/Profile.vue'), meta: { title: '店铺信息' } },
    ]
  },
  { path: '/', redirect: '/login' },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 周边交易系统` : '周边交易系统'
  const token = localStorage.getItem('token')
  if (to.meta.requireAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
