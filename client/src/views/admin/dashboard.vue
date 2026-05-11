<template>
  <div class="dashboard page-container">
    <div class="page-header">
      <h2>数据看板</h2>
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        @change="handleDateChange"
      />
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon"><el-icon><Document /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.total }}</div>
            <div class="stat-label">工单总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card warning">
          <div class="stat-icon"><el-icon><Clock /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pending }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card danger">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.urgent }}</div>
            <div class="stat-label">紧急工单</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card success">
          <div class="stat-icon"><el-icon><Timer /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.avgHandleHours }}</div>
            <div class="stat-label">平均处理时长(h)</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <!-- 工单趋势 -->
      <el-col :span="16">
        <div class="card chart-card">
          <h3>工单趋势</h3>
          <div ref="trendChartRef" style="width: 100%; height: 300px"></div>
        </div>
      </el-col>
      
      <!-- 类型分布 -->
      <el-col :span="8">
        <div class="card chart-card">
          <h3>类型分布</h3>
          <div ref="typeChartRef" style="width: 100%; height: 300px"></div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 状态分布 -->
      <el-col :span="8">
        <div class="card chart-card">
          <h3>状态分布</h3>
          <div ref="statusChartRef" style="width: 100%; height: 300px"></div>
        </div>
      </el-col>
      
      <!-- 处理效率排行 -->
      <el-col :span="16">
        <div class="card chart-card">
          <h3>处理效率排行</h3>
          <el-table :data="handlerRanking" style="width: 100%">
            <el-table-column prop="handlerName" label="处理人" />
            <el-table-column prop="completedCount" label="完成数" />
            <el-table-column prop="avgHours" label="平均处理时长(h)" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getStatistics } from '@/api/admin'

const dateRange = ref([])
const stats = reactive({
  total: 0,
  today: 0,
  week: 0,
  pending: 0,
  urgent: 0,
  avgHandleHours: 0
})
const trendData = ref([])
const typeData = ref([])
const statusData = ref([])
const handlerRanking = ref([])

let trendChart = null
let typeChart = null
let statusChart = null

const trendChartRef = ref(null)
const typeChartRef = ref(null)
const statusChartRef = ref(null)

onMounted(() => {
  fetchData()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  typeChart?.dispose()
  statusChart?.dispose()
})

const fetchData = async () => {
  try {
    const params = {}
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0].toISOString().split('T')[0]
      params.endDate = dateRange.value[1].toISOString().split('T')[0]
    }
    
    const res = await getStatistics(params)
    const data = res.data
    
    // 更新统计数据
    Object.assign(stats, data.summary || {})
    
    // 更新趋势数据
    trendData.value = data.trend || []
    
    // 更新类型分布
    typeData.value = data.byType || []
    
    // 更新状态分布
    statusData.value = data.byStatus || []
    
    // 更新处理人排行
    handlerRanking.value = data.handlerRanking || []
    
    // 更新图表
    updateCharts()
  } catch (error) {
    console.error('Failed to fetch statistics:', error)
  }
}

const initCharts = () => {
  // 趋势图
  trendChart = echarts.init(trendChartRef.value)
  
  // 类型饼图
  typeChart = echarts.init(typeChartRef.value)
  
  // 状态饼图
  statusChart = echarts.init(statusChartRef.value)
}

const updateCharts = () => {
  // 趋势图
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: trendData.value.map(item => item.date)
    },
    yAxis: { type: 'value' },
    series: [{
      name: '工单数',
      type: 'line',
      smooth: true,
      data: trendData.value.map(item => item.count),
      areaStyle: { color: 'rgba(64, 158, 255, 0.2)' },
      itemStyle: { color: '#409EFF' }
    }]
  })
  
  // 类型饼图
  typeChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}: {c}' },
      data: typeData.value.map((item, index) => ({
        name: item.name,
        value: item.value,
        itemStyle: {
          color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399'][index % 5]
        }
      }))
    }]
  })
  
  // 状态饼图
  statusChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}: {c}' },
      data: statusData.value.map(item => ({
        name: item.name,
        value: item.value,
        itemStyle: { color: item.color }
      }))
    }]
  })
}

const handleDateChange = () => {
  fetchData()
}

const handleResize = () => {
  trendChart?.resize()
  typeChart?.resize()
  statusChart?.resize()
}
</script>

<style scoped lang="scss">
.dashboard {
  .stat-row {
    margin-bottom: 20px;
  }
  
  .stat-card {
    background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
    border-radius: 8px;
    padding: 20px;
    color: #fff;
    display: flex;
    align-items: center;
    
    &.warning {
      background: linear-gradient(135deg, #E6A23C 0%, #ebb563 100%);
    }
    
    &.danger {
      background: linear-gradient(135deg, #F56C6C 0%, #f78989 100%);
    }
    
    &.success {
      background: linear-gradient(135deg, #67C23A 0%, #85ce61 100%);
    }
    
    .stat-icon {
      font-size: 40px;
      margin-right: 16px;
      opacity: 0.9;
    }
    
    .stat-value {
      font-size: 32px;
      font-weight: 600;
    }
    
    .stat-label {
      font-size: 14px;
      opacity: 0.9;
    }
  }
  
  .chart-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
    }
  }
}
</style>
