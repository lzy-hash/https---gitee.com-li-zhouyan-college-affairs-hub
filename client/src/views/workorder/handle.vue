<template>
  <div class="handle-page page-container" v-loading="loading">
    <div class="page-header">
      <el-button @click="goBack">返回</el-button>
      <h2>工单处理</h2>
    </div>
    
    <el-row :gutter="20">
      <!-- 左侧：工单详情 -->
      <el-col :span="16">
        <el-card>
          <!-- 基本信息 -->
          <div class="section">
            <h3>工单信息</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="工单号">{{ detail.orderNo }}</el-descriptions-item>
              <el-descriptions-item label="类型">{{ detail.formType?.name || '-' }}</el-descriptions-item>
              <el-descriptions-item label="紧急程度">
                <el-tag :type="getUrgencyType(detail.priority)">{{ getUrgencyName(detail.priority) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="申请人">{{ detail.creatorName }}</el-descriptions-item>
              <el-descriptions-item label="部门">{{ detail.creatorDepartment || '-' }}</el-descriptions-item>
              <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
            </el-descriptions>
          </div>
          
          <!-- 工单标题 -->
          <div class="section">
            <h3>工单标题</h3>
            <p class="title">{{ detail.title }}</p>
          </div>
          
          <!-- 工单内容 -->
          <div class="section">
            <h3>详细描述</h3>
            <p class="content">{{ detail.content }}</p>
          </div>
          
          <!-- 附件 -->
          <div class="section" v-if="attachments.length">
            <h3>附件</h3>
            <div class="attachments">
              <el-image
                v-for="(url, index) in attachments"
                :key="index"
                :src="url"
                :preview-src-list="attachments"
                style="width: 100px; height: 100px; margin-right: 10px"
                fit="cover"
              />
            </div>
          </div>
          
          <!-- 处理记录 -->
          <div class="section" v-if="detail.handleRecords && detail.handleRecords.length">
            <h3>处理记录</h3>
            <el-timeline>
              <el-timeline-item
                v-for="record in detail.handleRecords"
                :key="record.id"
                :timestamp="record.createTime"
              >
                <p><strong>{{ record.operatorName }}</strong></p>
                <p class="record-content">{{ record.content }}</p>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧：处理操作 -->
      <el-col :span="8">
        <el-card>
          <h3>处理操作</h3>
          
          <!-- 待受理状态 -->
          <div class="action-buttons" v-if="detail.status === 1">
            <el-button type="primary" size="large" style="width: 100%" @click="showAcceptDialog">
              受理工单
            </el-button>
          </div>
          
          <!-- 处理中状态 -->
          <div class="action-buttons" v-if="detail.status === 2">
            <el-button type="primary" size="large" style="width: 100%" @click="showProcessDialog">
              更新进度
            </el-button>
            <el-button type="success" size="large" style="width: 100%; margin-top: 10px" @click="showCompleteDialog">
              完成工单
            </el-button>
          </div>
          
          <!-- 已完成状态 -->
          <div class="completed-info" v-if="detail.status === 4">
            <el-result
              icon="success"
              title="工单已完成"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 受理对话框 -->
    <el-dialog v-model="acceptDialogVisible" title="受理工单" width="500px">
      <el-form :model="acceptForm">
        <el-form-item label="受理说明">
          <el-input v-model="acceptForm.content" type="textarea" :rows="3" placeholder="请输入受理说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="acceptDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAccept" :loading="actionLoading">确认受理</el-button>
      </template>
    </el-dialog>
    
    <!-- 更新进度对话框 -->
    <el-dialog v-model="processDialogVisible" title="更新处理进度" width="500px">
      <el-form :model="processForm">
        <el-form-item label="进度说明">
          <el-input v-model="processForm.content" type="textarea" :rows="4" placeholder="请输入当前处理进度" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleProcess" :loading="actionLoading">提交</el-button>
      </template>
    </el-dialog>
    
    <!-- 完成工单对话框 -->
    <el-dialog v-model="completeDialogVisible" title="完成工单" width="500px">
      <el-form :model="completeForm">
        <el-form-item label="处理结果">
          <el-input v-model="completeForm.content" type="textarea" :rows="4" placeholder="请输入处理结果说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="success" @click="handleComplete" :loading="actionLoading">确认完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderDetail, acceptOrder, processOrder, completeOrder } from '@/api/workorder'
import { WORK_ORDER_STATUS, URGENCY_LEVEL } from '@/utils/constants'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const actionLoading = ref(false)
const detail = ref({})

// 对话框状态
const acceptDialogVisible = ref(false)
const processDialogVisible = ref(false)
const completeDialogVisible = ref(false)

// 表单数据
const acceptForm = reactive({ content: '' })
const processForm = reactive({ content: '' })
const completeForm = reactive({ content: '' })

const attachments = computed(() => {
  if (!detail.value.attachments) return []
  try {
    const att = JSON.parse(detail.value.attachments)
    return Array.isArray(att) ? att : []
  } catch {
    return []
  }
})

onMounted(() => {
  fetchDetail()
})

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.id)
    detail.value = res.data || {}
  } catch (error) {
    console.error('Failed to fetch order detail:', error)
  } finally {
    loading.value = false
  }
}

