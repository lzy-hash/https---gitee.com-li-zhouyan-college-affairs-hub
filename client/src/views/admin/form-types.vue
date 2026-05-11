<template>
  <div class="form-types-page page-container">
    <div class="page-header">
      <h2>表单类型管理</h2>
      <el-button type="primary" @click="showAddDialog">新增类型</el-button>
    </div>
    
    <div class="table-container" v-loading="loading">
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="name" label="类型名称" width="150" />
        <el-table-column prop="code" label="类型编码" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="defaultHandlerDeptName" label="默认处理部门" width="150" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="类型名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入类型名称" />
        </el-form-item>
        <el-form-item label="类型编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入类型编码" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="默认处理部门">
          <el-select v-model="form.defaultHandlerDeptId" placeholder="请选择部门" clearable style="width: 100%">
            <el-option
              v-for="item in departments"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminFormTypes, createFormType, updateFormType, deleteFormType, getDepartments } from '@/api/admin'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const departments = ref([])
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  code: '',
  description: '',
  icon: '',
  defaultHandlerDeptId: null,
  status: 1,
  formConfig: { fields: [] },
  workflowConfig: { rules: [] }
})

const dialogTitle = computed(() => form.id ? '编辑类型' : '新增类型')

const rules = {
  name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入类型编码', trigger: 'blur' }]
}

onMounted(() => {
  fetchData()
  fetchDepartments()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminFormTypes()
    tableData.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch form types:', error)
  } finally {
    loading.value = false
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

const showAddDialog = () => {
  Object.assign(form, {
    id: null, name: '', code: '', description: '', icon: '',
    defaultHandlerDeptId: null, status: 1, formConfig: { fields: [] },
    workflowConfig: { rules: [] }
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id, name: row.name, code: row.code, description: row.description,
    icon: row.icon, defaultHandlerDeptId: row.defaultHandlerDeptId,
    status: row.status, formConfig: row.formConfig || { fields: [] },
    workflowConfig: row.workflowConfig || { rules: [] }
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      if (form.id) {
        await updateFormType(form.id, form)
        ElMessage.success('修改成功')
      } else {
        await createFormType(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error('Submit failed:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除类型 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteFormType(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    // 取消
  }
}
</script>
