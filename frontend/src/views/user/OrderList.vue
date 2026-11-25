<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title"><span class="dot"></span>我的订单</div>
      <el-select v-model="searchStatus" placeholder="全部状态" clearable class="dopamine-select" @change="loadData">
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
    <el-table :data="tableData" v-loading="loading" class="dp-table">
      <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
      <el-table-column label="总金额">
        <template #default="{ row }">
          <span class="price-text">¥{{ row.orderAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :class="'status-tag status-' + row.orderStatus" round>{{ statusText(row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间">
        <template #default="{ row }">
          <span class="time-text">{{ $formatTime(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="240">
        <template #default="{ row }">
          <el-button v-if="row.orderStatus === 0" type="primary" class="action-btn pay-btn" @click="handlePay(row)">付款</el-button>
          <el-button v-if="row.orderStatus === 0" class="action-btn cancel-order-btn" @click="handleCancel(row)">取消</el-button>
          <el-button v-if="row.orderStatus === 2" type="success" class="action-btn confirm-btn" @click="handleConfirm(row)">确认收货</el-button>
          <el-button v-if="row.orderStatus === 3" type="warning" class="action-btn eval-btn" @click="handleEvaluate(row)">评价</el-button>
          <el-button v-if="[1, 2, 3, 6].includes(row.orderStatus)" type="danger" class="action-btn after-btn" @click="handleAfterSale(row)">售后</el-button>
          <el-button v-if="[7, 8].includes(row.orderStatus)" type="info" class="action-btn reason-btn" @click="viewAfterSaleResult(row)">查看结果</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && tableData.length === 0" description="暂无订单" />
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page" v-model:page-size="size"
        :page-sizes="[10, 20, 50]" :total="total"
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" />
    </div>

    <!-- ====== 付款弹窗 ====== -->
    <el-dialog v-model="payVisible" title="" width="480px" :show-close="false" class="pay-dialog">
      <template #header>
        <div class="pay-header">
          <div class="pay-header-icon">💳</div>
          <h3>订单支付</h3>
        </div>
      </template>
      <div class="pay-body" v-if="payingOrder">
        <div class="pay-order-info">
          <div class="pay-info-row"><span class="label">订单号</span><span class="val">{{ payingOrder.orderNo }}</span></div>
          <div class="pay-info-row"><span class="label">下单时间</span><span class="val">{{ $formatTime(payingOrder.createTime) }}</span></div>
          <div class="pay-info-row total"><span class="label">待支付金额</span><span class="val price">¥{{ payingOrder.orderAmount }}</span></div>
        </div>
        <div class="pay-method-title">选择支付方式</div>
        <div class="pay-methods">
          <div :class="['pay-method', { active: payMethod === 'wechat' }]" @click="payMethod = 'wechat'">
            <span class="pm-icon">💬</span>
            <span class="pm-name">微信支付</span>
            <span class="pm-check" v-if="payMethod === 'wechat'">✓</span>
          </div>
          <div :class="['pay-method', { active: payMethod === 'alipay' }]" @click="payMethod = 'alipay'">
            <span class="pm-icon">💙</span>
            <span class="pm-name">支付宝</span>
            <span class="pm-check" v-if="payMethod === 'alipay'">✓</span>
          </div>
          <div :class="['pay-method', { active: payMethod === 'balance' }]" @click="payMethod = 'balance'">
            <span class="pm-icon">👛</span>
            <span class="pm-name">余额支付</span>
            <span class="pm-check" v-if="payMethod === 'balance'">✓</span>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="pay-footer">
          <el-button @click="payVisible = false" class="dialog-cancel">取消</el-button>
          <el-button type="primary" :loading="payLoading" class="dialog-pay-btn" @click="confirmPay">
            确认支付 · ¥{{ payingOrder?.orderAmount }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- ====== 支付成功弹窗 ====== -->
    <el-dialog v-model="paySuccessVisible" width="400px" :show-close="false" :close-on-click-modal="false" class="success-dialog">
      <div class="success-body">
        <div class="success-icon">✅</div>
        <h3>支付成功</h3>
        <p>您已通过{{ payMethodName }}完成支付</p>
        <el-button type="primary" class="btn-ok" @click="paySuccessVisible = false">我知道了</el-button>
      </div>
    </el-dialog>

    <!-- ====== 确认收货弹窗 ====== -->
    <el-dialog v-model="confirmVisible" title="" width="440px" :show-close="false" class="confirm-dialog">
      <div class="confirm-body">
        <div class="confirm-icon">📦</div>
        <h3>确认收货</h3>
        <p>请确认您已收到所有商品，确认后订单将标记为完成。如有问题请先申请售后。</p>
        <div class="confirm-order" v-if="confirmingOrder">
          <span>订单号：{{ confirmingOrder.orderNo }}</span>
          <span class="confirm-amount">¥{{ confirmingOrder.orderAmount }}</span>
        </div>
      </div>
      <template #footer>
        <div class="confirm-footer">
          <el-button @click="confirmVisible = false" class="dialog-cancel">再看看</el-button>
          <el-button type="primary" :loading="confirmLoading" class="dialog-confirm-btn" @click="doConfirm">确认收货</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- ====== 评价弹窗 ====== -->
    <el-dialog v-model="evaluateVisible" title="" width="600px" :show-close="false" class="eval-dialog">
      <template #header>
        <div class="eval-header">
          <span class="eval-header-icon">⭐</span>
          <h3>评价订单</h3>
        </div>
      </template>
      <div class="eval-body">
        <div class="eval-item-card" v-for="(item, idx) in evaluateItems" :key="idx">
          <div class="eval-goods-info">
            <el-image :src="item.goodsImage" fit="cover" class="eval-goods-img" />
            <div class="eval-goods-meta">
              <div class="eval-goods-name">{{ item.goodsName }}</div>
              <div class="eval-goods-price">¥{{ item.goodsPrice }} × {{ item.goodsNum }}</div>
            </div>
          </div>
          <div class="eval-section">
            <div class="eval-label">评分</div>
            <div class="eval-stars">
              <el-rate v-model="item.score" :texts="['很差','较差','一般','满意','非常满意']" show-text class="dopamine-rate" />
            </div>
          </div>
          <div class="eval-section">
            <div class="eval-label">评价内容</div>
            <el-input v-model="item.content" type="textarea" :rows="3"
                      placeholder="分享你对这件商品的评价~" class="dopamine-textarea" maxlength="200" show-word-limit />
          </div>
        </div>
      </div>
      <template #footer>
        <div class="eval-footer">
          <el-button @click="evaluateVisible = false" class="dialog-cancel">暂不评价</el-button>
          <el-button type="primary" class="dialog-submit" @click="submitEvaluate">发布评价</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- ====== 售后弹窗 ====== -->
    <el-dialog v-model="afterSaleVisible" title="" width="520px" :show-close="false" class="after-dialog">
      <template #header>
        <div class="after-header">
          <span class="after-header-icon">🛠️</span>
          <h3>申请售后</h3>
        </div>
      </template>
      <div class="after-body">
        <div class="after-order-info" v-if="afterSaleForm.orderNo">
          <span class="label">关联订单</span>
          <span class="val">{{ afterSaleForm.orderNo }}</span>
        </div>
        <div class="after-section">
          <div class="after-label">售后类型</div>
          <div class="after-types">
            <div :class="['after-type', { active: afterSaleType === 'refund' }]" @click="afterSaleType = 'refund'">
              <span class="at-icon">💰</span>
              <span>仅退款</span>
            </div>
            <div v-if="[2, 3, 6].includes(afterSaleOrderStatus)" :class="['after-type', { active: afterSaleType === 'return' }]" @click="afterSaleType = 'return'">
              <span class="at-icon">📦</span>
              <span>退货退款</span>
            </div>
            <div v-if="[2, 3, 6].includes(afterSaleOrderStatus)" :class="['after-type', { active: afterSaleType === 'exchange' }]" @click="afterSaleType = 'exchange'">
              <span class="at-icon">🔄</span>
              <span>换货</span>
            </div>
          </div>
        </div>
        <div class="after-section">
          <div class="after-label">详细描述</div>
          <el-input v-model="afterSaleForm.reason" type="textarea" :rows="4"
                    placeholder="请详细描述您遇到的问题，以便我们更好地为您服务" class="dopamine-textarea" />
        </div>
      </div>
      <template #footer>
        <div class="after-footer">
          <el-button @click="afterSaleVisible = false" class="dialog-cancel">取消</el-button>
          <el-button type="primary" class="dialog-submit" @click="submitAfterSale">提交申请</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- ====== 售后结果弹窗 ====== -->
    <el-dialog v-model="resultVisible" title="" width="480px" :show-close="false" class="result-dialog">
      <template #header>
        <div class="result-header" :class="resultInfo.handleStatus === 2 ? 'rejected' : 'approved'">
          <span class="result-header-icon">{{ resultInfo.handleStatus === 2 ? '❌' : '✅' }}</span>
          <h3>{{ resultInfo.handleStatus === 2 ? '售后已驳回' : '售后已完成' }}</h3>
        </div>
      </template>
      <div class="result-body">
        <div class="result-row">
          <span class="result-label">关联订单</span>
          <span class="result-val">{{ resultInfo.orderNo || '-' }}</span>
        </div>
        <div class="result-row">
          <span class="result-label">售后类型</span>
          <span class="result-val">{{ { 1: '仅退款', 2: '退货退款', 3: '换货' }[resultInfo.afterSaleType] || '-' }}</span>
        </div>
        <div class="result-row">
          <span class="result-label">申请原因</span>
          <span class="result-val">{{ resultInfo.reason || '-' }}</span>
        </div>
        <div class="result-row highlight">
          <span class="result-label">处理结果</span>
          <span class="result-val">{{ resultInfo.handleResult || '-' }}</span>
        </div>
      </div>
      <template #footer>
        <div class="result-footer">
          <el-button type="primary" class="dialog-submit" @click="resultVisible = false">我知道了</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyOrders, payOrder, cancelOrder, confirmOrder, addEvaluate, applyAfterSale, getAfterSaleByOrder } from '../../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchStatus = ref(null)

const statusText = (s) => ({ 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成', 4: '售后中', 5: '已取消', 6: '已评价', 7: '售后完成', 8: '售后驳回' }[s] || '未知')

const payVisible = ref(false)
const payLoading = ref(false)
const payingOrder = ref(null)
const payMethod = ref('wechat')
const paySuccessVisible = ref(false)

const confirmVisible = ref(false)
const confirmLoading = ref(false)
const confirmingOrder = ref(null)

const evaluateVisible = ref(false)
const evaluateItems = ref([])
const afterSaleVisible = ref(false)
const afterSaleForm = ref({ orderId: null, orderNo: '', merchantId: null, reason: '' })
const afterSaleType = ref('refund')

const payMethodName = computed(() => {
  const map = { wechat: '微信支付', alipay: '支付宝', balance: '余额支付' }
  return map[payMethod.value] || ''
})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (searchStatus.value !== null && searchStatus.value !== '') params.orderStatus = searchStatus.value
    const res = await getMyOrders(params)
    tableData.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {}
  loading.value = false
}

function handlePay(row) {
  payingOrder.value = row
  payMethod.value = 'wechat'
  payVisible.value = true
}

async function confirmPay() {
  payLoading.value = true
  try {
    await payOrder(payingOrder.value.id)
    payVisible.value = false
    paySuccessVisible.value = true
    loadData()
  } catch (e) {}
  payLoading.value = false
}

async function handleCancel(row) {
  try {
    await ElMessage.confirm('确定取消该订单吗？取消后库存将恢复。', '取消订单', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning',
      customClass: 'dopamine-msgbox'
    })
  } catch { return }
  await cancelOrder(row.id)
  ElMessage.success('订单已取消')
  loadData()
}

function handleConfirm(row) {
  confirmingOrder.value = row
  confirmVisible.value = true
}

async function doConfirm() {
  confirmLoading.value = true
  try {
    await confirmOrder(confirmingOrder.value.id)
    confirmVisible.value = false
    ElMessage.success('已确认收货')
    loadData()
  } catch (e) {}
  confirmLoading.value = false
}

function handleEvaluate(row) {
  evaluateItems.value = (row.items || []).map(item => ({
    orderId: row.id,
    goodsId: item.goodsId,
    merchantId: row.merchantId,
    goodsName: item.goodsName,
    goodsImage: item.goodsImage,
    goodsPrice: item.goodsPrice,
    goodsNum: item.goodsNum,
    score: 5,
    content: ''
  }))
  evaluateVisible.value = true
}

async function submitEvaluate() {
  for (const item of evaluateItems.value) {
    if (!item.content) return ElMessage.warning(`请输入「${item.goodsName}」的评价内容`)
  }
  const payload = evaluateItems.value.map(({ orderId, goodsId, merchantId, score, content }) => ({
    orderId, goodsId, merchantId, score, content
  }))
  await addEvaluate(payload)
  ElMessage.success('评价成功')
  evaluateVisible.value = false
  loadData()
}

const afterSaleOrderStatus = ref(null)
function handleAfterSale(row) {
  afterSaleForm.value = { orderId: row.id, orderNo: row.orderNo, merchantId: row.merchantId, reason: '' }
  afterSaleOrderStatus.value = row.orderStatus
  afterSaleType.value = 'refund'
  afterSaleVisible.value = true
}

async function submitAfterSale() {
  if (!afterSaleForm.value.reason) return ElMessage.warning('请描述您的问题')
  const typeMap = { refund: '仅退款', return: '退货退款', exchange: '换货' }
  const typeValueMap = { refund: 1, return: 2, exchange: 3 }
  afterSaleForm.value.afterSaleType = typeValueMap[afterSaleType.value]
  afterSaleForm.value.reason = `【${typeMap[afterSaleType.value]}】${afterSaleForm.value.reason}`
  await applyAfterSale(afterSaleForm.value)
  ElMessage.success('售后申请已提交')
  afterSaleVisible.value = false
  loadData()
}

const resultVisible = ref(false)
const resultInfo = ref({})
async function viewAfterSaleResult(row) {
  try {
    const res = await getAfterSaleByOrder(row.id)
    resultInfo.value = res.data || {}
    resultVisible.value = true
  } catch (e) {
    ElMessage.error('获取售后信息失败')
  }
}
</script>

<style scoped>
.page-card {
  background: #fff; border-radius: 24px; padding: 32px;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.06); border: 3px solid #FFF0F3;
}
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-title { display: flex; align-items: center; gap: 10px; font-size: 20px; font-weight: 800; color: #2F3542; }
.page-title .dot { width: 8px; height: 24px; background: linear-gradient(180deg, #FF9A44, #FC6076); border-radius: 4px; }

.price-text { color: #FF4757; font-weight: 800; font-size: 16px; }
.time-text { color: #747D8C; font-weight: 500; }

:deep(.dp-table .el-table__header th) { background: #FFF0F3 !important; color: #FC6076; font-weight: 800; }
:deep(.dp-table .el-table__row:hover > td) { background: #FFF9F2 !important; }

.status-tag { font-weight: 800; border: none !important; padding: 0 12px; }
.status-0 { background: #FFF0F3; color: #FC6076; }
.status-1 { background: #E1F5FE; color: #4FACFE; }
.status-2 { background: #FFF9E6; color: #FDA085; }
.status-3 { background: #E8F8F5; color: #20BF55; }
.status-4 { background: #FFF0E0; color: #FF9A44; }
.status-5 { background: #F1F2F6; color: #A4B0BE; }
.status-6 { background: #E8F8F5; color: #11998E; }
.status-7 { background: #E1F5FE; color: #4FACFE; }
.status-8 { background: #FFF0F3; color: #FF4757; }

.action-btn { border-radius: 10px; font-weight: 700; padding: 6px 14px; }
.pay-btn { background: linear-gradient(135deg, #4FACFE, #00F2FE) !important; border: none; }
.cancel-order-btn { background: #F1F2F6 !important; border: none; color: #747D8C; }
.confirm-btn { background: linear-gradient(135deg, #38EF7D, #11998E) !important; border: none; }
.eval-btn { background: linear-gradient(135deg, #F6D365, #FDA085) !important; border: none; color: #fff !important; }
.after-btn { background: linear-gradient(135deg, #FF9A44, #FC6076) !important; border: none; }

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 24px; }
:deep(.el-pagination .el-pager li.is-active) { background: #FC6076; color: #fff; border-radius: 8px; }

.dopamine-select { width: 160px; }
:deep(.dopamine-select .el-input__wrapper) { border-radius: 12px; box-shadow: 0 0 0 2px #FFE0E6 inset; }
:deep(.dopamine-select .el-input__wrapper.is-focus),
:deep(.dopamine-select .el-input__wrapper:hover) { box-shadow: 0 0 0 2px #FC6076 inset; }

/* ===== 共用弹窗样式 ===== */
:deep(.pay-dialog .el-dialog),
:deep(.success-dialog .el-dialog),
:deep(.confirm-dialog .el-dialog),
:deep(.eval-dialog .el-dialog),
:deep(.after-dialog .el-dialog) { border-radius: 24px; overflow: hidden; }

:deep(.pay-dialog .el-dialog__header),
:deep(.eval-dialog .el-dialog__header),
:deep(.after-dialog .el-dialog__header) { padding: 0; margin: 0; }

:deep(.success-dialog .el-dialog__header),
:deep(.confirm-dialog .el-dialog__header) { display: none; }

:deep(.pay-dialog .el-dialog__body),
:deep(.success-dialog .el-dialog__body),
:deep(.confirm-dialog .el-dialog__body) { padding: 0; }

:deep(.pay-dialog .el-dialog__footer),
:deep(.confirm-dialog .el-dialog__footer),
:deep(.eval-dialog .el-dialog__footer),
:deep(.after-dialog .el-dialog__footer) { padding: 0; }

.dialog-cancel { border-radius: 14px !important; font-weight: 700; border: 2px solid #FFE0E6 !important; padding: 0 24px; height: 44px; }
.dialog-submit {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800; padding: 0 28px !important; height: 44px;
}

/* ===== 支付弹窗 ===== */
.pay-header {
  background: linear-gradient(135deg, #4FACFE, #00F2FE);
  padding: 28px 32px; display: flex; align-items: center; gap: 16px;
}
.pay-header-icon { font-size: 36px; }
.pay-header h3 { color: #fff; font-size: 22px; font-weight: 800; margin: 0; }
.pay-body { padding: 24px 32px; }
.pay-order-info { background: #F8F9FA; border-radius: 16px; padding: 20px; margin-bottom: 24px; }
.pay-info-row { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 14px; }
.pay-info-row .label { color: #A4B0BE; font-weight: 600; }
.pay-info-row .val { color: #2F3542; font-weight: 700; }
.pay-info-row.total { border-top: 2px dashed #FFE0E6; padding-top: 12px; margin-bottom: 0; margin-top: 4px; }
.pay-info-row .val.price { color: #FF4757; font-size: 24px; font-weight: 800; }

.pay-method-title { font-size: 15px; font-weight: 800; color: #2F3542; margin-bottom: 14px; }
.pay-methods { display: flex; flex-direction: column; gap: 10px; }
.pay-method {
  display: flex; align-items: center; gap: 14px; padding: 16px 20px;
  border-radius: 16px; border: 3px solid #F1F2F6; cursor: pointer;
  transition: all 0.3s;
}
.pay-method:hover { border-color: #4FACFE; }
.pay-method.active { border-color: #4FACFE; background: #E1F5FE; }
.pm-icon { font-size: 24px; }
.pm-name { flex: 1; font-weight: 700; color: #2F3542; font-size: 15px; }
.pm-check { font-size: 18px; color: #4FACFE; font-weight: 800; }

.pay-footer {
  display: flex; justify-content: flex-end; gap: 16px;
  padding: 20px 32px; border-top: 2px solid #F1F2F6;
}
.dialog-pay-btn {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800;
  padding: 0 32px !important; height: 44px; font-size: 16px;
}
.dialog-pay-btn:hover { box-shadow: 0 6px 16px rgba(79, 172, 254, 0.4); }

/* ===== 支付成功弹窗 ===== */
.success-body { text-align: center; padding: 48px 32px 40px; }
.success-icon { font-size: 64px; margin-bottom: 16px; }
.success-body h3 { font-size: 24px; font-weight: 800; color: #2F3542; margin: 0 0 8px; }
.success-body p { font-size: 14px; color: #747D8C; margin: 0 0 32px; }
.btn-ok {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800;
  padding: 0 40px !important; height: 44px;
}

/* ===== 确认收货弹窗 ===== */
.confirm-body { text-align: center; padding: 40px 32px 20px; }
.confirm-icon { font-size: 56px; margin-bottom: 12px; }
.confirm-body h3 { font-size: 22px; font-weight: 800; color: #2F3542; margin: 0 0 10px; }
.confirm-body p { font-size: 14px; color: #747D8C; line-height: 1.7; margin: 0 0 20px; }
.confirm-order {
  display: flex; justify-content: space-between; align-items: center;
  background: #FFF9F2; border-radius: 12px; padding: 12px 20px;
  font-size: 13px; color: #747D8C; font-weight: 600;
}
.confirm-amount { color: #FF4757; font-size: 18px; font-weight: 800; }
.confirm-footer {
  display: flex; justify-content: center; gap: 16px;
  padding: 20px 32px;
}
.dialog-confirm-btn {
  background: linear-gradient(135deg, #38EF7D, #11998E) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800;
  padding: 0 32px !important; height: 44px;
}

/* ===== 评价弹窗 ===== */
.eval-header {
  background: linear-gradient(135deg, #F6D365, #FDA085);
  padding: 24px 32px; display: flex; align-items: center; gap: 12px;
}
.eval-header-icon { font-size: 32px; }
.eval-header h3 { color: #fff; font-size: 20px; font-weight: 800; margin: 0; }
.eval-body { padding: 24px 28px; max-height: 60vh; overflow-y: auto; }
.eval-item-card {
  background: #FFFBF7; border-radius: 16px; padding: 20px;
  margin-bottom: 16px; border: 2px solid #FFE8D6;
  transition: box-shadow 0.3s;
}
.eval-item-card:hover { box-shadow: 0 4px 16px rgba(253, 160, 133, 0.15); }
.eval-item-card:last-child { margin-bottom: 0; }
.eval-goods-info {
  display: flex; align-items: center; gap: 14px;
  margin-bottom: 16px; padding-bottom: 14px; border-bottom: 2px dashed #FFE0E6;
}
.eval-goods-img { width: 60px; height: 60px; border-radius: 12px; flex-shrink: 0; border: 2px solid #FFE8D6; }
.eval-goods-meta { flex: 1; min-width: 0; }
.eval-goods-name { font-size: 15px; font-weight: 700; color: #2F3542; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.eval-goods-price { font-size: 13px; color: #FF4757; font-weight: 600; margin-top: 4px; }
.eval-section { margin-bottom: 14px; }
.eval-section:last-child { margin-bottom: 0; }
.eval-label { font-size: 14px; font-weight: 800; color: #2F3542; margin-bottom: 10px; padding-left: 10px; border-left: 4px solid #FDA085; }
.eval-stars { padding: 4px 0; }
:deep(.dopamine-rate .el-rate__icon.is-active) { color: #F6D365; }
:deep(.dopamine-rate .el-rate__text) { color: #FDA085; font-weight: 700; }
:deep(.dopamine-textarea .el-textarea__inner) {
  border-radius: 14px; box-shadow: 0 0 0 2px #FFE0E6 inset; padding: 14px 16px;
}
:deep(.dopamine-textarea .el-textarea__inner:focus) { box-shadow: 0 0 0 2px #FC6076 inset; }
.eval-footer { display: flex; justify-content: flex-end; gap: 16px; padding: 20px 32px; border-top: 2px solid #FFF0F3; }

/* ===== 售后弹窗 ===== */
.after-header {
  background: linear-gradient(135deg, #FF9A44, #FC6076);
  padding: 24px 32px; display: flex; align-items: center; gap: 12px;
}
.after-header-icon { font-size: 32px; }
.after-header h3 { color: #fff; font-size: 20px; font-weight: 800; margin: 0; }
.after-body { padding: 28px 32px; }
.after-order-info {
  display: flex; justify-content: space-between; background: #FFF9F2;
  border-radius: 12px; padding: 12px 20px; margin-bottom: 24px;
  font-size: 13px;
}
.after-order-info .label { color: #A4B0BE; font-weight: 600; }
.after-order-info .val { color: #2F3542; font-weight: 700; }
.after-section { margin-bottom: 24px; }
.after-label { font-size: 15px; font-weight: 800; color: #2F3542; margin-bottom: 12px; padding-left: 10px; border-left: 4px solid #FC6076; }
.after-types { display: flex; gap: 12px; }
.after-type {
  flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8px;
  padding: 16px 10px; border-radius: 16px; border: 3px solid #FFF0F3;
  cursor: pointer; transition: all 0.3s; font-size: 13px; font-weight: 700; color: #57606F;
}
.after-type:hover { border-color: #FF9A44; }
.after-type.active { border-color: #FC6076; background: #FFF0F3; color: #FC6076; }
.at-icon { font-size: 28px; }
.after-footer { display: flex; justify-content: flex-end; gap: 16px; padding: 20px 32px; border-top: 2px solid #FFF0F3; }

/* ===== 查看结果按钮 ===== */
.reason-btn { background: #F1F2F6 !important; border: none; color: #57606F !important; border-radius: 10px; font-weight: 700; }
.reason-btn:hover { background: #FFE0E6 !important; color: #FC6076 !important; }

/* ===== 售后结果弹窗 ===== */
:deep(.result-dialog .el-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.result-dialog .el-dialog__header) { padding: 0; margin: 0; }
:deep(.result-dialog .el-dialog__footer) { padding: 0; }

.result-header {
  padding: 24px 32px; display: flex; align-items: center; gap: 12px;
}
.result-header.rejected { background: linear-gradient(135deg, #FF6B6B, #FF4757); }
.result-header.approved { background: linear-gradient(135deg, #38EF7D, #11998E); }
.result-header-icon { font-size: 32px; }
.result-header h3 { color: #fff; font-size: 20px; font-weight: 800; margin: 0; }

.result-body { padding: 28px 32px; }
.result-row {
  display: flex; justify-content: space-between; align-items: flex-start;
  padding: 14px 0; border-bottom: 2px dashed #F1F2F6;
}
.result-row:last-child { border-bottom: none; }
.result-label { color: #A4B0BE; font-weight: 700; font-size: 14px; flex-shrink: 0; min-width: 80px; }
.result-val { color: #2F3542; font-weight: 600; font-size: 14px; text-align: right; word-break: break-all; }
.result-row.highlight .result-val { color: #FF4757; font-weight: 800; font-size: 15px; }

.result-footer { display: flex; justify-content: center; padding: 20px 32px; border-top: 2px solid #FFF0F3; }
</style>
