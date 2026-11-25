<template>
  <div class="goods-detail" v-loading="loading">
    <div class="detail-card" v-if="goods">
      <div class="detail-main">
        <div class="detail-img">
          <el-image :src="goods.image" fit="contain" class="main-image" :preview-src-list="imageList" />
          <div class="image-list" v-if="imageList.length > 1">
            <el-image v-for="(img, idx) in imageList" :key="idx" :src="img" fit="cover" class="thumb-img" />
          </div>
        </div>
        <div class="detail-info">
          <h2 class="goods-title">{{ goods.goodsName }}</h2>
          <div class="price-box">
            <span class="price-label">多巴胺特惠</span>
            <span class="price-value">¥<em>{{ goods.price }}</em></span>
          </div>
          <div class="info-grid">
            <div class="info-item"><span class="label">📦 库存</span><span class="val">{{ goods.stock }} 件</span></div>
            <div class="info-item"><span class="label">🔥 销量</span><span class="val">{{ goods.sales || 0 }} 件</span></div>
            <div class="info-item"><span class="label">🏷️ 分类</span><span class="val">{{ goods.categoryName || '-' }}</span></div>
            <div class="info-item"><span class="label">🏪 商家</span><span class="val">{{ goods.shopName || '-' }}</span></div>
          </div>
          <div class="action-row">
            <el-input-number v-model="quantity" :min="1" :max="goods.stock" size="large" class="dopamine-number" />
            <el-button type="primary" size="large" icon="ShoppingCart" class="btn-cart" @click="handleAddCart">加入购物车</el-button>
            <el-button type="danger" size="large" class="btn-buy" @click="handleBuyNow">立即购买</el-button>
            <el-button :class="['btn-collect', { collected: isCollected }]" size="large" icon="Star" @click="handleCollect">
              {{ isCollected ? '已收藏' : '加入收藏' }}
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="section-card" v-if="goods">
      <div class="section-title"><span class="dot"></span>商品详情</div>
      <div class="detail-desc" v-html="goods.intro"></div>
    </div>

    <div class="section-card">
      <div class="section-title"><span class="dot"></span>商品评价（{{ evaluateTotal }}条）</div>
      <div class="evaluate-list">
        <div class="evaluate-item" v-for="ev in evaluates" :key="ev.id">
          <div class="ev-header">
            <el-avatar :size="40" :src="ev.avatar" icon="UserFilled" class="ev-avatar" />
            <div class="ev-meta">
              <span class="ev-name">{{ ev.nickname || '匿名用户' }}</span>
              <el-rate v-model="ev.score" disabled size="small" class="dopamine-rate" />
            </div>
            <span class="ev-time">{{ $formatTime(ev.createTime) }}</span>
          </div>
          <p class="ev-content">{{ ev.content }}</p>
        </div>
        <el-empty v-if="evaluates.length === 0" description="暂无评价" />
      </div>
      <div class="pagination-wrap" v-if="evaluateTotal > 5">
        <el-pagination v-model:current-page="evPage" :page-size="5" :total="evaluateTotal"
          layout="prev, pager, next" @change="loadEvaluates" />
      </div>
    </div>
    <!-- 立即购买弹窗 -->
    <el-dialog v-model="buyVisible" title="" width="600px" :show-close="false" class="buy-dialog">
      <template #header>
        <div class="buy-header">
          <span class="buy-header-icon">🛒</span>
          <h3>确认订单</h3>
        </div>
      </template>
      <div class="buy-body">
        <div class="buy-section">
          <div class="buy-label">商品信息</div>
          <div class="buy-goods-card" v-if="goods">
            <el-image :src="goods.image" fit="cover" class="buy-goods-img" />
            <div class="buy-goods-meta">
              <div class="buy-goods-name">{{ goods.goodsName }}</div>
              <div class="buy-goods-price">¥{{ goods.price }} × {{ quantity }}</div>
            </div>
            <div class="buy-goods-subtotal">¥{{ (goods.price * quantity).toFixed(2) }}</div>
          </div>
        </div>
        <div class="buy-section">
          <div class="buy-label">收货地址</div>
          <el-radio-group v-model="selectedAddress" v-if="addresses.length > 0" class="buy-address-list">
            <el-radio v-for="addr in addresses" :key="addr.id" :label="addr.id" class="buy-address-item">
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
        <div class="buy-section">
          <div class="buy-label">订单备注</div>
          <el-input v-model="orderRemark" type="textarea" :rows="2" placeholder="选填：对本次订单的特殊说明" class="buy-remark" />
        </div>
        <div class="buy-summary">
          <div class="summary-row"><span>商品件数</span><span>{{ quantity }} 件</span></div>
          <div class="summary-row"><span>运费</span><span class="free-ship">免运费</span></div>
          <div class="summary-total"><span>应付总额</span><span class="final-price">¥{{ goods ? (goods.price * quantity).toFixed(2) : '0.00' }}</span></div>
        </div>
      </div>
      <template #footer>
        <div class="buy-footer">
          <el-button @click="buyVisible = false" class="buy-cancel">取消</el-button>
          <el-button type="primary" :disabled="!selectedAddress" :loading="submitting" class="buy-submit" @click="submitBuyNow">
            提交订单 · ¥{{ goods ? (goods.price * quantity).toFixed(2) : '0.00' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 下单成功弹窗 -->
    <el-dialog v-model="successVisible" width="400px" :show-close="false" class="success-dialog">
      <div class="success-body">
        <div class="success-icon">🎉</div>
        <h3>下单成功！</h3>
        <p>订单已生成，请尽快完成付款</p>
        <el-button type="primary" class="btn-ok" @click="goOrders">查看订单</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGoodsDetail, addToCart, toggleCollect, checkCollect, getEvaluateList, getAddressList, createOrder } from '../../api'

const route = useRoute()
const router = useRouter()
const goods = ref(null)
const loading = ref(true)
const quantity = ref(1)
const isCollected = ref(false)
const evaluates = ref([])
const evaluateTotal = ref(0)
const evPage = ref(1)

const buyVisible = ref(false)
const successVisible = ref(false)
const submitting = ref(false)
const addresses = ref([])
const selectedAddress = ref(null)
const orderRemark = ref('')

const imageList = computed(() => {
  if (!goods.value) return []
  const imgs = [goods.value.image]
  if (goods.value.images) {
    goods.value.images.split(',').forEach(img => { if (img) imgs.push(img) })
  }
  return imgs
})

onMounted(async () => {
  const id = route.params.id
  try {
    const res = await getGoodsDetail(id)
    goods.value = res.data
  } catch (e) {}
  try {
    const res = await checkCollect(id)
    isCollected.value = res.data
  } catch (e) {}
  loadEvaluates()
  loading.value = false
})

async function loadEvaluates() {
  try {
    const res = await getEvaluateList(route.params.id, { page: evPage.value, size: 5 })
    evaluates.value = res.data.records
    evaluateTotal.value = Number(res.data.total)
  } catch (e) {}
}

async function handleAddCart() {
  await addToCart({ goodsId: goods.value.id, num: quantity.value })
  ElMessage.success('已加入购物车')
}

async function handleCollect() {
  await toggleCollect({ goodsId: goods.value.id })
  isCollected.value = !isCollected.value
  ElMessage.success(isCollected.value ? '收藏成功' : '已取消收藏')
}

async function handleBuyNow() {
  try {
    const res = await getAddressList()
    addresses.value = res.data || []
    const def = addresses.value.find(a => a.isDefault === 1)
    selectedAddress.value = def ? def.id : (addresses.value.length > 0 ? addresses.value[0].id : null)
  } catch (e) { addresses.value = [] }
  orderRemark.value = ''
  buyVisible.value = true
}

async function submitBuyNow() {
  const addr = addresses.value.find(a => a.id === selectedAddress.value)
  if (!addr) return ElMessage.warning('请选择收货地址')
  submitting.value = true
  try {
    await createOrder({
      addressId: addr.id,
      receiverAddress: `${addr.province}${addr.city}${addr.area}${addr.detailAddress}`,
      receiver: addr.receiver,
      receiverPhone: addr.phone,
      remark: orderRemark.value,
      items: [{ goodsId: goods.value.id, num: quantity.value }]
    })
    buyVisible.value = false
    successVisible.value = true
  } catch (e) {}
  submitting.value = false
}

function goOrders() {
  successVisible.value = false
  router.push('/user/orders')
}
</script>

<style scoped>
.goods-detail { display: flex; flex-direction: column; gap: 24px; }

.detail-card, .section-card {
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.06);
  border: 3px solid #FFF0F3;
}

