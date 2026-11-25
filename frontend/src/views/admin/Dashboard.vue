<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="12" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #1a73e8;">
          <div class="stat-content">
            <div><p class="stat-label">用户总数</p><p class="stat-value">{{ cards.userCount || 0 }}</p></div>
            <el-icon size="32" color="#1a73e8"><User /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #2e7d32;">
          <div class="stat-content">
            <div><p class="stat-label">商家总数</p><p class="stat-value">{{ cards.merchantCount || 0 }}</p></div>
            <el-icon size="32" color="#2e7d32"><Shop /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #e65100;">
          <div class="stat-content">
            <div><p class="stat-label">商品总数</p><p class="stat-value">{{ cards.goodsCount || 0 }}</p></div>
            <el-icon size="32" color="#e65100"><Goods /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" style="border-top: 3px solid #c62828;">
          <div class="stat-content">
            <div><p class="stat-label">订单总数</p><p class="stat-value">{{ cards.orderCount || 0 }}</p></div>
            <el-icon size="32" color="#c62828"><List /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第一行图表：订单趋势 + 销售额概览 -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <div class="chart-title">订单量与销售额（近12个月）</div>
          <div ref="orderTrendRef" class="chart-fill"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card revenue-card">
          <div class="chart-title">销售额概览</div>
          <div class="revenue-grid">
            <div class="revenue-item">
              <span class="revenue-label">今日销售额</span>
              <span class="revenue-value revenue-today">¥{{ revenueSummary.todayAmount || 0 }}</span>
              <span class="revenue-sub">{{ revenueSummary.todayOrder || 0 }} 笔订单</span>
            </div>
            <div class="revenue-item">
              <span class="revenue-label">本周销售额</span>
              <span class="revenue-value revenue-week">¥{{ revenueSummary.weekAmount || 0 }}</span>
              <span class="revenue-sub">{{ revenueSummary.weekOrder || 0 }} 笔订单</span>
            </div>
            <div class="revenue-item">
              <span class="revenue-label">本月销售额</span>
              <span class="revenue-value revenue-month">¥{{ revenueSummary.monthAmount || 0 }}</span>
              <span class="revenue-sub">{{ revenueSummary.monthOrder || 0 }} 笔订单</span>
            </div>
            <div class="revenue-item revenue-total-item">
              <span class="revenue-label">累计总销售额</span>
              <span class="revenue-value revenue-total">¥{{ revenueSummary.totalAmount || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行图表：分类 + 订单状态 + 用户画像 -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card"><div class="chart-title">商品分类分布</div><div ref="categoryRef" class="chart-fill"></div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card"><div class="chart-title">订单状态分布</div><div ref="orderStatusRef" class="chart-fill"></div></el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card user-card">
          <div class="chart-title">用户画像</div>
          <div ref="userTrendRef" class="chart-fill-user"></div>
          <div class="user-stats-bar" v-if="userStats.total">
            <div class="user-stat-item">
              <span class="user-stat-num">{{ userStats.activeCount || 0 }}</span>
              <span class="user-stat-label">正常用户</span>
            </div>
            <div class="user-stat-item">
              <span class="user-stat-num warn">{{ userStats.disabledCount || 0 }}</span>
              <span class="user-stat-label">禁用用户</span>
            </div>
            <div class="user-stat-item">
              <span class="user-stat-num highlight">{{ userStats.monthCount || 0 }}</span>
              <span class="user-stat-label">本月新增</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第三行图表：热门商品 + 商家排行 -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card"><div class="chart-title">热门商品TOP10</div><div ref="hotGoodsRef" class="chart-fill"></div></el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card"><div class="chart-title">商家销售排行TOP5</div><div ref="merchantRankRef" class="chart-fill"></div></el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import {
  getStatCards, getOrderTrend, getRevenueTrend, getCategoryDistribution,
  getOrderStatusDistribution, getHotGoods, getUserTrend, getMerchantRank
} from '../../api'

const cards = ref({})
const revenueSummary = ref({})
const userStats = ref({})
const orderTrendRef = ref(null)
const categoryRef = ref(null)
const orderStatusRef = ref(null)
const hotGoodsRef = ref(null)
const userTrendRef = ref(null)
const merchantRankRef = ref(null)

const charts = []

const statusMap = { 0: '待付款', 1: '已付款', 2: '已发货', 3: '已完成', 4: '已取消' }
const typeMap = { 1: '管理员', 2: '普通用户', 3: '商家' }
const typeColors = { 1: '#c62828', 2: '#1a73e8', 3: '#2e7d32' }

let resizeHandler = null

onMounted(async () => {
  try {
    const res = await getStatCards()
    cards.value = res.data
  } catch (e) {}

  initOrderTrend()
  initRevenueSummary()
  initCategoryDistribution()
  initOrderStatus()
  initHotGoods()
  initUserPortrait()
  initMerchantRank()

  resizeHandler = () => charts.forEach(c => c.resize())
  window.addEventListener('resize', resizeHandler)
})

onBeforeUnmount(() => {
  charts.forEach(c => c.dispose())
  if (resizeHandler) window.removeEventListener('resize', resizeHandler)
})

async function initOrderTrend() {
  const chart = echarts.init(orderTrendRef.value)
  charts.push(chart)
  try {
    const res = await getOrderTrend()
    const data = res.data || []
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'cross' },
        formatter(params) {
          let s = params[0].axisValue + '<br/>'
          params.forEach(p => {
            const unit = p.seriesName === '销售额' ? '¥' : ''
            s += `${p.marker} ${p.seriesName}: ${unit}${p.value}<br/>`
          })
          return s
        }
      },
      legend: { data: ['订单量', '销售额'], top: 0 },
      xAxis: { type: 'category', data: data.map(i => i.month), axisLabel: { rotate: 30 } },
      yAxis: [
        { type: 'value', name: '订单量', minInterval: 1, position: 'left' },
        { type: 'value', name: '销售额(¥)', position: 'right', splitLine: { show: false } }
      ],
      series: [
        {
          name: '订单量', type: 'bar', data: data.map(i => i.count),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#5b8ff9' }, { offset: 1, color: '#cdddfd' }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          barWidth: '40%'
        },
        {
          name: '销售额', type: 'line', yAxisIndex: 1, data: data.map(i => i.amount),
          smooth: true, symbol: 'circle', symbolSize: 8,
          itemStyle: { color: '#f6bd16' },
          lineStyle: { width: 3 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(246,189,22,0.25)' }, { offset: 1, color: 'rgba(246,189,22,0.02)' }
            ])
          }
        }
      ],
      grid: { left: 55, right: 65, top: 35, bottom: 30 }
    })
  } catch (e) {}
}

