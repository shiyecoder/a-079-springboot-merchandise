<template>
  <div class="merchant-dashboard">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="hover" style="border-top: 3px solid #1a73e8;">
          <div class="stat-content">
            <div><p class="stat-label">商品总数</p><p class="stat-value">{{ stats.goodsCount || 0 }}</p></div>
            <el-icon size="36" color="#1a73e8"><Goods /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" style="border-top: 3px solid #2e7d32;">
          <div class="stat-content">
            <div><p class="stat-label">订单总数</p><p class="stat-value">{{ stats.orderCount || 0 }}</p></div>
            <el-icon size="36" color="#2e7d32"><List /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" style="border-top: 3px solid #c62828;">
          <div class="stat-content">
            <div><p class="stat-label">待处理售后</p><p class="stat-value">{{ stats.afterSaleCount || 0 }}</p></div>
            <el-icon size="36" color="#c62828"><Service /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="24">
        <el-card shadow="hover">
          <h3 style="margin:0 0 16px 0">最近订单</h3>
          <el-table :data="recentOrders" stripe>
            <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
            <el-table-column label="金额"><template #default="{ row }">¥{{ row.orderAmount }}</template></el-table-column>
            <el-table-column label="状态">
              <template #default="{ row }">
                <el-tag :type="['warning','primary','','success','info'][row.orderStatus]">{{ ['待付款','已付款','已发货','已完成','已取消'][row.orderStatus] }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="下单时间">
              <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getGoodsManageList, getMerchantOrders, getMerchantAfterSale } from '../../api'

const stats = ref({})
const recentOrders = ref([])

onMounted(async () => {
  try {
    const [goodsRes, orderRes, afterRes] = await Promise.all([
      getGoodsManageList({ page: 1, size: 1 }),
      getMerchantOrders({ page: 1, size: 5 }),
      getMerchantAfterSale({ page: 1, size: 1, status: 0 })
    ])
    stats.value = {
      goodsCount: goodsRes.data.total,
      orderCount: orderRes.data.total,
      afterSaleCount: afterRes.data.total
    }
    recentOrders.value = orderRes.data.records
  } catch (e) {}
})
</script>

<style scoped>
.stat-content { display: flex; justify-content: space-between; align-items: center; }
.stat-label { color: #999; font-size: 14px; margin-bottom: 8px; }
.stat-value { font-size: 26px; font-weight: 700; color: #333; }
</style>
