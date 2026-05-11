<template>
  <div class="home-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="(stat, index) in statsData" :key="index">
        <div class="stat-card" :class="stat.type">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value">{{ stat.value }}</div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <!-- 待办事项 -->
      <el-col :span="16">
        <div class="card">
          <div class="card-header">
            <h3>待办事项</h3>
            <el-button type="primary" link @click="goToList">查看更多</el-button>
          </div>
          <el-table :data="pendingList" style="width: 100%" v-loading="loading">
            <el-table-column prop="orderNo" label="工单号" width="180" />
            <el-table-column prop="title" label="标题" show-overflow-tooltip />
            <el-table-column prop="formTypeName" label="类型" width="120" />
            <el-table-column label="紧急程度" width="100">
              <template #default="{ row }">
                <el-tag :type="getUrgencyType(row.urgency)" size="small">
                  {{ getUrgencyName(row.urgency) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleOrder(row)">
                  {{ row.applicantId === userStore.userInfo.id ? '查看' : '处理' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      
      <!-- 最新公告 -->
      <el-col :span="8">
        <div class="card">
          <div class="card-header">
            <h3>最新公告</h3>
            <el-button type="primary" link @click="goToAnnouncements">更多</el-button>
          </div>
          <div class="announcement-list">
            <div
              v-for="item in announcements"
              :key="item.id"
              class="announcement-item"
              @click="viewAnnouncement(item)"
            >
              <div class="announcement-title">{{ item.title }}</div>
              <div class="announcement-time">{{ item.publishTime }}</div>
            </div>
            <el-empty v-if="!announcements.length" description="暂无公告" />
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 快捷入口 -->
    <el-row :gutter="20" class="quick-entry">
      <el-col :span="24">
        <div class="card">
          <div class="card-header">
            <h3>快捷服务入口</h3>
          </div>
          <el-row :gutter="20">
            <el-col :span="4" v-for="item in formTypes" :key="item.id">
              <div class="form-type-card" @click="quickApply(item)">
                <el-icon class="icon" :size="40"><component :is="getIcon(item.icon)" /></el-icon>
                <div class="name">{{ item.name }}</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getHomeData } from '@/api/admin'
import { getFormTypes, getAnnouncements } from '@/api/common'
import { WORK_ORDER_STATUS, URGENCY_LEVEL } from '@/utils/constants'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const statsData = ref([])
const pendingList = ref([])
const announcements = ref([])
const formTypes = ref([])

onMounted(() => {
  fetchHomeData()
  fetchFormTypes()
  fetchAnnouncements()
})

const fetchHomeData = async () => {
  loading.value = true
  try {
    const res = await getHomeData()
    const data = res.data
    
    // 根据用户角色构建统计数据
    statsData.value = []
    
    if (userStore.isAdmin) {
      statsData.value = [
        { label: '工单总数', value: data.statistics?.total || 0, type: '' },
        { label: '今日新增', value: data.statistics?.today || 0, type: 'success' },
        { label: '待处理', value: data.statistics?.pending || 0, type: 'warning' },
        { label: '紧急工单', value: data.statistics?.urgent || 0, type: 'danger' }
      ]
    } else if (userStore.isHandler) {
      statsData.value = [
        { label: '待受理', value: data.myTasks?.pending || 0, type: 'warning' },
        { label: '处理中', value: data.myTasks?.processing || 0, type: '' },
        { label: '紧急', value: data.myTasks?.urgent || 0, type: 'danger' },
        { label: '今日完成', value: data.todayCompleted || 0, type: 'success' }
      ]
    } else {
      statsData.value = [
        { label: '我的申请', value: data.myOrders?.total || 0, type: '' },
        { label: '待处理', value: data.myOrders?.pending || 0, type: 'warning' },
        { label: '处理中', value: data.myOrders?.processing || 0, type: '' },
        { label: '已完成', value: data.myOrders?.completed || 0, type: 'success' }
      ]
    }
    
    // 待办列表
    pendingList.value = data.pendingOrders || []
  } catch (error) {
    console.error('Failed to fetch home data:', error)
  } finally {
    loading.value = false
  }
}

const fetchFormTypes = async () => {
  try {
    const res = await getFormTypes()
    formTypes.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch form types:', error)
  }
}

const fetchAnnouncements = async () => {
  try {
    const res = await getAnnouncements({ current: 1, size: 5 })
    announcements.value = res.data.records || []
  } catch (error) {
    console.error('Failed to fetch announcements:', error)
  }
}

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: '', 3: 'success', 4: 'info', 5: 'info', 6: 'danger' }
  return types[status] || 'info'
}

const getStatusName = (status) => WORK_ORDER_STATUS[status]?.name || '未知'

const getUrgencyType = (urgency) => {
  const types = { 1: 'info', 2: 'warning', 3: 'danger' }
  return types[urgency] || 'info'
}

const getUrgencyName = (urgency) => URGENCY_LEVEL[urgency]?.name || '未知'

const getIcon = (iconName) => {
  const iconMap = {
    repair: 'Tools',
    meeting: 'VideoCamera',
    stamp: 'Stamp',
    wifi: 'Connection',
    consult: 'ChatDotRound'
  }
  return iconMap[iconName] || 'Document'
}

const handleOrder = (row) => {
  if (row.applicantId === userStore.userInfo.id) {
    router.push(`/application/${row.id}`)
  } else {
    router.push(`/workorder/${row.id}/handle`)
  }
}

const quickApply = (item) => {
  router.push(`/apply/${item.id}`)
}

const goToList = () => {
  if (userStore.isHandler) {
    router.push('/workorders')
  } else {
    router.push('/my-applications')
  }
}

const goToAnnouncements = () => {
  if (userStore.isAdmin) {
    router.push('/admin/announcements')
  }
}

const viewAnnouncement = (item) => {
  ElMessage.info('公告详情：' + item.title)
}
</script>

<style scoped lang="scss">
.home-container {
  padding: 20px;
}

.stat-cards {
  margin-bottom: 20px;
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }
}

.stat-card {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  border-radius: 8px;
  padding: 20px;
  color: #fff;
  
  &.success {
    background: linear-gradient(135deg, #67C23A 0%, #85ce61 100%);
  }
  
  &.warning {
    background: linear-gradient(135deg, #E6A23C 0%, #ebb563 100%);
  }
  
  &.danger {
    background: linear-gradient(135deg, #F56C6C 0%, #f78989 100%);
  }
  
  .stat-label {
    font-size: 14px;
    opacity: 0.9;
  }
  
  .stat-value {
    font-size: 32px;
    font-weight: 600;
    margin-top: 8px;
  }
}

.announcement-list {
  .announcement-item {
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: all 0.3s;
    
    &:last-child {
      border-bottom: none;
    }
    
    &:hover {
      color: #409EFF;
      padding-left: 8px;
    }
    
    .announcement-title {
      font-size: 14px;
      color: #303133;
      margin-bottom: 4px;
    }
    
    .announcement-time {
      font-size: 12px;
      color: #909399;
    }
  }
}

.quick-entry {
  margin-top: 20px;
}

.form-type-card {
  text-align: center;
  padding: 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    background: #f5f7fa;
    transform: translateY(-3px);
  }
  
  .icon {
    color: #409EFF;
    margin-bottom: 10px;
  }
  
  .name {
    font-size: 14px;
    color: #606266;
  }
}
</style>
