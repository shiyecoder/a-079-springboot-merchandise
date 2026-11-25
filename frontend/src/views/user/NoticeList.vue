<template>
  <div class="page-card">
    <div class="page-title"><span class="dot"></span>系统公告</div>
    <div class="notice-list" v-loading="loading">
      <div class="notice-item" v-for="item in noticeList" :key="item.id" @click="showDetail(item)">
        <div class="notice-left">
          <div class="notice-icon">
            <el-icon size="20"><Bell /></el-icon>
          </div>
          <div class="notice-meta">
            <span class="notice-title-text">{{ item.title }}</span>
            <span class="notice-time">{{ $formatTime(item.createTime) }}</span>
          </div>
        </div>
        <el-icon class="notice-arrow"><ArrowRight /></el-icon>
      </div>
      <el-empty v-if="!loading && noticeList.length === 0" description="暂无公告" />
    </div>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :total="total" layout="total, prev, pager, next" @change="loadData" />
    </div>

    <el-dialog v-model="detailVisible" :title="currentNotice?.title" width="560px" class="dp-dialog">
      <div class="notice-content">{{ currentNotice?.content }}</div>
      <div class="notice-footer">{{ $formatTime(currentNotice?.createTime) }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Bell, ArrowRight } from '@element-plus/icons-vue'
import { getNoticeList } from '../../api'

const noticeList = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentNotice = ref(null)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getNoticeList({ page: page.value, size: size.value })
    noticeList.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

function showDetail(item) {
  currentNotice.value = item
  detailVisible.value = true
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

.notice-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  margin-bottom: 16px;
  border: 3px solid #FFF0F3;
  background: #fff;
}
.notice-item:hover {
  background: #FFF9F2;
  border-color: #FF9A44;
  box-shadow: 0 8px 20px rgba(252, 96, 118, 0.1);
  transform: translateY(-4px);
}
.notice-left { display: flex; align-items: center; gap: 16px; flex: 1; }
.notice-icon {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  background: linear-gradient(135deg, #F6D365, #FDA085);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(253, 160, 133, 0.3);
}
.notice-meta { display: flex; flex-direction: column; gap: 6px; }
.notice-title-text { font-size: 16px; color: #2F3542; font-weight: 800; }
.notice-time { font-size: 13px; color: #A4B0BE; font-weight: 600; }
.notice-arrow { color: #FFE0E6; font-size: 18px; font-weight: bold; transition: all 0.3s; }
.notice-item:hover .notice-arrow { color: #FC6076; transform: translateX(4px); }

.notice-content {
  line-height: 1.8;
  color: #57606F;
  font-size: 15px;
  padding: 12px 0;
  font-weight: 500;
}
.notice-footer {
  text-align: right;
  color: #A4B0BE;
  font-size: 13px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 2px dashed #FFE0E6;
  font-weight: 600;
}

.pagination-wrap { display: flex; justify-content: center; margin-top: 32px; }
:deep(.el-pagination .el-pager li.is-active) { background: #FC6076; color: #fff; border-radius: 8px; }
:deep(.dp-dialog .el-dialog) { border-radius: 20px; }
</style>
