<template>
  <div class="settings-grid">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">系统配置</div>
      </div>
      <el-table :data="configs">
        <el-table-column prop="configKey" label="配置键" width="180" />
        <el-table-column prop="configValue" label="配置值">
          <template #default="{ row }">
            <el-input v-model="row.configValue" />
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="canEditConfig" link type="primary" @click="saveConfig(row)">保存</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="page-title">操作日志</div>
      </div>
      <div class="toolbar">
        <el-input v-model="logQuery.username" placeholder="按操作人筛选" clearable />
        <el-select v-model="logQuery.sortBy" placeholder="排序字段">
          <el-option label="时间" value="createdAt" />
          <el-option label="操作人" value="username" />
          <el-option label="类型" value="operationType" />
        </el-select>
        <el-select v-model="logQuery.sortDirection" placeholder="排序方向">
          <el-option label="降序" value="desc" />
          <el-option label="升序" value="asc" />
        </el-select>
        <el-button type="primary" @click="loadLogs">查询</el-button>
      </div>
      <el-table :data="logs">
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="operationType" label="类型" width="160" />
        <el-table-column prop="action" label="操作内容" />
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigsApi, getLogsApi, saveConfigApi } from '../../api/system'
import { useUserStore } from '../../stores/user'

const configs = ref([])
const logs = ref([])
const userStore = useUserStore()
const canEditConfig = computed(() => userStore.hasPermission('SYSTEM_CONFIG_EDIT'))
const logQuery = reactive({ username: '', sortBy: 'createdAt', sortDirection: 'desc' })

const loadConfigs = async () => {
  configs.value = await getConfigsApi()
}

const loadLogs = async () => {
  logs.value = await getLogsApi(logQuery)
}

const saveConfig = async (row) => {
  await saveConfigApi({
    key: row.configKey,
    value: row.configValue,
    description: row.description
  })
  ElMessage.success('配置已保存')
  loadConfigs()
}

onMounted(async () => {
  await loadConfigs()
  await loadLogs()
})
</script>

<style scoped lang="scss">
.settings-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}
</style>
