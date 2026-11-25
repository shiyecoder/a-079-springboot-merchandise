<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>订单管理</h3>
      <el-select v-model="searchStatus" placeholder="全部状态" clearable style="width: 140px" @change="loadData">
        <el-option label="待付款" :value="0" />
        <el-option label="已付款" :value="1" />
        <el-option label="已发货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="5" />
        <el-option label="已评价" :value="6" />
        <el-option label="售后完成" :value="7" />
        <el-option label="售后驳回" :value="8" />
      </el-select>
    </div>
    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
      <el-table-column label="总金额"><template #default="{ row }">¥{{ row.orderAmount }}</template></el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusType(row.orderStatus)">{{ statusText(row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="收货人" prop="receiver" />
      <el-table-column label="联系电话" prop="receiverPhone" />
      <el-table-column label="下单时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button v-if="row.orderStatus === 1" size="small" type="primary" @click="handleDeliver(row)">发货</el-button>
          <el-button size="small" @click="handleDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>

    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder.orderAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusText(currentOrder.orderStatus) }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ $formatTime(currentOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.receiverAddress }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder.receiver }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMerchantOrders, deliverOrder, getOrderDetail } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchStatus = ref(null)
const detailVisible = ref(false)
const currentOrder = ref(null)

const statusText = (s) => ({ 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成', 4: '售后中', 5: '已取消', 6: '已评价', 7: '售后完成', 8: '售后驳回' }[s] || '未知')
const statusType = (s) => ['warning', 'primary', '', 'success', 'info'][s] || 'info'

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchStatus.value !== null && searchStatus.value !== '') params.orderStatus = searchStatus.value
    const res = await getMerchantOrders(params)
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

async function handleDeliver(row) {
  await ElMessageBox.confirm('确定发货？', '提示')
  await deliverOrder(row.id, {})
  ElMessage.success('发货成功')
  loadData()
}

async function handleDetail(row) {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data
    detailVisible.value = true
  } catch (e) {}
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
