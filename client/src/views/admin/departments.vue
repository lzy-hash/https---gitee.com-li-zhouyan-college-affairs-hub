<template>
  <div class="departments-page page-container">
    <div class="page-header">
      <h2>部门管理</h2>
      <el-button type="primary" @click="showAddDialog(null)">新增部门</el-button>
    </div>
    
    <el-card>
      <el-table :data="tableData" row-key="id" default-expand-all>
        <el-table-column prop="name" label="部门名称" />
        <el-table-column prop="code" label="部门编码" width="150" />
        <el-table-column prop="leaderName" label="负责人" width="120" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showAddDialog(row.id)">新增子部门</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级部门">
          <el-select v-model="form.parentId" placeholder="顶级部门" clearable style="width: 100%">
            <el-option
              v-for="item in flatDepartments"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="部门编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入部门编码" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="form.leaderId" placeholder="请选择负责人" clearable style="width: 100%">
            <el-option
              v-for="item in users"
              :key="item.id"
              :label="item.realName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { getDepartments, createDepartment, updateDepartment, deleteDepartment, getUsers } from '@/api/admin'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const users = ref([])
const formRef = ref(null)
const flatDepartments = computed(() => flattenTree(tableData.value))

const form = reactive({
  id: null,
  parentId: 0,
  name: '',
  code: '',
  leaderId: null,
  sortOrder: 0,
  status: 1
})

const dialogTitle = computed(() => form.id ? '编辑部门' : '新增部门')

const rules = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入部门编码', trigger: 'blur' }]
}

onMounted(() => {
  fetchData()
  fetchUsers()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDepartments()
    tableData.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch departments:', error)
  } finally {
    loading.value = false
  }
}

const fetchUsers = async () => {
  try {
    const res = await getUsers({ size: 1000 })
    users.value = res.data.records || []
  } catch (error) {
    console.error('Failed to fetch users:', error)
  }
}

const flattenTree = (data, result = []) => {
  data.forEach(item => {
    result.push({ id: item.id, name: item.name })
    if (item.children?.length) {
      flattenTree(item.children, result)
    }
  })
  return result
}

const showAddDialog = (parentId) => {
  Object.assign(form, {
    id: null, parentId: parentId || 0, name: '', code: '',
    leaderId: null, sortOrder: 0, status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id, parentId: row.parentId, name: row.name, code: row.code,
    leaderId: row.leaderId, sortOrder: row.sortOrder, status: row.status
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
        await updateDepartment(form.id, form)
        ElMessage.success('修改成功')
      } else {
        await createDepartment(form)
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
  if (row.children?.length) {
    ElMessage.warning('请先删除子部门')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除部门 ${row.name} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteDepartment(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    // 取消
  }
}
</script>
