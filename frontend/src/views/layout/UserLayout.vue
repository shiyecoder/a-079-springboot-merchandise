<template>
  <el-container class="user-layout">
    <el-header class="user-header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/user/home')">
          <span class="logo-icon">✨</span>
          <span class="logo-text">周边交易</span>
        </div>
        <nav class="nav-links">
          <router-link to="/user/home" :class="{ active: $route.path === '/user/home' }">首页</router-link>
          <router-link to="/user/orders" :class="{ active: $route.path === '/user/orders' }">我的订单</router-link>
          <router-link to="/user/favorites" :class="{ active: $route.path === '/user/favorites' }">我的收藏</router-link>
          <router-link to="/user/cart" :class="{ active: $route.path === '/user/cart' }">
            购物车
            <el-badge v-if="cartCount > 0" :value="cartCount" :max="99" class="dopamine-badge" />
          </router-link>
          <router-link to="/user/notices" :class="{ active: $route.path === '/user/notices' }">公告</router-link>
        </nav>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="36" :src="userInfo.avatar || ''" icon="UserFilled" class="user-avatar" />
              <span class="user-name">{{ userInfo.nickname || '用户' }}</span>
              <el-icon size="14"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu class="dopamine-dropdown">
                <el-dropdown-item command="profile"><el-icon><UserFilled /></el-icon>个人信息</el-dropdown-item>
                <el-dropdown-item command="address"><el-icon><Location /></el-icon>收货地址</el-dropdown-item>
                <el-dropdown-item command="afterSale"><el-icon><Service /></el-icon>售后服务</el-dropdown-item>
                <el-dropdown-item divided command="logout"><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    <el-main class="user-main">
      <router-view />
    </el-main>
    <footer class="user-footer">
      <span>© 2026 周边交易商城 · 发现你喜爱的周边 🎈</span>
    </footer>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowDown, UserFilled, Location, Service, SwitchButton } from '@element-plus/icons-vue'
import { getUserInfo, getCartCount } from '../../api'

const router = useRouter()
const userInfo = ref({})
const cartCount = ref(0)

onMounted(async () => {
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
  } catch (e) {}
  try {
    const res = await getCartCount()
    cartCount.value = res.data
  } catch (e) {}
})

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('userType')
    router.push('/login')
  } else if (cmd === 'profile') {
    router.push('/user/profile')
  } else if (cmd === 'address') {
    router.push('/user/address')
  } else if (cmd === 'afterSale') {
    router.push('/user/afterSale')
  }
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  background: #FFF9F2; /* 温暖奶油白背景 */
}

.user-header {
  background: linear-gradient(135deg, #FF9A44 0%, #FC6076 100%); /* 活力橙粉渐变 */
  height: 68px !important;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 4px 24px rgba(252, 96, 118, 0.25);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.logo:hover {
  transform: scale(1.05) rotate(-2deg);
}
.logo-icon { font-size: 28px; }
.logo-text {
  font-size: 22px;
  font-weight: 800;
  color: #fff;
  letter-spacing: 2px;
  text-shadow: 2px 2px 0px rgba(0,0,0,0.1);
}

.nav-links {
  display: flex;
  gap: 8px;
}
.nav-links a {
  text-decoration: none;
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;
  padding: 8px 20px;
  border-radius: 24px;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  font-weight: 600;
  position: relative;
}
.nav-links a:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}
.nav-links a.active {
  color: #FC6076;
  background: #fff;
  box-shadow: 0 4px 12px rgba(252, 96, 118, 0.3);
  transform: translateY(-2px);
}

:deep(.dopamine-badge .el-badge__content) {
  background-color: #F6D365;
  color: #D35400;
  font-weight: bold;
  border: 2px solid #fff;
}

.header-right .user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 30px;
  transition: background 0.3s;
}
.header-right .user-info:hover {
  background: rgba(255, 255, 255, 0.15);
}
.user-avatar {
  border: 3px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.user-name {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
}
.header-right .el-icon { color: rgba(255,255,255,0.9); font-weight: bold; }

.user-main {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  padding: 32px 24px;
}

.user-footer {
  text-align: center;
  padding: 24px;
  color: #FC6076;
  font-size: 14px;
  font-weight: 500;
  border-top: 3px dashed #FFE0E6;
  margin-top: 20px;
  opacity: 0.8;
}
</style>
