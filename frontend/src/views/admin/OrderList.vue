<template>
  <el-card shadow="hover">
    <div class="page-header">
      <h3>订单管理</h3>
      <div class="search-bar">
        <el-input v-model="searchOrderNo" placeholder="搜索订单号" style="width: 200px" clearable @clear="loadData" @keyup.enter="loadData" />
        <el-select v-model="searchStatus" placeholder="订单状态" clearable style="width: 120px" @change="loadData">
          <el-option label="待付款" :value="0" />
          <el-option label="待发货" :value="1" />
          <el-option label="已发货" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="5" />
          <el-option label="已评价" :value="6" />
          <el-option label="售后完成" :value="7" />
          <el-option label="售后驳回" :value="8" />
        </el-select>
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
      </div>
    </div>
    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
      <el-table-column prop="nickname" label="下单用户" />
      <el-table-column prop="shopName" label="商家" show-overflow-tooltip />
      <el-table-column label="总金额">
        <template #default="{ row }">¥{{ row.orderAmount }}</template>
      </el-table-column>
      <el-table-column label="订单状态" width="80">
        <template #default="{ row }">
          <el-tag :type="statusType(row.orderStatus)">{{ statusText(row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" show-overflow-tooltip>
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button v-if="row.orderStatus === 1" size="small" link type="primary" @click="handleDeliver(row)">发货</el-button>
          <el-button v-if="row.orderStatus === 2" size="small" link type="success" @click="handleConfirm(row)">确认收货</el-button>
          <el-button v-if="row.orderStatus === 0" size="small" link type="danger" @click="handleCancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="650px">
      <template v-if="currentOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="总金额">¥{{ currentOrder.orderAmount }}</el-descriptions-item>
          <el-descriptions-item label="下单用户">{{ currentOrder.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="所属商家">{{ currentOrder.shopName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="statusType(currentOrder.orderStatus)">{{ statusText(currentOrder.orderStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ currentOrder.payType === 1 ? '微信' : currentOrder.payType === 2 ? '支付宝' : '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ currentOrder.receiver }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ $formatTime(currentOrder.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ $formatTime(currentOrder.payTime) }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ currentOrder.logisticsCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ currentOrder.logisticsNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
        <h4 style="margin: 16px 0 8px;">商品明细</h4>
        <el-table :data="currentOrder.items || []" border size="small">
          <el-table-column label="商品图片" width="70">
            <template #default="{ row }">
              <el-image :src="row.goodsImage" fit="cover" style="width:40px;height:40px;border-radius:4px" />
            </template>
          </el-table-column>
          <el-table-column prop="goodsName" label="商品名称" show-overflow-tooltip />
          <el-table-column label="单价" width="90">
            <template #default="{ row }">¥{{ row.goodsPrice }}</template>
          </el-table-column>
          <el-table-column prop="goodsNum" label="数量" width="60" />
          <el-table-column label="小计" width="90">
            <template #default="{ row }">¥{{ row.subtotal }}</template>
          </el-table-column>
        </el-table>
      </template>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog v-model="deliverVisible" title="订单发货" width="420px">
      <el-form :model="deliverForm" label-width="80px">
        <el-form-item label="物流公司">
          <el-select v-model="deliverForm.logisticsCompany" placeholder="请选择" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运" />
            <el-option label="中通快递" value="中通快递" />
            <el-option label="圆通速递" value="圆通速递" />
            <el-option label="韵达快递" value="韵达快递" />
            <el-option label="申通快递" value="申通快递" />
            <el-option label="京东物流" value="京东物流" />
            <el-option label="邮政快递" value="邮政快递" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="deliverForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliverVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDeliver">确认发货</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminOrders, getOrderDetail, deliverOrder, confirmOrder, cancelOrder } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchOrderNo = ref('')
const searchStatus = ref(null)

const detailVisible = ref(false)
const currentOrder = ref(null)

const deliverVisible = ref(false)
const deliverForm = ref({})
const deliverOrderId = ref(null)

const statusText = (s) => ({ 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '售后中', 5: '已取消', 6: '已评价', 7: '售后完成', 8: '售后驳回' }[s] || '未知')
const statusType = (s) => ({ 0: 'warning', 1: 'primary', 2: '', 3: 'success', 5: 'info' }[s] || 'info')

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchOrderNo.value) params.keyword = searchOrderNo.value
    if (searchStatus.value !== null && searchStatus.value !== '') params.orderStatus = searchStatus.value
    const res = await getAdminOrders(params)
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

async function handleDetail(row) {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data
    detailVisible.value = true
  } catch (e) {}
}

function handleDeliver(row) {
  deliverOrderId.value = row.id
  deliverForm.value = { logisticsCompany: '', logisticsNo: '' }
  deliverVisible.value = true
}

async function submitDeliver() {
  if (!deliverForm.value.logisticsCompany || !deliverForm.value.logisticsNo) {
    ElMessage.warning('请填写完整的物流信息')
    return
  }
  try {
    await deliverOrder(deliverOrderId.value, deliverForm.value)
    ElMessage.success('发货成功')
    deliverVisible.value = false
    loadData()
  } catch (e) {}
}

async function handleConfirm(row) {
  await ElMessageBox.confirm('确定该订单已完成收货？', '确认收货')
  try {
    await confirmOrder(row.id)
    ElMessage.success('确认收货成功')
    loadData()
  } catch (e) {}
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确定取消该订单？取消后库存将恢复。', '取消订单', { type: 'warning' })
  try {
    await cancelOrder(row.id)
    ElMessage.success('订单已取消')
    loadData()
  } catch (e) {}
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; font-size: 16px; }
.search-bar { display: flex; gap: 8px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
