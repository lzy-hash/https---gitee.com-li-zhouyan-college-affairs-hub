<template>
  <div class="admin-orders page-container">
    <div class="page-header">
      <h2>工单管理</h2>
      <el-button type="success" @click="handleExport">导出Excel</el-button>
    </div>
    
    <!-- 筛选 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="待受理" :value="1" />
            <el-option label="处理中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已评价" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.formTypeId" placeholder="全部" clearable>
            <el-option
              v-for="item in formTypes"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="queryParams.deptId" placeholder="全部" clearable>
            <el-option
              v-for="item in departments"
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
        <el-table-column prop="orderNo" label="工单号" width="180" />
        <el-table-column prop="formTypeName" label="类型" width="120" />
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="urgencyName" label="紧急程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getUrgencyType(row.urgency)" size="small">
              {{ row.urgencyName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="handlerDeptName" label="处理部门" width="120" />
        <el-table-column prop="handlerName" label="处理人" width="100" />
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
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
import { getAdminOrders, exportOrders } from '@/api/admin'
import { getFormTypes } from '@/api/common'
import { getDepartments } from '@/api/admin'
import { WORK_ORDER_STATUS, URGENCY_LEVEL } from '@/utils/constants'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const formTypes = ref([])
const departments = ref([])

const queryParams = reactive({
  current: 1,
  size: 10,
  status: null,
  formTypeId: null,
  deptId: null,
  keyword: ''
})

onMounted(() => {
  fetchData()
  fetchFormTypes()
  fetchDepartments()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminOrders(queryParams)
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

const fetchDepartments = async () => {
  try {
    const res = await getDepartments()
    departments.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch departments:', error)
  }
}

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: '', 3: 'success', 4: 'info', 5: 'info', 6: 'danger' }
  return types[status] || 'info'
}

const getUrgencyType = (urgency) => {
  const types = { 1: 'info', 2: 'warning', 3: 'danger' }
  return types[urgency] || 'info'
}

const handleQuery = () => {
  queryParams.current = 1
  fetchData()
}

const handleReset = () => {
  queryParams.status = null
  queryParams.formTypeId = null
  queryParams.deptId = null
  queryParams.keyword = ''
  handleQuery()
}

const handlePageChange = (page) => {
  queryParams.current = page
  fetchData()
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

const handleExport = async () => {
  try {
    const res = await exportOrders(queryParams)
    const blob = new Blob([res], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `工单列表_${new Date().toISOString().split('T')[0]}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('Export failed:', error)
  }
}
</script>
