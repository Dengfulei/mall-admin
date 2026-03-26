<template>
  <div class="dashboard">
    <div class="metrics">
      <div class="metric-card" v-for="item in metricCards" :key="item.label">
        <div class="metric-label">{{ item.label }}</div>
        <div class="metric-value">{{ item.value }}</div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="page-card">
        <div class="page-title">分类商品占比</div>
        <div ref="categoryChartRef" class="chart-box"></div>
      </div>
      <div class="page-card">
        <div class="page-title">近 7 天订单趋势</div>
        <div ref="trendChartRef" class="chart-box"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { getDashboardApi } from '../../api/dashboard'

const overview = ref({})
const categoryChartRef = ref(null)
const trendChartRef = ref(null)
let categoryChart
let trendChart

const loadData = async () => {
  overview.value = await getDashboardApi()
  await nextTick()
  renderCharts()
}

const metricCards = computed(() => [
  { label: '商品总数', value: overview.value.totalGoods ?? 0 },
  { label: '上架商品', value: overview.value.onSaleGoods ?? 0 },
  { label: '低库存商品', value: overview.value.lowStockGoods ?? 0 },
  { label: '今日订单数', value: overview.value.todayOrders ?? 0 },
  { label: '待发货订单', value: overview.value.pendingShipmentOrders ?? 0 },
  { label: '今日销售额', value: overview.value.todaySales ?? 0 }
])

onMounted(loadData)

const renderCharts = () => {
  if (categoryChartRef.value) {
    categoryChart ??= echarts.init(categoryChartRef.value)
    categoryChart.setOption({
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: ['45%', '72%'],
          itemStyle: {
            borderRadius: 12
          },
          label: {
            formatter: '{b}: {d}%'
          },
          data: overview.value.categoryDistribution || []
        }
      ]
    })
  }
  if (trendChartRef.value) {
    trendChart ??= echarts.init(trendChartRef.value)
    const trend = overview.value.orderTrend || []
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['订单数', '销售额'] },
      xAxis: {
        type: 'category',
        data: trend.map((item) => item.date)
      },
      yAxis: [
        { type: 'value', name: '订单数' },
        { type: 'value', name: '销售额' }
      ],
      series: [
        {
          name: '订单数',
          type: 'bar',
          data: trend.map((item) => item.orders),
          itemStyle: { color: '#0f766e' }
        },
        {
          name: '销售额',
          type: 'line',
          yAxisIndex: 1,
          smooth: true,
          data: trend.map((item) => item.amount),
          itemStyle: { color: '#f97316' }
        }
      ]
    })
  }
}

const handleResize = () => {
  categoryChart?.resize()
  trendChart?.resize()
}

onMounted(() => window.addEventListener('resize', handleResize))
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  categoryChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped lang="scss">
.metrics {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.metric-card {
  background: linear-gradient(180deg, #ffffff, #ebfffb);
  border-radius: 18px;
  padding: 20px;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.05);
}

.metric-label {
  color: var(--text-sub);
}

.metric-value {
  margin-top: 12px;
  font-size: 30px;
  font-weight: 800;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-box {
  height: 360px;
}

@media (max-width: 1200px) {
  .metrics {
    grid-template-columns: repeat(2, 1fr);
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}
</style>
