<template>
  <div class="order-detail page-container" v-loading="loading">
    <div class="page-header">
      <el-button @click="goBack">返回</el-button>
      <h2>工单详情</h2>
      <div class="header-actions">
        <el-button v-if="detail.status === 1" type="danger" @click="handleCancel">取消工单</el-button>
        <el-button v-if="detail.status === 4" type="primary" @click="showReviewDialog = true">评价</el-button>
      </div>
    </div>
    
    <el-card v-if="detail.id">
      <!-- 工单基本信息 -->
      <div class="detail-section">
        <h3>基本信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="工单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="工单类型">{{ detail.formType?.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="紧急程度">
            <el-tag :type="getUrgencyType(detail.priority)">
              {{ getUrgencyName(detail.priority) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请人">{{ detail.creatorName }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(detail.status)">
              {{ getStatusName(detail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前处理人">{{ detail.currentHandlerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
        </el-descriptions>
      </div>
      
      <!-- 工单标题 -->
      <div class="detail-section">
        <h3>工单标题</h3>
        <p class="title">{{ detail.title }}</p>
      </div>
      
      <!-- 工单内容 -->
      <div class="detail-section">
        <h3>详细描述</h3>
        <p class="content">{{ detail.content }}</p>
      </div>
      
      <!-- 附件 -->
      <div class="detail-section" v-if="attachments.length">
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
      <div class="detail-section" v-if="detail.handleRecords && detail.handleRecords.length">
        <h3>处理记录</h3>
        <el-timeline>
          <el-timeline-item
            v-for="record in detail.handleRecords"
            :key="record.id"
            :timestamp="record.createTime"
          >
            <p>
              <strong>{{ record.operatorName }}</strong>
            </p>
            <p class="record-content">{{ record.content }}</p>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>
    
    <!-- 评价对话框 -->
    <el-dialog v-model="showReviewDialog" title="评价工单" width="500px">
      <el-form ref="reviewFormRef" :model="reviewForm" :rules="reviewRules">
        <el-form-item label="服务评分" prop="score">
          <el-rate v-model="reviewForm.score" show-text />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="请分享您的宝贵意见（可选）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="handleReview" :loading="reviewLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, cancelOrder, reviewOrder } from '@/api/workorder'
import { WORK_ORDER_STATUS, URGENCY_LEVEL } from '@/utils/constants'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const reviewLoading = ref(false)
const showReviewDialog = ref(false)
const detail = ref({})
const reviewFormRef = ref(null)

const reviewForm = reactive({
  score: 5,
  content: ''
})

const reviewRules = {
  score: [{ required: true, message: '请选择评分', trigger: 'change' }]
}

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

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: 'primary', 3: 'success', 4: 'success', 5: 'info', 6: 'danger' }
  return types[status] || 'info'
}

const getStatusName = (status) => {
  return WORK_ORDER_STATUS[status]?.name || '未知'
}

const getUrgencyType = (priority) => {
  const types = { 1: 'info', 2: 'warning', 3: 'danger' }
  return types[priority] || 'info'
}

const getUrgencyName = (priority) => {
  return URGENCY_LEVEL[priority]?.name || '一般'
}

const goBack = () => {
  router.back()
}

const handleCancel = async () => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消工单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputType: 'textarea'
    })
    
    await cancelOrder({ workOrderId: route.params.id, reason })
    ElMessage.success('工单已取消')
    fetchDetail()
  } catch (e) {
    // 取消
  }
}

const handleReview = async () => {
  if (!reviewFormRef.value) return
  
  await reviewFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    reviewLoading.value = true
    try {
      await reviewOrder({
        workOrderId: route.params.id,
        score: reviewForm.score,
        content: reviewForm.content
      })
      ElMessage.success('评价成功')
      showReviewDialog.value = false
      fetchDetail()
    } catch (error) {
      console.error('Review failed:', error)
    } finally {
      reviewLoading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.order-detail {
  .page-header {
    display: flex;
    align-items: center;
    gap: 20px;
    
    h2 {
      font-size: 20px;
      font-weight: 600;
    }
    
    .header-actions {
      margin-left: auto;
    }
  }
  
  .detail-section {
    margin-bottom: 30px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
      padding-bottom: 10px;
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
    
    .review-info {
      padding: 16px;
      background: #f5f7fa;
      border-radius: 8px;
      
      .review-content {
        margin: 12px 0;
        color: #606266;
      }
      
      .review-meta {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}
</style>
