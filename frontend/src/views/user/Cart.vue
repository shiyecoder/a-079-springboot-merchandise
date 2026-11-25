<template>
  <div class="page-card">
    <div class="page-title"><span class="dot"></span>我的购物车</div>
    <el-table :data="cartList" v-loading="loading" class="dp-table"
              ref="tableRef" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" />
      <el-table-column label="商品" min-width="260">
        <template #default="{ row }">
          <div class="goods-cell">
            <el-image :src="row.goods?.image" fit="cover" class="goods-thumb" />
            <span class="goods-name">{{ row.goods?.goodsName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="单价" min-width="100">
        <template #default="{ row }">
          <span class="price-text">¥{{ row.goods?.price }}</span>
        </template>
      </el-table-column>
      <el-table-column label="数量" min-width="150">
        <template #default="{ row }">
          <el-input-number v-model="row.num" :min="1" :max="99" size="small" class="dopamine-number" @change="handleUpdate(row)" />
        </template>
      </el-table-column>
      <el-table-column label="小计" min-width="120">
        <template #default="{ row }">
          <span class="subtotal">¥{{ (row.goods?.price * row.num).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button type="danger" class="del-btn" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && cartList.length === 0" description="购物车为空" />
    <div class="cart-footer" v-if="cartList.length > 0">
      <div class="footer-left">
        <el-checkbox v-model="isAllSelected" @change="handleSelectAll">全选</el-checkbox>
        <el-button link class="batch-del" :disabled="selectedItems.length === 0" @click="handleBatchDelete">
          删除选中（{{ selectedItems.length }}）
        </el-button>
      </div>
      <div class="footer-right">
        <div class="total-info">
          <span class="total-label">已选 <em>{{ selectedItems.length }}</em> 件，合计：</span>
          <span class="total-price">¥{{ selectedAmount }}</span>
        </div>
        <el-button type="primary" size="large" class="checkout-btn" :disabled="selectedItems.length === 0" @click="handleCheckout">
          去结算（{{ selectedItems.length }}）
        </el-button>
      </div>
    </div>

    <!-- 确认订单弹窗 -->
    <el-dialog v-model="checkoutVisible" title="" width="680px" :show-close="false" class="checkout-dialog">
      <template #header>
        <div class="dialog-header">
          <div class="dialog-step">
            <div class="step active">
              <span class="step-num">1</span>
              <span class="step-text">确认商品</span>
            </div>
            <div class="step-line"></div>
            <div class="step active">
              <span class="step-num">2</span>
              <span class="step-text">选择地址</span>
            </div>
            <div class="step-line"></div>
            <div class="step">
              <span class="step-num">3</span>
              <span class="step-text">提交订单</span>
            </div>
          </div>
        </div>
      </template>
      <div class="checkout-body">
        <div class="checkout-section">
          <div class="section-label">商品清单</div>
          <div class="order-items">
            <div class="order-item" v-for="item in selectedItems" :key="item.id">
              <el-image :src="item.goods?.image" fit="cover" class="item-img" />
              <div class="item-info">
                <span class="item-name">{{ item.goods?.goodsName }}</span>
                <span class="item-qty">x{{ item.num }}</span>
              </div>
              <span class="item-price">¥{{ (item.goods?.price * item.num).toFixed(2) }}</span>
            </div>
          </div>
        </div>
        <div class="checkout-section">
          <div class="section-label">收货地址</div>
          <el-radio-group v-model="selectedAddress" v-if="addresses.length > 0" class="address-list">
            <el-radio v-for="addr in addresses" :key="addr.id" :label="addr.id" class="address-item">
              <div class="addr-info">
                <span class="addr-name">{{ addr.receiver }}</span>
                <span class="addr-phone">{{ addr.phone }}</span>
                <el-tag v-if="addr.isDefault === 1" size="small" class="default-tag">默认</el-tag>
              </div>
              <div class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.area }}{{ addr.detailAddress }}</div>
            </el-radio>
          </el-radio-group>
          <el-empty v-else description="请先添加收货地址" :image-size="60" />
        </div>
        <div class="checkout-section">
          <div class="section-label">订单备注</div>
          <el-input v-model="orderRemark" type="textarea" :rows="2" placeholder="选填：对本次订单的特殊说明" class="remark-input" />
        </div>
        <div class="checkout-summary">
          <div class="summary-row">
            <span>商品件数</span><span>{{ selectedItems.length }} 件</span>
          </div>
          <div class="summary-row">
            <span>运费</span><span class="free-ship">免运费</span>
          </div>
          <div class="summary-total">
            <span>应付总额</span><span class="final-price">¥{{ selectedAmount }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="checkout-footer">
          <el-button @click="checkoutVisible = false" class="cancel-btn">返回购物车</el-button>
          <el-button type="primary" :disabled="!selectedAddress" :loading="submitting" class="submit-order-btn" @click="submitOrder">
            提交订单 · ¥{{ selectedAmount }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 下单成功弹窗 -->
    <el-dialog v-model="successVisible" width="400px" :show-close="false" :close-on-click-modal="false" class="success-dialog">
      <div class="success-body">
        <div class="success-icon">🎉</div>
        <h3>下单成功</h3>
        <p>您的订单已提交，请尽快完成付款</p>
        <div class="success-actions">
          <el-button class="btn-back" @click="successVisible = false; router.push('/user/home')">继续逛逛</el-button>
          <el-button type="primary" class="btn-go-order" @click="successVisible = false; router.push('/user/orders')">查看订单</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartList, updateCart, deleteCart, getAddressList, createOrder } from '../../api'

const router = useRouter()
const cartList = ref([])
const loading = ref(false)
const checkoutVisible = ref(false)
const successVisible = ref(false)
const submitting = ref(false)
const addresses = ref([])
const selectedAddress = ref(null)
const orderRemark = ref('')
const tableRef = ref(null)
const selectedItems = ref([])

const isAllSelected = computed({
  get: () => cartList.value.length > 0 && selectedItems.value.length === cartList.value.length,
  set: () => {}
})

const selectedAmount = computed(() => {
  return selectedItems.value.reduce((sum, item) => sum + (item.goods?.price || 0) * item.num, 0).toFixed(2)
})

function handleSelectionChange(rows) {
  selectedItems.value = rows
}

function handleSelectAll(val) {
  if (val) {
    cartList.value.forEach(row => tableRef.value?.toggleRowSelection(row, true))
  } else {
    tableRef.value?.clearSelection()
  }
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getCartList()
    cartList.value = res.data?.records || res.data || []
  } catch (e) {}
  loading.value = false
}

async function handleUpdate(row) {
  await updateCart(row.id, { num: row.num })
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定从购物车移除这件商品吗？', '移除商品', {
    confirmButtonText: '确定移除',
    cancelButtonText: '再想想',
    type: 'warning'
  })
  await deleteCart(row.id)
  ElMessage.success('已移除')
  loadData()
}

