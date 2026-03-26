<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">用户管理</div>
      <el-button v-if="canManage" type="primary" @click="openDialog()">新增用户</el-button>
    </div>

    <el-table :data="tableData">
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="role" label="角色" />
      <el-table-column prop="enabled" label="状态">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'danger'">{{ row.enabled ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button v-if="canManage" link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="canManage" link type="warning" @click="toggleStatus(row.id)">启停</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户名"><el-input v-model="form.username" :disabled="Boolean(form.id)" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="商品管理员" value="PRODUCT_MANAGER" />
            <el-option label="运营" value="OPERATOR" />
            <el-option label="仓库" value="WAREHOUSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createUserApi, getUsersApi, toggleUserApi, updateUserApi } from '../../api/users'
import { useUserStore } from '../../stores/user'

const tableData = ref([])
const dialogVisible = ref(false)
const userStore = useUserStore()
const canManage = computed(() => userStore.hasPermission('USER_MANAGE'))

const defaultForm = () => ({
  id: null,
  username: '',
  password: '',
  realName: '',
  role: 'OPERATOR',
  enabled: true
})

const form = reactive(defaultForm())

const resetForm = () => Object.assign(form, defaultForm())

const loadData = async () => {
  tableData.value = await getUsersApi()
}

const openDialog = (row) => {
  resetForm()
  if (row) Object.assign(form, row, { password: '' })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (form.id) {
    await updateUserApi(form.id, form)
  } else {
    await createUserApi(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const toggleStatus = async (id) => {
  await toggleUserApi(id)
  ElMessage.success('状态已更新')
  loadData()
}

onMounted(loadData)
</script>
