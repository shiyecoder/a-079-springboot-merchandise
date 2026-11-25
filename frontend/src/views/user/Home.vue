<template>
  <div class="home-page">
    <div class="search-section">
      <div class="search-box">
        <el-input v-model="searchName" placeholder="搜索你喜爱的周边..." size="large" clearable
                  @keyup.enter="loadData" class="search-input">
          <template #append>
            <el-button icon="Search" @click="loadData" class="search-btn" />
          </template>
        </el-input>
      </div>
    </div>
    <div class="category-bar">
      <span :class="['cat-item', { active: !selectedCategory }]"
            @click="selectedCategory = null; loadData()">全部</span>
      <span v-for="cat in categories" :key="cat.id"
            :class="['cat-item', { active: selectedCategory === cat.id }]"
            @click="selectedCategory = cat.id; loadData()">{{ cat.categoryName }}</span>
    </div>
    <div class="goods-grid" v-loading="loading">
      <div class="goods-card" v-for="item in goodsList" :key="item.id" @click="goDetail(item.id)">
        <div class="goods-img">
          <el-image :src="item.image" fit="cover" lazy />
          <div class="goods-tag" v-if="item.sales > 50">🔥 热销</div>
        </div>
        <div class="goods-info">
          <h4 class="goods-name">{{ item.goodsName }}</h4>
          <div class="goods-bottom">
            <span class="goods-price">¥<em>{{ item.price }}</em></span>
            <span class="goods-sales">已售 {{ item.sales || 0 }}</span>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && goodsList.length === 0" description="暂无商品" />
    </div>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[12, 24, 48]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getGoodsList, getCategoryTree } from '../../api'

const router = useRouter()
const goodsList = ref([])
const categories = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(12)
const total = ref(0)
const searchName = ref('')
const selectedCategory = ref(null)

onMounted(async () => {
  try {
    const res = await getCategoryTree()
    const flat = []
    const flatten = (list) => list.forEach(item => {
      flat.push(item)
      if (item.children) flatten(item.children)
    })
    flatten(res.data || [])
    categories.value = flat
  } catch (e) {}
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchName.value) params.keyword = searchName.value
    if (selectedCategory.value) params.categoryId = selectedCategory.value
    const res = await getGoodsList(params)
    goodsList.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

function goDetail(id) {
  router.push(`/user/goods/${id}`)
}
</script>

<style scoped>
.search-section {
  display: flex;
  justify-content: center;
  margin-bottom: 32px;
}
.search-box { width: 560px; }
:deep(.search-input .el-input__wrapper) {
  border-radius: 30px;
  box-shadow: 0 0 0 3px #FFE0E6 inset;
  padding: 6px 12px 6px 24px;
  background: #fff;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
:deep(.search-input .el-input__wrapper:hover),
:deep(.search-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px #FC6076 inset;
  transform: translateY(-2px);
}
:deep(.search-input .el-input-group__append) {
  background: linear-gradient(135deg, #4FACFE, #00F2FE);
  color: #fff;
  border: none;
  border-radius: 0 30px 30px 0;
  padding: 0 24px;
  box-shadow: 0 4px 12px rgba(79, 172, 254, 0.3);
}

.category-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 32px;
  padding: 0 8px;
}
.cat-item {
  padding: 8px 20px;
  border-radius: 24px;
  font-size: 14px;
  cursor: pointer;
  color: #FC6076;
  background: #FFF0F3;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  font-weight: 600;
  border: 2px solid transparent;
}
.cat-item:hover {
  background: #FFE0E6;
  transform: translateY(-3px);
}
.cat-item.active {
  background: linear-gradient(135deg, #FF9A44, #FC6076);
  color: #fff;
  box-shadow: 0 6px 16px rgba(252, 96, 118, 0.3);
  transform: translateY(-3px);
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  min-height: 200px;
}
.goods-card {
  background: #fff;
  border-radius: 24px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.06);
  border: 3px solid #FFF0F3;
}
.goods-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 32px rgba(252, 96, 118, 0.15);
  border-color: #FF9A44;
}
.goods-img {
  position: relative;
  overflow: hidden;
  border-radius: 20px 20px 0 0;
}
.goods-img .el-image {
  width: 100%;
  height: 220px;
  display: block;
  transition: transform 0.5s;
}
.goods-card:hover .goods-img .el-image {
  transform: scale(1.08);
}
.goods-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #F6D365, #FDA085);
  color: #fff;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 800;
  box-shadow: 0 4px 12px rgba(253, 160, 133, 0.4);
}
.goods-info {
  padding: 16px 20px 20px;
}
.goods-name {
  font-size: 16px;
  color: #2F3542;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 700;
}
.goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}
.goods-price {
  color: #FF4757;
  font-size: 14px;
  font-weight: 800;
}
.goods-price em {
  font-size: 24px;
  font-style: normal;
}
.goods-sales {
  color: #A4B0BE;
  font-size: 13px;
  font-weight: 600;
  background: #F1F2F6;
  padding: 2px 8px;
  border-radius: 8px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
:deep(.el-pagination .el-pager li.is-active) {
  background: #FC6076;
  color: #fff;
  border-radius: 8px;
  font-weight: bold;
}
:deep(.el-pagination .el-pager li) {
  border-radius: 8px;
  font-weight: bold;
}
</style>