async function initRevenueSummary() {
  try {
    const res = await getRevenueTrend()
    revenueSummary.value = res.data || {}
  } catch (e) {}
}

async function initCategoryDistribution() {
  const chart = echarts.init(categoryRef.value)
  charts.push(chart)
  try {
    const res = await getCategoryDistribution()
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{ type: 'pie', radius: ['35%', '60%'], data: res.data || [],
        label: { formatter: '{b}\n{d}%', fontSize: 11 } }]
    })
  } catch (e) {}
}

async function initOrderStatus() {
  const chart = echarts.init(orderStatusRef.value)
  charts.push(chart)
  try {
    const res = await getOrderStatusDistribution()
    const data = (res.data || []).map(i => ({ name: statusMap[i.name] || `状态${i.name}`, value: i.value }))
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{ type: 'pie', radius: '55%', data, label: { fontSize: 11 } }]
    })
  } catch (e) {}
}

async function initHotGoods() {
  const chart = echarts.init(hotGoodsRef.value)
  charts.push(chart)
  try {
    const res = await getHotGoods()
    const data = (res.data || []).reverse()
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: data.map(i => i.name), axisLabel: { width: 80, overflow: 'truncate' } },
      series: [{ type: 'bar', data: data.map(i => i.value), itemStyle: { color: '#2e7d32' } }],
      grid: { left: 90, right: 16, top: 8, bottom: 16 }
    })
  } catch (e) {}
}