const getUrgencyType = (priority) => {
  const types = { 1: 'info', 2: 'warning', 3: 'danger' }
  return types[priority] || 'info'
}

const getUrgencyName = (priority) => {
  return URGENCY_LEVEL[priority]?.name || '一般'
}

const goBack = () => {
  router.push('/workorders')
}

const showAcceptDialog = () => {
  acceptForm.content = ''
  acceptDialogVisible.value = true
}

const showProcessDialog = () => {
  processForm.content = ''
  processDialogVisible.value = true
}

const showCompleteDialog = () => {
  completeForm.content = ''
  completeDialogVisible.value = true
}

const handleAccept = async () => {
  actionLoading.value = true
  try {
    await acceptOrder({ workOrderId: route.params.id, ...acceptForm })
    ElMessage.success('受理成功')
    acceptDialogVisible.value = false
    fetchDetail()
  } catch (error) {
    console.error('Accept failed:', error)
  } finally {
    actionLoading.value = false
  }
}

const handleProcess = async () => {
  if (!processForm.content) {
    ElMessage.error('请输入进度说明')
    return
  }
  actionLoading.value = true
  try {
    await processOrder({ workOrderId: route.params.id, ...processForm })
    ElMessage.success('进度已更新')
    processDialogVisible.value = false
    fetchDetail()
  } catch (error) {
    console.error('Process failed:', error)
  } finally {
    actionLoading.value = false
  }
}

const handleComplete = async () => {
  if (!completeForm.content) {
    ElMessage.error('请输入处理结果')
    return
  }
  actionLoading.value = true
  try {
    await completeOrder({ workOrderId: route.params.id, ...completeForm })
    ElMessage.success('工单已完成')
    completeDialogVisible.value = false
    router.push('/workorders')
  } catch (error) {
    console.error('Complete failed:', error)
  } finally {
    actionLoading.value = false
  }
}
</script>

<style scoped lang="scss">
.handle-page {
  .page-header {
    display: flex;
    align-items: center;
    gap: 20px;
    margin-bottom: 20px;
    
    h2 {
      font-size: 20px;
      font-weight: 600;
    }
  }
  
  .section {
    margin-bottom: 24px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 1px solid #ebeef5;
    }
    
    .title {
      font-size: 16px;
      color: #303133;
    }
    
    .attachments {
      margin-top: 16px;
      
      h4 {
        font-size: 14px;
        margin-bottom: 10px;
      }
    }
    
    .record-content {
      color: #606266;
      margin-top: 8px;
    }
  }
  
  .action-buttons {
    padding: 10px 0;
  }
}
</style>
