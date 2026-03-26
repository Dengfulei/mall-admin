<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">分类管理</div>
      <el-button v-if="canManage" type="primary" @click="openDialog()">新增分类</el-button>
    </div>

    <el-table :data="tableData">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="parentId" label="父级ID" width="120" />
      <el-table-column prop="level" label="层级" width="100" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column prop="enabled" label="启用" width="100">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button v-if="canManage" link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="canManage" link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="父级">
          <el-select v-model="form.parentId" clearable>
            <el-option v-for="item in tableData" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="层级"><el-input-number v-model="form.level" :min="1" :max="3" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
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
import { ElMessageBox, ElMessage } from 'element-plus'
import { createCategoryApi, deleteCategoryApi, getCategoriesApi, updateCategoryApi } from '../../api/categories'
import { useUserStore } from '../../stores/user'

const dialogVisible = ref(false)
const tableData = ref([])
const userStore = useUserStore()
const canManage = computed(() => userStore.hasPermission('CATEGORY_MANAGE'))

const defaultForm = () => ({
  id: null,
  name: '',
  parentId: null,
  level: 1,
  sortOrder: 0,
  enabled: true
})

const form = reactive(defaultForm())

const resetForm = () => Object.assign(form, defaultForm())

const loadData = async () => {
  tableData.value = await getCategoriesApi()
}

const openDialog = (row) => {
  resetForm()
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

const submitForm = async () => {
  if (form.id) {
    await updateCategoryApi(form.id, form)
  } else {
    await createCategoryApi(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const remove = async (id) => {
  await ElMessageBox.confirm('确认删除该分类吗？', '提示', { type: 'warning' })
  await deleteCategoryApi(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
