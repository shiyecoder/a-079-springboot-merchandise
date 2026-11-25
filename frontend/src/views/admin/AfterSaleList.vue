<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>售后管理</h3>
      <el-select v-model="searchStatus" placeholder="售后状态" clearable style="width: 140px" @change="loadData">
        <el-option label="待处理" :value="0" />
        <el-option label="已同意" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
    </div>
    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
      <el-table-column prop="reason" label="售后原因" show-overflow-tooltip />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag v-if="row.handleStatus === 0" type="warning">待处理</el-tag>
          <el-tag v-else-if="row.handleStatus === 1" type="success">已同意</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间">
        <template #default="{ row }">{{ $formatTime(row.applyTime) }}</template>
      </el-table-column>
      <el-table-column prop="handleResult" label="处理结果" show-overflow-tooltip />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <template v-if="row.handleStatus === 0">
            <el-button size="small" link type="success" @click="handleProcess(row, 1)">同意</el-button>
            <el-button size="small" link type="danger" @click="handleProcess(row, 2)">拒绝</el-button>
          </template>
          <span v-else style="color: #999;">已处理</span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminAfterSale, handleAfterSale } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchStatus = ref(null)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchStatus.value !== null && searchStatus.value !== '') params.status = searchStatus.value
    const res = await getAdminAfterSale(params)
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

async function handleProcess(row, status) {
  const action = status === 1 ? '同意' : '拒绝'
  const { value } = await ElMessageBox.prompt(`请输入处理意见`, `${action}售后`, { confirmButtonText: '确定', cancelButtonText: '取消' })
  await handleAfterSale({ id: row.id, handleStatus: status, handleResult: value })
  ElMessage.success('处理成功')
  loadData()
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
