<template>
  <div class="reviews-page page-container">
    <div class="page-header">
      <h2>评价管理</h2>
    </div>
    
    <!-- 统计信息 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-label">平均评分</div>
          <div class="stat-value">
            <el-rate v-model="avgRating" disabled show-score />
          </div>
        </div>
      </el-col>
      <el-col :span="18">
        <div class="stat-card">
          <div class="stat-label">评分分布</div>
          <div class="rating-dist">
            <div v-for="i in 5" :key="i" class="rating-item">
              <span>{{ 6 - i }}星</span>
              <el-progress :percentage="ratingDist[6 - i] || 0" :stroke-width="12" />
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 筛选 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="评分">
          <el-select v-model="queryParams.rating" placeholder="全部" clearable>
            <el-option label="5星" :value="5" />
            <el-option label="4星" :value="4" />
            <el-option label="3星" :value="3" />
            <el-option label="2星" :value="2" />
            <el-option label="1星" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 评价列表 -->
    <div class="table-container" v-loading="loading">
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="orderNo" label="工单号" width="180" />
        <el-table-column prop="formTypeName" label="类型" width="120" />
        <el-table-column prop="creatorName" label="申请人" width="100" />
        <el-table-column prop="currentHandlerName" label="处理人" width="100" />
        <el-table-column label="评分" width="120">
          <template #default="{ row }">
            <el-rate v-model="row.score" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="evaluation" label="评价内容" show-overflow-tooltip />
        <el-table-column prop="evaluationTime" label="评价时间" width="160" />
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
import { getReviews } from '@/api/admin'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const avgRating = ref(0)
const ratingDist = reactive({ 1: 0, 2: 0, 3: 0, 4: 0, 5: 0 })

const queryParams = reactive({
  current: 1,
  size: 10,
  rating: null
})

onMounted(() => {
  fetchData()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getReviews(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
    avgRating.value = res.data.avgRating || 0
    
    // 更新评分分布
    const dist = res.data.ratingDistribution || {}
    const totalCount = Object.values(dist).reduce((sum, val) => sum + val, 0)
    for (let i = 1; i <= 5; i++) {
      ratingDist[i] = totalCount > 0 ? Math.round((dist[i] || 0) / totalCount * 100) : 0
    }
  } catch (error) {
    console.error('Failed to fetch reviews:', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.current = 1
  fetchData()
}

const handleReset = () => {
  queryParams.rating = null
  handleQuery()
}

const handlePageChange = (page) => {
  queryParams.current = page
  fetchData()
}
</script>

<style scoped lang="scss">
.reviews-page {
  .stats-row {
    margin-bottom: 20px;
  }
  
  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    
    .stat-label {
      font-size: 14px;
      color: #909399;
      margin-bottom: 12px;
    }
    
    .stat-value {
      font-size: 24px;
    }
    
    .rating-dist {
      display: flex;
      align-items: center;
      
      .rating-item {
        flex: 1;
        display: flex;
        align-items: center;
        margin-right: 20px;
        
        span {
          width: 40px;
          font-size: 12px;
          color: #606266;
        }
        
        .el-progress {
          flex: 1;
        }
      }
    }
  }
  
  .filter-card {
    margin-bottom: 20px;
  }
}
</style>
