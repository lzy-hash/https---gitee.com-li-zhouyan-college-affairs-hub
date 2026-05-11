<template>
  <div class="handler-list page-container">
    <div class="page-header">
      <h2>待处理工单</h2>
    </div>
    
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="紧急程度">
          <el-select v-model="queryParams.priority" placeholder="全部" clearable>
            <el-option label="一般" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="非常紧急" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="工单类型">
          <el-select v-model="queryParams.formTypeId" placeholder="全部" clearable>
            <el-option
              v-for="item in formTypes"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="工单号/标题" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 工单列表 -->
    <div class="table-container" v-loading="loading">
      <el-table :data="tableData" style="width: 100%">
        <el-table-column label="紧急" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.priority === 3" type="danger" effect="dark">非常紧急</el-tag>
            <el-tag v-else-if="row.priority === 2" type="warning">紧急</el-tag>
            <el-tag v-else-if="row.priority === 1" type="info">一般</el-tag>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="工单号" width="180" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            {{ row.formType?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="申请人" width="100" />
        <el-table-column prop="creatorDepartment" label="部门" width="120" />
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="primary" link @click="handleOrder(row)">处理</el-button>
            <el-button v-if="row.status === 2" type="primary" link @click="handleProcess(row)">处理进度</el-button>
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        class="pagination"
        :current-page="queryParams.current"
        :page-size="queryParams.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHandlerOrders } from '@/api/workorder'
import { getFormTypes } from '@/api/common'
import { WORK_ORDER_STATUS, URGENCY_LEVEL } from '@/utils/constants'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const formTypes = ref([])

const queryParams = reactive({
  current: 1,
  size: 10,
  status: null,
  priority: null,
  formTypeId: null,
  keyword: ''
})

onMounted(() => {
  fetchData()
  fetchFormTypes()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getHandlerOrders(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('Failed to fetch orders:', error)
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

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'success', 4: 'success', 5: 'info', 6: 'danger' }
  return types[status] || 'info'
}

const getStatusName = (status) => {
  return WORK_ORDER_STATUS[status]?.name || '未知'
}

const handleQuery = () => {
  queryParams.current = 1
  fetchData()
}

const handleReset = () => {
  queryParams.priority = null
  queryParams.formTypeId = null
  queryParams.keyword = ''
  handleQuery()
}

const handlePageChange = (page) => {
  queryParams.current = page
  fetchData()
}

const handleOrder = (row) => {
  router.push(`/workorder/${row.id}/handle`)
}

const handleProcess = (row) => {
  router.push(`/workorder/${row.id}/handle`)
}

const viewDetail = (row) => {
  router.push(`/application/${row.id}`)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  const second = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}
</script>

<style scoped lang="scss">
.handler-list {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h2 {
      font-size: 20px;
      font-weight: 600;
    }
  }
  
  .filter-card {
    margin-bottom: 20px;
  }
  
  .text-gray {
    color: #909399;
  }
}
</style>
