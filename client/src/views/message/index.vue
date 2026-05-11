<template>
  <div class="message-page page-container">
    <div class="page-header">
      <h2>站内消息</h2>
      <el-button type="primary" link @click="handleMarkAllRead" v-if="messageStore.unreadCount > 0">
        全部标为已读
      </el-button>
    </div>
    
    <el-card>
      <!-- 筛选 -->
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="消息类型">
          <el-select v-model="queryParams.type" placeholder="全部" clearable>
            <el-option label="工单提醒" :value="1" />
            <el-option label="状态变更" :value="2" />
            <el-option label="系统通知" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="阅读状态">
          <el-select v-model="queryParams.isRead" placeholder="全部" clearable>
            <el-option label="未读" :value="false" />
            <el-option label="已读" :value="true" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 消息列表 -->
      <el-table :data="messageStore.messages" style="width: 100%" v-loading="messageStore.loading">
        <el-table-column width="50">
          <template #default="{ row }">
            <el-badge is-dot :hidden="row.isRead" />
          </template>
        </el-table-column>
        <el-table-column prop="typeName" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="relatedOrderNo" label="关联工单" width="180">
          <template #default="{ row }">
            <el-button type="primary" link v-if="row.relatedOrderNo" @click="goToOrder(row)">
              {{ row.relatedOrderNo }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleRead(row)">
              {{ row.isRead ? '查看' : '标为已读' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        class="pagination"
        :current-page="queryParams.current"
        :page-size="queryParams.size"
        :total="messageStore.total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useMessageStore } from '@/stores/message'

const router = useRouter()
const messageStore = useMessageStore()

const queryParams = reactive({
  current: 1,
  size: 10,
  type: null,
  isRead: null
})

onMounted(() => {
  fetchMessages()
})

const fetchMessages = async () => {
  await messageStore.fetchMessages(queryParams)
}

const getTypeTag = (type) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'info' }
  return types[type] || 'info'
}

const handleQuery = () => {
  queryParams.current = 1
  fetchMessages()
}

const handleReset = () => {
  queryParams.type = null
  queryParams.isRead = null
  handleQuery()
}

const handlePageChange = (page) => {
  queryParams.current = page
  fetchMessages()
}

const handleRead = async (row) => {
  if (!row.isRead) {
    await messageStore.markMessageRead(row.id)
  }
  if (row.relatedOrderId) {
    router.push(`/application/${row.relatedOrderId}`)
  }
}

const handleMarkAllRead = async () => {
  await messageStore.markAllMessageRead()
}

const goToOrder = (row) => {
  if (row.relatedOrderId) {
    router.push(`/application/${row.relatedOrderId}`)
  }
}
</script>
