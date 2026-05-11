<template>
  <div class="form-container page-container">
    <div class="page-header">
      <el-button @click="goBack">返回</el-button>
      <h2>{{ formTypeName }} - 申请表单</h2>
    </div>
    
    <div class="form-content" v-loading="loading">
      <el-card>
        <el-form
          ref="formRef"
          :model="formData"
          :rules="formRules"
          label-width="120px"
        >
          <el-form-item label="工单标题" prop="title">
            <el-input
              v-model="formData.title"
              placeholder="请输入工单标题（10-100字）"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="紧急程度" prop="urgency">
            <el-radio-group v-model="formData.urgency">
              <el-radio :label="1">一般</el-radio>
              <el-radio :label="2">紧急</el-radio>
              <el-radio :label="3">非常紧急</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="详细描述" prop="content">
            <el-input
              v-model="formData.content"
              type="textarea"
              placeholder="请详细描述您的需求或问题"
              :rows="6"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="附件">
            <el-upload
              action="/api/common/upload"
              :headers="{ Authorization: `Bearer ${token}` }"
              :file-list="fileList"
              :limit="5"
              :on-success="handleUploadSuccess"
              :on-remove="handleUploadRemove"
              list-type="picture-card"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">
              提交申请
            </el-button>
            <el-button @click="goBack">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getFormTypes } from '@/api/common'
import { createOrder } from '@/api/workorder'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const formTypeName = ref('')
const token = localStorage.getItem('token')

const formData = reactive({
  title: '',
  urgency: 1,
  content: ''
})

const attachments = ref([])
const fileList = ref([])

const formRules = {
  title: [
    { required: true, message: '请输入工单标题', trigger: 'blur' },
    { min: 10, max: 100, message: '标题长度为10-100字', trigger: 'blur' }
  ],
  urgency: [
    { required: true, message: '请选择紧急程度', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请填写详细描述', trigger: 'blur' },
    { min: 5, message: '描述至少需要5个字', trigger: 'blur' }
  ]
}

onMounted(() => {
  const typeId = route.params.typeId
  if (typeId) {
    fetchFormType(typeId)
  }
})

const fetchFormType = async (id) => {
  loading.value = true
  try {
    const res = await getFormTypes()
    const types = res.data || []
    const type = types.find(t => t.id === parseInt(id))
    if (type) {
      formTypeName.value = type.name
    }
  } catch (error) {
    console.error('Failed to fetch form type:', error)
  } finally {
    loading.value = false
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200 && response.data) {
    attachments.value.push(response.data.fileUrl)
  }
}

const handleUploadRemove = (file) => {
  const url = file.url || file.response?.data?.fileUrl
  const index = attachments.value.indexOf(url)
  if (index > -1) {
    attachments.value.splice(index, 1)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    submitting.value = true
    
    const res = await createOrder({
      formTypeId: parseInt(route.params.typeId),
      title: formData.title,
      content: formData.content,
      priority: formData.urgency,
      attachments: attachments.value
    })
    
    ElMessage.success('提交成功！')
    
    const action = await ElMessageBox.confirm(
      `工单号：${res.data.orderNo}\n\n是否查看工单详情？`,
      '提交成功',
      {
        confirmButtonText: '查看详情',
        cancelButtonText: '继续申请',
        type: 'success'
      }
    ).catch(() => 'cancel')
    
    if (action === 'confirm') {
      router.push(`/my-applications`)
    } else {
      router.push('/apply')
    }
  } catch (error) {
    if (error !== false) {
      console.error('Submit failed:', error)
      ElMessage.error(error.response?.data?.message || '提交失败，请重试')
    }
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.back()
}
</script>

<style scoped lang="scss">
.form-container {
  .page-header {
    display: flex;
    align-items: center;
    gap: 20px;
    
    h2 {
      font-size: 20px;
      font-weight: 600;
    }
  }
  
  .form-content {
    max-width: 800px;
    margin: 0 auto;
  }
}
</style>
