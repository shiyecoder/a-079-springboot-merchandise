<template>
  <div class="page-card">
    <div class="page-title"><span class="dot"></span>我的收藏</div>
    <div class="fav-grid" v-loading="loading">
      <div class="fav-card" v-for="item in favList" :key="item.id">
        <div class="fav-img" @click="$router.push(`/user/goods/${item.goods?.id}`)">
          <el-image :src="item.goods?.image" fit="cover" lazy />
        </div>
        <div class="fav-info">
          <h4 @click="$router.push(`/user/goods/${item.goods?.id}`)">{{ item.goods?.goodsName }}</h4>
          <div class="fav-bottom">
            <span class="fav-price">¥<em>{{ item.goods?.price }}</em></span>
            <el-button size="small" class="cancel-btn" @click="handleRemove(item)">取消收藏</el-button>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="!loading && favList.length === 0" description="暂无收藏" />
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[12, 24]" :total="total"
        layout="total, prev, pager, next" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCollectList, toggleCollect } from '../../api'

const favList = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(12)
const total = ref(0)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getCollectList({ page: page.value, size: size.value })
    favList.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

async function handleRemove(item) {
  await toggleCollect({ goodsId: item.goodsId })
  ElMessage.success('已取消收藏')
  loadData()
}
</script>

<style scoped>
.page-card {
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.06);
  border: 3px solid #FFF0F3;
}
.page-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 800;
  color: #2F3542;
  margin-bottom: 24px;
}
.page-title .dot {
  width: 8px;
  height: 24px;
  background: linear-gradient(180deg, #FF9A44, #FC6076);
  border-radius: 4px;
}

.fav-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}
.fav-card {
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(252, 96, 118, 0.05);
  border: 3px solid #FFF0F3;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.fav-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(252, 96, 118, 0.15);
  border-color: #FF9A44;
}
.fav-img {
  cursor: pointer;
  overflow: hidden;
  border-radius: 16px 16px 0 0;
}
.fav-img .el-image {
  width: 100%;
  height: 180px;
  display: block;
  transition: transform 0.5s;
}
.fav-card:hover .fav-img .el-image {
  transform: scale(1.08);
}
.fav-info { padding: 16px; }
.fav-info h4 {
  font-size: 15px;
  margin: 0 0 12px 0;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #2F3542;
  font-weight: 700;
  transition: color 0.2s;
}
.fav-info h4:hover { color: #FC6076; }
.fav-bottom { display: flex; justify-content: space-between; align-items: center; }
.fav-price { color: #FF4757; font-size: 14px; font-weight: 800; }
.fav-price em { font-size: 20px; font-style: normal; }
.cancel-btn {
  background: #FFF0F3 !important;
  border: none !important;
  color: #FC6076 !important;
  border-radius: 10px !important;
  font-weight: 700 !important;
  padding: 8px 16px !important;
}
.cancel-btn:hover {
  background: #FFE0E6 !important;
  transform: translateY(-1px);
}
.pagination-wrap { display: flex; justify-content: center; margin-top: 32px; }
:deep(.el-pagination .el-pager li.is-active) { background: #FC6076; color: #fff; border-radius: 8px; }
</style>
