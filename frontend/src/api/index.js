import request from '../utils/request'

// ========== 认证相关 ==========
export const login = (data) => request.post('/api/auth/login', data)
export const register = (data) => request.post('/api/auth/register', data)
export const getUserInfo = () => request.get('/api/auth/info')
export const updateInfo = (data) => request.put('/api/auth/update', data)
export const updatePassword = (data) => request.put('/api/auth/password', data)

// ========== 用户管理 ==========
export const getUserList = (params) => request.get('/api/user/list', { params })
export const getUserDetail = (id) => request.get(`/api/user/detail/${id}`)
export const updateUser = (id, data) => request.put(`/api/user/update/${id}`, data)
export const deleteUser = (id) => request.delete(`/api/user/delete/${id}`)
export const updateUserStatus = (id, status) => request.put(`/api/user/status/${id}`, { status })
export const resetPassword = (id) => request.put(`/api/user/resetPwd/${id}`)

// ========== 商家管理 ==========
export const getMerchantList = (params) => request.get('/api/merchant/list', { params })
export const auditMerchant = (id, data) => request.put(`/api/merchant/audit/${id}`, data)
export const getMerchantDetail = (id) => request.get(`/api/merchant/detail/${id}`)
export const getMerchantInfo = () => request.get('/api/merchant/info')
export const updateMerchant = (data) => request.put('/api/merchant/update', data)
export const adminUpdateMerchant = (id, data) => request.put(`/api/merchant/adminUpdate/${id}`, data)
export const updateMerchantStatus = (id, shopStatus) => request.put(`/api/merchant/status/${id}`, { shopStatus })

// ========== 分类管理 ==========
export const getCategoryList = (params) => request.get('/api/category/list', { params })
export const getCategoryTree = () => request.get('/api/category/tree')
export const addCategory = (data) => request.post('/api/category/add', data)
export const updateCategory = (data) => request.put('/api/category/update', data)
export const deleteCategory = (id) => request.delete(`/api/category/delete/${id}`)

// ========== 商品管理 ==========
export const getGoodsList = (params) => request.get('/api/goods/list', { params })
export const getGoodsManageList = (params) => request.get('/api/goods/manage/list', { params })
export const getGoodsDetail = (id) => request.get(`/api/goods/detail/${id}`)
export const publishGoods = (data) => request.post('/api/goods/publish', data)
export const updateGoods = (data) => request.put('/api/goods/update', data)
export const auditGoods = (id, data) => request.put(`/api/goods/audit/${id}`, data)
export const shelfGoods = (id, data) => request.put(`/api/goods/shelf/${id}`, data)
export const deleteGoods = (id) => request.delete(`/api/goods/delete/${id}`)

// ========== 订单管理 ==========
export const createOrder = (data) => request.post('/api/order/create', data)
export const payOrder = (id) => request.put(`/api/order/pay/${id}`)
export const getMyOrders = (params) => request.get('/api/order/my/list', { params })
export const getMerchantOrders = (params) => request.get('/api/order/merchant/list', { params })
export const getAdminOrders = (params) => request.get('/api/order/admin/list', { params })
export const getOrderDetail = (id) => request.get(`/api/order/detail/${id}`)
export const deliverOrder = (id, data) => request.put(`/api/order/deliver/${id}`, data)
export const confirmOrder = (id) => request.put(`/api/order/confirm/${id}`)
export const cancelOrder = (id) => request.put(`/api/order/cancel/${id}`)

// ========== 购物车 ==========
export const getCartList = (params) => request.get('/api/cart/list', { params })
export const addToCart = (data) => request.post('/api/cart/add', data)
export const updateCart = (id, data) => request.put(`/api/cart/update/${id}`, data)
export const deleteCart = (id) => request.delete(`/api/cart/delete/${id}`)
export const getCartCount = () => request.get('/api/cart/count')

// ========== 收藏 ==========
export const getCollectList = (params) => request.get('/api/collect/list', { params })
export const toggleCollect = (data) => request.post('/api/collect/toggle', data)
export const checkCollect = (goodsId) => request.get(`/api/collect/check/${goodsId}`)

// ========== 评价 ==========
export const getEvaluateList = (goodsId, params) => request.get(`/api/evaluate/list/${goodsId}`, { params })
export const addEvaluate = (data) => request.post('/api/evaluate/add', data)

// ========== 售后 ==========
export const applyAfterSale = (data) => request.post('/api/afterSale/apply', data)
export const getAfterSaleByOrder = (orderId) => request.get(`/api/afterSale/byOrder/${orderId}`)
export const getMyAfterSale = (params) => request.get('/api/afterSale/myList', { params })
export const getMerchantAfterSale = (params) => request.get('/api/afterSale/merchantList', { params })
export const getAdminAfterSale = (params) => request.get('/api/afterSale/adminList', { params })
export const handleAfterSale = (data) => request.put('/api/afterSale/handle', data)

// ========== 收货地址 ==========
export const getAddressList = () => request.get('/api/address/list')
export const addAddress = (data) => request.post('/api/address/add', data)
export const updateAddress = (data) => request.put('/api/address/update', data)
export const deleteAddress = (id) => request.delete(`/api/address/delete/${id}`)

// ========== 公告 ==========
export const getNoticeList = (params) => request.get('/api/notice/list', { params })
export const addNotice = (data) => request.post('/api/notice/add', data)
export const updateNotice = (data) => request.put('/api/notice/update', data)
export const deleteNotice = (id) => request.delete(`/api/notice/delete/${id}`)

// ========== 菜单管理 ==========
export const getMenuTree = () => request.get('/api/menu/tree')
export const getMenuList = () => request.get('/api/menu/list')
export const addMenu = (data) => request.post('/api/menu/add', data)
export const updateMenu = (data) => request.put('/api/menu/update', data)
export const deleteMenu = (id) => request.delete(`/api/menu/delete/${id}`)
export const getMyMenus = () => request.get('/api/menu/myMenus')

// ========== 角色管理 ==========
export const getRoleList = (params) => request.get('/api/role/list', { params })
export const getAllRoles = () => request.get('/api/role/listAll')
export const addRole = (data) => request.post('/api/role/add', data)
export const updateRole = (data) => request.put('/api/role/update', data)
export const deleteRole = (id) => request.delete(`/api/role/delete/${id}`)
export const assignMenus = (roleId, menuIds) => request.post(`/api/role/assignMenus?roleId=${roleId}`, menuIds)
export const getRoleMenuIds = (roleId) => request.get(`/api/role/menuIds/${roleId}`)

// ========== 统计 ==========
export const getStatCards = () => request.get('/api/statistics/cards')
export const getOrderTrend = () => request.get('/api/statistics/orderTrend')
export const getCategoryDistribution = () => request.get('/api/statistics/categoryDistribution')
export const getRevenueTrend = () => request.get('/api/statistics/revenueTrend')
export const getOrderStatusDistribution = () => request.get('/api/statistics/orderStatusDistribution')
export const getHotGoods = () => request.get('/api/statistics/hotGoods')
export const getUserTrend = () => request.get('/api/statistics/userTrend')
export const getMerchantRank = () => request.get('/api/statistics/merchantRank')

// ========== 文件上传 ==========
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
