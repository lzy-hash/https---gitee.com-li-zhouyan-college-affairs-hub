<template>
  <div class="roles-page page-container">
    <div class="page-header">
      <h2>角色管理</h2>
    </div>
    
    <el-card v-loading="loading">
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="name" label="角色名称" width="150" />
        <el-table-column prop="code" label="角色编码" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showPermissionDialog(row)">权限配置</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 权限配置对话框 -->
    <el-dialog v-model="permissionDialogVisible" title="权限配置" width="600px">
      <el-form :model="permissionForm">
        <el-form-item label="角色">
          <el-tag>{{ currentRole?.name }}</el-tag>
        </el-form-item>
        <el-form-item label="权限列表">
          <el-checkbox-group v-model="permissionForm.permissions">
            <el-row>
              <el-col :span="8" v-for="perm in allPermissions" :key="perm.code">
                <el-checkbox :label="perm.code">{{ perm.name }}</el-checkbox>
              </el-col>
            </el-row>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePermissions" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getRoles, getRoleDetail, updateRolePermissions } from '@/api/admin'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const permissionDialogVisible = ref(false)
const tableData = ref([])
const currentRole = ref(null)

const permissionForm = reactive({
  permissions: []
})

const allPermissions = [
  { code: 'workorder:create', name: '创建工单' },
  { code: 'workorder:view', name: '查看自己的工单' },
  { code: 'workorder:view_all', name: '查看所有工单' },
  { code: 'workorder:cancel', name: '取消工单' },
  { code: 'workorder:review', name: '评价工单' },
  { code: 'handler:view', name: '查看待处理工单' },
  { code: 'handler:accept', name: '受理工单' },
  { code: 'handler:reject', name: '拒绝工单' },
  { code: 'handler:process', name: '更新处理进度' },
  { code: 'handler:complete', name: '完成工单' },
  { code: 'handler:transfer', name: '转交工单' },
  { code: 'admin:user', name: '用户管理' },
  { code: 'admin:dept', name: '部门管理' },
  { code: 'admin:role', name: '角色管理' },
  { code: 'admin:form', name: '表单配置' },
  { code: 'admin:order', name: '工单管理' },
  { code: 'admin:announce', name: '公告管理' },
  { code: 'admin:review', name: '评价查看' },
  { code: 'admin:stat', name: '统计数据' },
  { code: 'admin:config', name: '系统配置' }
]

onMounted(() => {
  fetchData()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getRoles()
    tableData.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch roles:', error)
  } finally {
    loading.value = false
  }
}

const showPermissionDialog = async (row) => {
  currentRole.value = row
  try {
    const res = await getRoleDetail(row.id)
    permissionForm.permissions = res.data.permissions || []
    permissionDialogVisible.value = true
  } catch (error) {
    console.error('Failed to fetch role detail:', error)
  }
}

const handleSavePermissions = async () => {
  submitLoading.value = true
  try {
    await updateRolePermissions(currentRole.value.id, {
      permissions: permissionForm.permissions
    })
    ElMessage.success('保存成功')
    permissionDialogVisible.value = false
  } catch (error) {
    console.error('Save failed:', error)
  } finally {
    submitLoading.value = false
  }
}
</script>
