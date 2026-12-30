<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="4" v-for="item in cards" :key="item.label">
        <div class="stat-card" :style="{ background: item.color }">
          <div class="label">{{ item.label }}</div>
          <div class="value">{{ item.value }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>最近 7 天借阅趋势</span>
              <el-tag type="info" effect="plain" size="small">单位：册</el-tag>
            </div>
          </template>
          <div ref="trendRef" style="height: 320px"></div>
        </el-card>
      </el-col>

      <el-col :span="10">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>借阅排行 Top 5</span>
              <el-tag type="warning" effect="plain" size="small">按借阅次数</el-tag>
            </div>
          </template>
          <div v-if="hotBooks.length === 0" class="empty">暂无借阅数据</div>
          <div v-for="(item, index) in hotBooks" :key="item.bookId" class="rank-item">
            <div class="rank-no" :class="'no-' + (index + 1)">{{ index + 1 }}</div>
            <div class="rank-info">
              <div class="rank-title">{{ item.title }}</div>
              <div class="rank-sub">{{ item.author }}</div>
            </div>
            <div class="rank-count">{{ item.borrowCount }} 次</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 16px">
      <template #header>逾期提醒</template>
      <el-alert
        v-if="overview.overdueCount > 0"
        :title="`当前有 ${overview.overdueCount} 条借阅记录已逾期，请及时通知读者归还`"
        type="warning"
        :closable="false"
        show-icon
      />
      <el-alert v-else title="暂无逾期记录" type="success" :closable="false" show-icon />
      <div style="margin-top: 12px">
        <el-button type="primary" plain @click="$router.push('/record')">去借阅记录查看</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getHotBooks, getOverview, getTrend } from '../api'

const overview = ref({})
const hotBooks = ref([])
const trendRef = ref()
let chart = null

const cards = computed(() => [
  { label: '在架图书种类', value: overview.value.bookKinds ?? '-', color: 'linear-gradient(135deg,#1e3c72,#2a5298)' },
  { label: '馆藏总册数', value: overview.value.bookCopies ?? '-', color: 'linear-gradient(135deg,#2a5298,#4b79c8)' },
  { label: '当前可借册数', value: overview.value.availableCopies ?? '-', color: 'linear-gradient(135deg,#1f7a5c,#2fa87a)' },
  { label: '在册读者数', value: overview.value.readerCount ?? '-', color: 'linear-gradient(135deg,#8a5a1d,#c9922f)' },
  { label: '当前在借', value: overview.value.borrowingCount ?? '-', color: 'linear-gradient(135deg,#5a3d9e,#7b5cc4)' },
  { label: '逾期未还', value: overview.value.overdueCount ?? '-', color: 'linear-gradient(135deg,#a13a3a,#d15b5b)' }
])

const loadData = async () => {
  const [o, t, h] = await Promise.all([getOverview(), getTrend(7), getHotBooks(5)])
  overview.value = o.data
  hotBooks.value = h.data
  await nextTick()
  renderChart(t.data)
}

const renderChart = (data) => {
  if (!trendRef.value) return
  if (!chart) {
    chart = echarts.init(trendRef.value)
  }
  chart.setOption({
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.map((i) => i.day),
      axisLine: { lineStyle: { color: '#dcdfe6' } },
      axisLabel: { color: '#909399' }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#f0f2f5' } },
      axisLabel: { color: '#909399' }
    },
    series: [
      {
        name: '借出册数',
        type: 'line',
        smooth: true,
        symbolSize: 8,
        data: data.map((i) => i.num),
        itemStyle: { color: '#2a5298' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(42,82,152,0.35)' },
            { offset: 1, color: 'rgba(42,82,152,0.02)' }
          ])
        }
      }
    ]
  })
}

const handleResize = () => chart && chart.resize()

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px dashed #ebeef5;
}

.rank-item:last-child {
  border-bottom: none;
}

.rank-no {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  background: #eef2f9;
  color: #5a6b8c;
  font-size: 13px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.no-1 {
  background: #ffe9c7;
  color: #b7791f;
}

.no-2 {
  background: #e6edf7;
  color: #4b79c8;
}

.no-3 {
  background: #f3e8dc;
  color: #9c6644;
}

.rank-info {
  flex: 1;
  min-width: 0;
}

.rank-title {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rank-sub {
  font-size: 12px;
  color: #909399;
}

.rank-count {
  font-size: 13px;
  color: #2a5298;
  font-weight: 600;
}

.empty {
  color: #909399;
  text-align: center;
  padding: 40px 0;
}
</style>