async function initUserPortrait() {
  const chart = echarts.init(userTrendRef.value)
  charts.push(chart)
  try {
    const res = await getUserTrend()
    const { typeDistribution, stats } = res.data || {}
    userStats.value = stats || {}
    const pieData = (typeDistribution || []).map(i => ({
      name: typeMap[i.type] || `类型${i.type}`,
      value: i.count,
      itemStyle: { color: typeColors[i.type] || '#999' }
    }))
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
      series: [{
        type: 'pie', radius: ['30%', '52%'], center: ['50%', '42%'],
        data: pieData, avoidLabelOverlap: true,
        label: { formatter: '{b}\n{c}人', fontSize: 11 },
        emphasis: {
          itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.2)' }
        }
      }]
    })
  } catch (e) {}
}

async function initMerchantRank() {
  const chart = echarts.init(merchantRankRef.value)
  charts.push(chart)
  try {
    const res = await getMerchantRank()
    const data = (res.data || []).reverse()
    chart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b}<br/>销售额: ¥{c}' },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: data.map(i => i.name), axisLabel: { width: 80, overflow: 'truncate' } },
      series: [{ type: 'bar', data: data.map(i => i.value), itemStyle: { color: '#c62828' } }],
      grid: { left: 90, right: 16, top: 8, bottom: 16 }
    })
  } catch (e) {}
}
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 88px);
  gap: 10px;
}

/* 统计卡片 - 固定高度 */
.stat-cards {
  flex-shrink: 0;
}
.stat-card { border-radius: 8px; }
:deep(.stat-card .el-card__body) { padding: 12px 16px; }
.stat-content { display: flex; justify-content: space-between; align-items: center; }
.stat-label { color: #999; font-size: 13px; margin-bottom: 4px; }
.stat-value { font-size: 24px; font-weight: 700; color: #333; }

/* 图表行 - flex均分剩余高度 */
.chart-row {
  flex: 1;
  min-height: 0;
}
.chart-row > .el-col {
  height: 100%;
}
.chart-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}
:deep(.chart-card .el-card__body) {
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 8px;
  flex-shrink: 0;
}

/* 图表容器自适应填满 */
.chart-fill {
  flex: 1;
  min-height: 0;
}

/* 用户画像：图表 + 底部统计栏 */
.user-card {
  display: flex;
  flex-direction: column;
}
.chart-fill-user {
  flex: 1;
  min-height: 0;
}
.user-stats-bar {
  display: flex;
  justify-content: space-around;
  padding: 6px 0 0;
  border-top: 1px solid #f0f0f0;
  flex-shrink: 0;
}
.user-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.user-stat-num {
  font-size: 17px;
  font-weight: 700;
  color: #2e7d32;
}
.user-stat-num.warn { color: #c62828; }
.user-stat-num.highlight { color: #1a73e8; }
.user-stat-label {
  font-size: 11px;
  color: #999;
  margin-top: 1px;
}

/* 销售额概览卡片 */
.revenue-card {
  display: flex;
  flex-direction: column;
}
.revenue-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  flex: 1;
}
.revenue-item {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f9fafb;
}
.revenue-label {
  font-size: 12px;
  color: #888;
  margin-bottom: 4px;
}
.revenue-value {
  font-size: 19px;
  font-weight: 700;
  margin-bottom: 2px;
}
.revenue-today { color: #1a73e8; }
.revenue-week { color: #2e7d32; }
.revenue-month { color: #e65100; }
.revenue-total { color: #c62828; }
.revenue-sub {
  font-size: 11px;
  color: #aaa;
}
.revenue-total-item {
  grid-column: 1 / -1;
  background: linear-gradient(135deg, #fff5f5, #fef3f0);
  border: 1px solid #ffe0d6;
}
</style>
