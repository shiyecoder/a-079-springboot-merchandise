<template>
  <div class="page-card">
    <div class="page-title"><span class="dot"></span>售后服务</div>
    <el-table :data="tableData" v-loading="loading" class="dp-table">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
      <el-table-column prop="reason" label="售后原因" show-overflow-tooltip />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.handleStatus === 0" class="status-tag status-pending" round>待处理</el-tag>
          <el-tag v-else-if="row.handleStatus === 1" class="status-tag status-approved" round>已同意</el-tag>
          <el-tag v-else class="status-tag status-rejected" round>已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="handleResult" label="处理结果" show-overflow-tooltip />
      <el-table-column label="申请时间" width="180">
        <template #default="{ row }">
          <span class="time-text">{{ $formatTime(row.applyTime) }}</span>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && tableData.length === 0" description="暂无售后记录" />
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :total="total" layout="total, prev, pager, next" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyAfterSale } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getMyAfterSale({ page: page.value, size: size.value })
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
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

:deep(.dp-table .el-table__header th) {
  background: #FFF0F3 !important;
  color: #FC6076;
  font-weight: 800;
  font-size: 14px;
}
:deep(.dp-table .el-table__row:hover > td) {
  background: #FFF9F2 !important;
}

.status-tag { font-weight: 800; border: none !important; padding: 0 12px; }
.status-pending { background: #FFF9E6; color: #FDA085; }
.status-approved { background: #E8F8F5; color: #20BF55; }
.status-rejected { background: #FFF0F3; color: #FF4757; }

.time-text { color: #747D8C; font-weight: 500; }

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 24px; }
:deep(.el-pagination .el-pager li.is-active) { background: #FC6076; color: #fff; border-radius: 8px; }
</style>
