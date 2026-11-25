<template>
  <el-container class="merchant-layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <el-icon size="24"><ShopFilled /></el-icon>
        <span v-show="!isCollapse">商家中心</span>
      </div>
      <el-menu :default-active="$route.path" router :collapse="isCollapse"
               background-color="#1b2a4a" text-color="#ffffffb3" active-text-color="#409eff"
               class="side-menu">
        <el-menu-item index="/merchant/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/merchant/goods">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/merchant/orders">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/merchant/afterSale">
          <el-icon><Service /></el-icon>
          <span>售后管理</span>
        </el-menu-item>
        <el-menu-item index="/merchant/profile">
          <el-icon><Setting /></el-icon>
          <span>店铺信息</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>商家中心</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userInfo.avatar || ''" icon="UserFilled" />
              <span class="username">{{ userInfo.nickname || '商家' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserInfo } from '../../api'

const router = useRouter()
const isCollapse = ref(false)
const userInfo = ref({})

onMounted(async () => {
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
  } catch (e) {}
})

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('userType')
    router.push('/login')
  }
}
</script>

<style scoped>
.merchant-layout { height: 100vh; }
.aside {
  background: #1b2a4a;
  transition: width 0.3s;
  overflow-x: hidden;
}
.logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  border-bottom: 1px solid #ffffff1a;
}
.side-menu { border-right: none; }
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  padding: 0 20px;
  height: 56px;
}
.header-left { display: flex; align-items: center; gap: 16px; }
.collapse-btn { font-size: 20px; cursor: pointer; color: #333; }
.header-right .user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.username { color: #333; font-size: 14px; }
.main { background: #f0f2f5; padding: 20px; }
</style>
