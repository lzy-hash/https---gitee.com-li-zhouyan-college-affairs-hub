<template>
  <div class="apply-container page-container">
    <div class="page-header">
      <h2>选择申请类型</h2>
    </div>
    
    <el-row :gutter="20" v-loading="loading">
      <el-col :span="6" v-for="item in formTypes" :key="item.id">
        <div class="form-type-card" @click="handleSelect(item)">
          <el-icon class="icon" :size="48"><component :is="getIcon(item.icon)" /></el-icon>
          <div class="name">{{ item.name }}</div>
          <div class="desc">{{ item.description }}</div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getFormTypes } from '@/api/common'

const router = useRouter()
const loading = ref(false)
const formTypes = ref([])

onMounted(() => {
  fetchFormTypes()
})

const fetchFormTypes = async () => {
  loading.value = true
  try {
    const res = await getFormTypes()
    formTypes.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch form types:', error)
  } finally {
    loading.value = false
  }
}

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

const handleSelect = (item) => {
  router.push(`/apply/${item.id}`)
}
</script>

<style scoped lang="scss">
.apply-container {
  .form-type-card {
    background: #fff;
    border-radius: 8px;
    padding: 30px 20px;
    text-align: center;
    cursor: pointer;
    transition: all 0.3s;
    border: 2px solid transparent;
    
    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
      border-color: #409EFF;
    }
    
    .icon {
      color: #409EFF;
      margin-bottom: 16px;
    }
    
    .name {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
    
    .desc {
      font-size: 14px;
      color: #909399;
    }
  }
}
</style>
