<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h2>蚕种信息管理数据大屏</h2>
      <div class="header-time">{{ currentTime }}</div>
    </div>
    
    <div class="stats-row">
      <div class="stat-card" v-for="item in statCards" :key="item.label">
        <div class="stat-icon" :style="{ background: item.color }">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </div>
    </div>
    
    <div class="charts-row">
      <div class="chart-card">
        <div class="chart-title">品系类型分布</div>
        <div ref="strainTypeChart" class="chart"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">各仓库库存统计</div>
        <div ref="warehouseChart" class="chart"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">农户区域分布</div>
        <div ref="farmerDistrictChart" class="chart"></div>
      </div>
    </div>
    
    <div class="charts-row">
      <div class="chart-card wide">
        <div class="chart-title">近30天养殖上报趋势</div>
        <div ref="reportTrendChart" class="chart"></div>
      </div>
    </div>
    
    <div class="bottom-row">
      <div class="list-card">
        <div class="card-title">库存预警</div>
        <el-table :data="warningList" size="small" max-height="300">
          <el-table-column prop="strainName" label="品系名称" />
          <el-table-column prop="productType" label="类型" width="80">
            <template #default="{ row }">
              <el-tag size="small">{{ getProductTypeLabel(row.productType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="库存数量" width="100" />
          <el-table-column prop="warnQuantity" label="预警值" width="80" />
          <el-table-column prop="warehouseName" label="仓库" />
        </el-table>
      </div>
      <div class="list-card">
        <div class="card-title">最近繁育批次</div>
        <el-table :data="recentBatches" size="small" max-height="300">
          <el-table-column prop="batchNo" label="批次号" width="140" />
          <el-table-column prop="strainName" label="品系" />
          <el-table-column prop="growthStage" label="生长阶段" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="getStageType(row.growthStage)">
                {{ getStageLabel(row.growthStage) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === 'breeding' ? 'primary' : 'success'">
                {{ row.status === 'breeding' ? '繁育中' : '已完成' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const currentTime = ref('')
const statCards = ref([])
const warningList = ref([])
const recentBatches = ref([])

const strainTypeChart = ref(null)
const warehouseChart = ref(null)
const farmerDistrictChart = ref(null)
const reportTrendChart = ref(null)

let strainTypeChartInstance = null
let warehouseChartInstance = null
let farmerDistrictChartInstance = null
let reportTrendChartInstance = null

const getProductTypeLabel = (type) => {
  const map = { egg: '蚕卵', cocoon: '蚕茧', silk: '蚕丝' }
  return map[type] || type
}

const getStageLabel = (stage) => {
  const map = {
    egg: '蚕卵', instar1: '1龄', instar2: '2龄', instar3: '3龄',
    instar4: '4龄', instar5: '5龄', cocoon: '蚕茧', moth: '蚕蛾'
  }
  return map[stage] || stage
}

const getStageType = (stage) => {
  const map = {
    egg: 'info', instar1: '', instar2: '', instar3: '',
    instar4: 'warning', instar5: 'warning', cocoon: 'success', moth: 'success'
  }
  return map[stage] || ''
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  })
}

const loadStatistics = async () => {
  try {
    const res = await request.get('/dashboard/statistics')
    const data = res.data
    statCards.value = [
      { label: '蚕种品系', value: data.strainCount, icon: 'Collection', color: '#409EFF' },
      { label: '繁育批次', value: data.breedingCount, icon: 'TrendCharts', color: '#67C23A' },
      { label: '库存总量', value: data.totalInventory, icon: 'Goods', color: '#E6A23C' },
      { label: '农户数量', value: data.farmerCount, icon: 'User', color: '#F56C6C' },
      { label: '库存预警', value: data.warningCount, icon: 'Warning', color: '#F56C6C' },
      { label: '今日上报', value: data.todayReportCount, icon: 'Document', color: '#909399' },
      { label: '溯源记录', value: data.traceCount, icon: 'Connection', color: '#8E44AD' },
      { label: '质检记录', value: data.qualityCount, icon: 'Medal', color: '#2ECC71' }
    ]
  } catch (e) {
    console.log(e)
  }
}

const loadStrainType = async () => {
  try {
    const res = await request.get('/dashboard/strain-type')
    const list = res.data.list || []
    if (strainTypeChartInstance) {
      strainTypeChartInstance.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: '0', left: 'center' },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 16, fontWeight: 'bold' }
          },
          data: list
        }]
      })
    }
  } catch (e) {
    console.log(e)
  }
}