.detail-main { display: flex; gap: 48px; }

.detail-img { flex-shrink: 0; }
.main-image { width: 420px; height: 420px; border-radius: 20px; border: 3px solid #FFF0F3; box-shadow: 0 4px 16px rgba(0,0,0,0.05); }
.image-list { display: flex; gap: 12px; margin-top: 16px; }
.thumb-img { width: 72px; height: 72px; border-radius: 12px; cursor: pointer; border: 3px solid transparent; transition: all 0.3s; }
.thumb-img:hover { border-color: #FC6076; transform: translateY(-2px); }

.detail-info { flex: 1; min-width: 0; }
.goods-title { font-size: 26px; color: #2F3542; margin: 0 0 20px 0; font-weight: 800; line-height: 1.4; }

.price-box {
  background: linear-gradient(135deg, #FFF0F3, #FFE0E6);
  border-radius: 20px;
  padding: 20px 24px;
  margin-bottom: 28px;
  display: flex;
  align-items: baseline;
  gap: 16px;
  box-shadow: 0 4px 16px rgba(252, 96, 118, 0.1);
}
.price-label { color: #FC6076; font-size: 15px; font-weight: 800; background: #fff; padding: 4px 12px; border-radius: 12px; }
.price-value { color: #FF4757; font-size: 18px; font-weight: 800; }
.price-value em { font-size: 36px; font-style: normal; }

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 32px;
  background: #F8F9FA;
  padding: 20px;
  border-radius: 20px;
}
.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
}
.info-item .label { color: #747D8C; font-weight: 600; }
.info-item .val { color: #2F3542; font-weight: 700; }

.action-row { display: flex; gap: 16px; align-items: center; margin-top: 12px; flex-wrap: wrap; }
.btn-cart {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important;
  border-radius: 16px !important;
  font-weight: 800;
  letter-spacing: 1px;
  padding: 0 24px !important;
  height: 48px;
  font-size: 16px;
}
.btn-cart:hover { box-shadow: 0 6px 20px rgba(79, 172, 254, 0.4); transform: translateY(-2px); }
.btn-buy {
  background: linear-gradient(135deg, #FF9A44, #FC6076) !important;
  border: none !important;
  border-radius: 16px !important;
  font-weight: 800;
  letter-spacing: 1px;
  padding: 0 24px !important;
  height: 48px;
  font-size: 16px;
  color: #fff !important;
}
.btn-buy:hover { box-shadow: 0 6px 20px rgba(252, 96, 118, 0.4); transform: translateY(-2px); }

.btn-collect {
  border-radius: 16px !important;
  border: 3px solid #FFE0E6 !important;
  color: #FC6076 !important;
  font-weight: 800;
  height: 48px;
  padding: 0 20px !important;
  background: #fff !important;
}
.btn-collect:hover { background: #FFF0F3 !important; border-color: #FC6076 !important; }
.btn-collect.collected {
  background: linear-gradient(135deg, #F6D365, #FDA085) !important;
  border: none !important;
  color: #fff !important;
  box-shadow: 0 6px 20px rgba(253, 160, 133, 0.4);
}

:deep(.dopamine-number .el-input__wrapper) { border-radius: 12px; }
:deep(.dopamine-number) { --el-color-primary: #FC6076; }

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 800;
  color: #2F3542;
  margin-bottom: 24px;
}
.section-title .dot {
  width: 8px;
  height: 24px;
  background: linear-gradient(180deg, #FF9A44, #FC6076);
  border-radius: 4px;
}

.detail-desc { font-size: 15px; line-height: 1.8; color: #57606F; }
.detail-desc :deep(img) { max-width: 100%; border-radius: 16px; margin: 12px 0; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }

.evaluate-item {
  padding: 20px 0;
  border-bottom: 2px dashed #FFE0E6;
}
.evaluate-item:last-child { border-bottom: none; }
.ev-header { display: flex; align-items: center; gap: 16px; margin-bottom: 12px; }
.ev-avatar { border: 3px solid #FFE0E6; }
.ev-meta { display: flex; flex-direction: column; gap: 4px; }
.ev-name { font-size: 15px; color: #2F3542; font-weight: 700; }
.ev-time { color: #A4B0BE; font-size: 13px; margin-left: auto; font-weight: 600; }
.ev-content { font-size: 15px; color: #57606F; line-height: 1.7; margin: 0; padding-left: 56px; font-weight: 500; }

.pagination-wrap { display: flex; justify-content: center; margin-top: 24px; }
:deep(.dopamine-rate .el-rate__icon.is-active) { color: #F6D365; }
:deep(.el-pagination .el-pager li.is-active) { background: #FC6076; color: #fff; border-radius: 8px; }

/* ===== 立即购买弹窗 ===== */
:deep(.buy-dialog .el-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.buy-dialog .el-dialog__header) { padding: 0; margin: 0; }
:deep(.buy-dialog .el-dialog__footer) { padding: 0; }

.buy-header {
  background: linear-gradient(135deg, #FF9A44, #FC6076);
  padding: 24px 32px; display: flex; align-items: center; gap: 12px;
}
.buy-header-icon { font-size: 32px; }
.buy-header h3 { color: #fff; font-size: 20px; font-weight: 800; margin: 0; }

.buy-body { padding: 24px 28px; max-height: 60vh; overflow-y: auto; }
.buy-section { margin-bottom: 20px; }
.buy-label { font-size: 15px; font-weight: 800; color: #2F3542; margin-bottom: 12px; padding-left: 10px; border-left: 4px solid #FC6076; }

.buy-goods-card {
  display: flex; align-items: center; gap: 14px;
  background: #FFFBF7; border-radius: 16px; padding: 16px;
  border: 2px solid #FFE8D6;
}
.buy-goods-img { width: 64px; height: 64px; border-radius: 12px; flex-shrink: 0; border: 2px solid #FFE8D6; }
.buy-goods-meta { flex: 1; min-width: 0; }
.buy-goods-name { font-size: 15px; font-weight: 700; color: #2F3542; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.buy-goods-price { font-size: 13px; color: #747D8C; font-weight: 600; margin-top: 4px; }
.buy-goods-subtotal { font-size: 18px; font-weight: 800; color: #FF4757; flex-shrink: 0; }

.buy-address-list { display: flex; flex-direction: column; gap: 10px; width: 100%; }
.buy-address-item {
  display: flex; flex-direction: column; padding: 14px 16px;
  border-radius: 14px; border: 2px solid #F1F2F6; transition: all 0.3s; height: auto !important;
}
.buy-address-item:hover { border-color: #FC6076; }
:deep(.buy-address-item.is-checked) { border-color: #FC6076; background: #FFF9F2; }
:deep(.buy-address-item .el-radio__label) { width: 100%; }

.addr-info { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
.addr-name { font-weight: 800; color: #2F3542; font-size: 15px; }
.addr-phone { color: #747D8C; font-size: 13px; }
.default-tag { background: #FFF0F3 !important; color: #FC6076 !important; border: none !important; font-weight: 700; }
.addr-detail { font-size: 13px; color: #57606F; line-height: 1.5; }

:deep(.buy-remark .el-textarea__inner) {
  border-radius: 14px; box-shadow: 0 0 0 2px #FFE0E6 inset; padding: 14px 16px;
}
:deep(.buy-remark .el-textarea__inner:focus) { box-shadow: 0 0 0 2px #FC6076 inset; }

.buy-summary {
  background: #FFF9F2; border-radius: 16px; padding: 20px 24px;
  display: flex; flex-direction: column; gap: 10px;
}
.summary-row { display: flex; justify-content: space-between; font-size: 14px; color: #747D8C; font-weight: 600; }
.free-ship { color: #20BF55; font-weight: 800; }
.summary-total { display: flex; justify-content: space-between; border-top: 2px dashed #FFE0E6; padding-top: 12px; margin-top: 4px; font-weight: 800; font-size: 15px; color: #2F3542; }
.final-price { color: #FF4757; font-size: 22px; }

.buy-footer { display: flex; justify-content: flex-end; gap: 16px; padding: 20px 32px; border-top: 2px solid #FFF0F3; }
.buy-cancel { border-radius: 14px !important; font-weight: 700; border: 2px solid #FFE0E6 !important; padding: 0 24px; height: 44px; }
.buy-submit {
  background: linear-gradient(135deg, #FF9A44, #FC6076) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800;
  padding: 0 32px !important; height: 44px; font-size: 16px;
}
.buy-submit:hover { box-shadow: 0 6px 16px rgba(252, 96, 118, 0.4); }

/* ===== 下单成功弹窗 ===== */
:deep(.success-dialog .el-dialog) { border-radius: 24px; overflow: hidden; }
:deep(.success-dialog .el-dialog__header) { display: none; }
:deep(.success-dialog .el-dialog__body) { padding: 0; }
.success-body { text-align: center; padding: 48px 32px 40px; }
.success-icon { font-size: 64px; margin-bottom: 16px; }
.success-body h3 { font-size: 24px; font-weight: 800; color: #2F3542; margin: 0 0 8px; }
.success-body p { font-size: 14px; color: #747D8C; margin: 0 0 32px; }
.btn-ok {
  background: linear-gradient(135deg, #FF9A44, #FC6076) !important;
  border: none !important; border-radius: 14px !important; font-weight: 800;
  padding: 0 40px !important; height: 44px;
}
</style>