async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定移除选中的 ${selectedItems.value.length} 件商品吗？`, '批量移除', {
    confirmButtonText: '确定移除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  for (const item of selectedItems.value) {
    await deleteCart(item.id)
  }
  ElMessage.success('已移除选中商品')
  loadData()
}

async function handleCheckout() {
  if (selectedItems.value.length === 0) {
    return ElMessage.warning('请先勾选要结算的商品')
  }
  try {
    const res = await getAddressList()
    addresses.value = res.data || []
    const defaultAddr = addresses.value.find(a => a.isDefault === 1)
    selectedAddress.value = defaultAddr ? defaultAddr.id : (addresses.value[0]?.id || null)
    orderRemark.value = ''
    checkoutVisible.value = true
  } catch (e) {}
}

async function submitOrder() {
  const addr = addresses.value.find(a => a.id === selectedAddress.value)
  if (!addr) return ElMessage.warning('请选择收货地址')
  submitting.value = true
  const items = selectedItems.value.map(item => ({
    goodsId: item.goodsId,
    num: item.num
  }))
  try {
    await createOrder({
      addressId: addr.id,
      receiverAddress: `${addr.province}${addr.city}${addr.area}${addr.detailAddress}`,
      receiver: addr.receiver,
      receiverPhone: addr.phone,
      remark: orderRemark.value,
      items
    })
    checkoutVisible.value = false
    successVisible.value = true
    loadData()
  } catch (e) {}
  submitting.value = false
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
  display: flex; align-items: center; gap: 10px;
  font-size: 20px; font-weight: 800; color: #2F3542; margin-bottom: 24px;
}
.page-title .dot { width: 8px; height: 24px; background: linear-gradient(180deg, #FF9A44, #FC6076); border-radius: 4px; }

.goods-cell { display: flex; align-items: center; gap: 16px; }
.goods-thumb { width: 64px; height: 64px; border-radius: 12px; flex-shrink: 0; border: 2px solid #FFE0E6; }
.goods-name { font-size: 15px; color: #2F3542; font-weight: 700; }
.price-text { color: #57606F; font-size: 15px; font-weight: 600; }
.subtotal { color: #FF4757; font-weight: 800; font-size: 18px; }
.del-btn { color: #FF4757 !important; font-weight: 700; }

:deep(.dp-table .el-table__header th) { background: #FFF0F3 !important; color: #FC6076; font-weight: 800; }
:deep(.dp-table .el-table__row:hover > td) { background: #FFF9F2 !important; }
:deep(.dopamine-number) { --el-color-primary: #FC6076; }

/* 勾选框多巴胺风格 */
:deep(.dp-table .el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #FC6076;
  border-color: #FC6076;
}
:deep(.dp-table .el-checkbox__input.is-indeterminate .el-checkbox__inner) {
  background-color: #FC6076;
  border-color: #FC6076;
}
:deep(.dp-table .el-checkbox__inner:hover) {
  border-color: #FC6076;
}

.cart-footer {
  display: flex; justify-content: space-between; align-items: center;
  margin-top: 32px; padding-top: 24px; border-top: 3px dashed #FFE0E6;
}
.footer-left {
  display: flex; align-items: center; gap: 16px;
}
:deep(.footer-left .el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #FC6076;
  border-color: #FC6076;
}
:deep(.footer-left .el-checkbox__inner:hover) {
  border-color: #FC6076;
}
:deep(.footer-left .el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #FC6076;
}
:deep(.footer-left .el-checkbox__label) {
  font-weight: 700;
  font-size: 14px;
}
.batch-del {
  color: #A4B0BE !important;
  font-weight: 600 !important;
  font-size: 13px !important;
}
.batch-del:hover:not(:disabled) { color: #FF4757 !important; }

.footer-right {
  display: flex; align-items: center; gap: 24px;
}
.total-label { font-size: 15px; color: #747D8C; font-weight: 600; }
.total-label em { font-style: normal; color: #FC6076; font-weight: 800; font-size: 18px; }
.total-price { color: #FF4757; font-size: 32px; font-weight: 800; margin-left: 8px; }
.checkout-btn {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important; border-radius: 16px !important; font-weight: 800;
  padding: 0 36px !important; height: 54px; font-size: 18px;
}
.checkout-btn:hover:not(:disabled) { box-shadow: 0 6px 20px rgba(79, 172, 254, 0.4); transform: translateY(-2px); }
.checkout-btn:disabled { opacity: 0.5; cursor: not-allowed; }

/* === 确认订单弹窗 === */
:deep(.checkout-dialog .el-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.checkout-dialog .el-dialog__header) { padding: 0; margin: 0; }
:deep(.checkout-dialog .el-dialog__body) { padding: 0; }
:deep(.checkout-dialog .el-dialog__footer) { padding: 0; }

.dialog-header {
  background: linear-gradient(135deg, #FF9A44, #FC6076);
  padding: 28px 32px;
}
.dialog-step { display: flex; align-items: center; justify-content: center; gap: 0; }
.step { display: flex; align-items: center; gap: 8px; }
.step-num {
  width: 28px; height: 28px; border-radius: 50%; background: rgba(255,255,255,0.3);
  color: rgba(255,255,255,0.7); display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 800;
}
.step.active .step-num { background: #fff; color: #FC6076; }
.step-text { color: rgba(255,255,255,0.7); font-size: 14px; font-weight: 600; }
.step.active .step-text { color: #fff; font-weight: 800; }
.step-line { width: 48px; height: 3px; background: rgba(255,255,255,0.3); margin: 0 12px; border-radius: 2px; }

.checkout-body { padding: 24px 32px; max-height: 60vh; overflow-y: auto; }
.checkout-section { margin-bottom: 24px; }
.section-label {
  font-size: 15px; font-weight: 800; color: #2F3542; margin-bottom: 12px;
  padding-left: 10px; border-left: 4px solid #FC6076;
}

.order-items { display: flex; flex-direction: column; gap: 10px; }
.order-item {
  display: flex; align-items: center; gap: 14px; padding: 12px 16px;
  background: #FFF9F2; border-radius: 14px;
}
.item-img { width: 48px; height: 48px; border-radius: 10px; flex-shrink: 0; border: 2px solid #FFE0E6; }
.item-info { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.item-name { font-size: 14px; color: #2F3542; font-weight: 700; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-qty { font-size: 12px; color: #A4B0BE; font-weight: 600; }
.item-price { font-size: 15px; color: #FF4757; font-weight: 800; white-space: nowrap; }

.address-list { display: flex; flex-direction: column; gap: 10px; width: 100%; }
.address-item {
  display: flex !important; flex-direction: column; padding: 14px 18px;
  border-radius: 14px; border: 2px solid #FFF0F3; margin-right: 0 !important;
  transition: all 0.3s; height: auto !important;
}
.address-item:hover { border-color: #FF9A44; }
:deep(.address-item.is-checked) { border-color: #FC6076; background: #FFF0F3; }
.addr-info { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
.addr-name { font-weight: 800; color: #2F3542; }
.addr-phone { color: #747D8C; font-size: 13px; }
.default-tag { background: #FFE0E6 !important; color: #FC6076 !important; border: none !important; font-weight: bold; }
.addr-detail { font-size: 13px; color: #57606F; padding-left: 24px; }

:deep(.remark-input .el-textarea__inner) {
  border-radius: 14px; box-shadow: 0 0 0 2px #FFE0E6 inset; padding: 12px 16px; font-size: 14px;
}
:deep(.remark-input .el-textarea__inner:focus) { box-shadow: 0 0 0 2px #FC6076 inset; }

.checkout-summary {
  background: #FFF9F2; border-radius: 16px; padding: 20px 24px;
  display: flex; flex-direction: column; gap: 10px;
}
.summary-row { display: flex; justify-content: space-between; font-size: 14px; color: #747D8C; font-weight: 600; }
.free-ship { color: #20BF55; font-weight: 800; }
.summary-total {
  display: flex; justify-content: space-between; font-size: 16px; font-weight: 800;
  color: #2F3542; padding-top: 12px; border-top: 2px dashed #FFE0E6;
}
.final-price { color: #FF4757; font-size: 24px; }

.checkout-footer {
  display: flex; justify-content: flex-end; gap: 16px;
  padding: 20px 32px; background: #fff; border-top: 2px solid #FFF0F3;
}
.cancel-btn { border-radius: 14px !important; font-weight: 700; border: 2px solid #FFE0E6 !important; padding: 0 24px; height: 44px; }
.submit-order-btn {
  background: linear-gradient(135deg, #FF9A44, #FC6076) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800;
  padding: 0 32px !important; height: 44px; font-size: 16px; letter-spacing: 1px;
}
.submit-order-btn:hover { box-shadow: 0 6px 20px rgba(252, 96, 118, 0.4); transform: translateY(-1px); }

/* === 下单成功弹窗 === */
:deep(.success-dialog .el-dialog) { border-radius: 24px; }
:deep(.success-dialog .el-dialog__header) { display: none; }
:deep(.success-dialog .el-dialog__body) { padding: 0; }
.success-body { text-align: center; padding: 48px 32px 36px; }
.success-icon { font-size: 64px; margin-bottom: 16px; }
.success-body h3 { font-size: 24px; font-weight: 800; color: #2F3542; margin: 0 0 8px; }
.success-body p { font-size: 14px; color: #747D8C; margin: 0 0 32px; }
.success-actions { display: flex; gap: 16px; justify-content: center; }
.btn-back {
  border-radius: 14px !important; font-weight: 700; border: 2px solid #FFE0E6 !important;
  padding: 0 28px !important; height: 44px;
}
.btn-go-order {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800;
  padding: 0 28px !important; height: 44px;
}
</style>