const loadWarehouse = async () => {
  try {
    const res = await request.get('/dashboard/inventory-by-warehouse')
    if (warehouseChartInstance) {
      warehouseChartInstance.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: res.data.categories || [] },
        yAxis: { type: 'value' },
        series: [{
          type: 'bar',
          data: res.data.values || [],
          itemStyle: { color: '#67C23A' }
        }]
      })
    }
  } catch (e) {
    console.log(e)
  }
}

const loadFarmerDistrict = async () => {
  try {
    const res = await request.get('/dashboard/farmer-district')
    const list = res.data.list || []
    if (farmerDistrictChartInstance) {
      farmerDistrictChartInstance.setOption({
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: '70%',
          data: list,
          label: { formatter: '{b}: {c}户' }
        }]
      })
    }
  } catch (e) {
    console.log(e)
  }
}

const loadReportTrend = async () => {
  try {
    const res = await request.get('/dashboard/report-trend')
    if (reportTrendChartInstance) {
      reportTrendChartInstance.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: res.data.dates || [], boundaryGap: false },
        yAxis: { type: 'value' },
        series: [{
          type: 'line',
          data: res.data.counts || [],
          smooth: true,
          areaStyle: { opacity: 0.3 },
          itemStyle: { color: '#409EFF' }
        }]
      })
    }
  } catch (e) {
    console.log(e)
  }
}

const loadWarning = async () => {
  try {
    const res = await request.get('/inventory/warning')
    warningList.value = res.data || []
  } catch (e) {
    console.log(e)
  }
}

const loadRecentBatches = async () => {
  try {
    const res = await request.get('/dashboard/recent-batches')
    recentBatches.value = res.data || []
  } catch (e) {
    console.log(e)
  }
}

const initCharts = () => {
  if (strainTypeChart.value) {
    strainTypeChartInstance = echarts.init(strainTypeChart.value)
  }
  if (warehouseChart.value) {
    warehouseChartInstance = echarts.init(warehouseChart.value)
  }
  if (farmerDistrictChart.value) {
    farmerDistrictChartInstance = echarts.init(farmerDistrictChart.value)
  }
  if (reportTrendChart.value) {
    reportTrendChartInstance = echarts.init(reportTrendChart.value)
  }
}

const handleResize = () => {
  strainTypeChartInstance?.resize()
  warehouseChartInstance?.resize()
  farmerDistrictChartInstance?.resize()
  reportTrendChartInstance?.resize()
}

let timer = null
onMounted(async () => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  
  await nextTick()
  initCharts()
  loadStatistics()
  loadStrainType()
  loadWarehouse()
  loadFarmerDistrict()
  loadReportTrend()
  loadWarning()
  loadRecentBatches()
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  window.removeEventListener('resize', handleResize)
  strainTypeChartInstance?.dispose()
  warehouseChartInstance?.dispose()
  farmerDistrictChartInstance?.dispose()
  reportTrendChartInstance?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  background: #f0f2f5;
  min-height: calc(100vh - 100px);
  
  .dashboard-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    h2 {
      margin: 0;
      font-size: 22px;
      color: #303133;
    }
    .header-time {
      font-size: 14px;
      color: #909399;
    }
  }
  
  .stats-row {
    display: grid;
    grid-template-columns: repeat(8, 1fr);
    gap: 16px;
    margin-bottom: 20px;
    
    .stat-card {
      background: #fff;
      border-radius: 8px;
      padding: 20px;
      display: flex;
      align-items: center;
      gap: 12px;
      
      .stat-icon {
        width: 48px;
        height: 48px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 24px;
      }
      
      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #303133;
          line-height: 1.2;
        }
        .stat-label {
          font-size: 12px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }
  
  .charts-row {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    margin-bottom: 20px;
    
    .chart-card {
      background: #fff;
      border-radius: 8px;
      padding: 16px;
      
      &.wide {
        grid-column: span 3;
      }
      
      .chart-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 12px;
      }
      
      .chart {
        height: 280px;
      }
    }
  }
  
  .bottom-row {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    
    .list-card {
      background: #fff;
      border-radius: 8px;
      padding: 16px;
      
      .card-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 12px;
      }
    }
  }
}
</style>
