<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">订单管理</div>
    </div>

    <div class="toolbar">
      <el-input v-model="query.orderNo" placeholder="订单号" clearable />
      <el-select v-model="query.paymentStatus" placeholder="支付状态" clearable>
        <el-option label="未支付" value="UNPAID" />
        <el-option label="已支付" value="PAID" />
      </el-select>
      <el-select v-model="query.deliveryStatus" placeholder="发货状态" clearable>
        <el-option label="待发货" value="PENDING" />
        <el-option label="已发货" value="SHIPPED" />
        <el-option label="已完成" value="RECEIVED" />
      </el-select>
      <el-select v-model="query.sortBy" placeholder="排序字段">
        <el-option label="下单时间" value="orderTime" />
        <el-option label="订单金额" value="amount" />
        <el-option label="商品数量" value="goodsCount" />
      </el-select>
      <el-select v-model="query.sortDirection" placeholder="排序方向">
        <el-option label="降序" value="desc" />
        <el-option label="升序" value="asc" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>

    <el-table :data="tableData.records || []" @sort-change="handleSortChange">
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column prop="buyerName" label="买家" width="100" />
      <el-table-column prop="goodsCount" label="商品数" width="90" sortable="custom" />
      <el-table-column prop="amount" label="订单金额" width="100" sortable="custom" />
      <el-table-column prop="paymentStatus" label="支付状态" width="120" />
      <el-table-column prop="deliveryStatus" label="发货状态" width="120" />
      <el-table-column prop="orderTime" label="下单时间" width="180" sortable="custom" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDetail(row.id)">详情</el-button>
          <el-button v-if="canShip && row.deliveryStatus === 'PENDING'" link type="success" @click="openShip(row)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailVisible" title="订单详情" width="720px">
      <pre class="json-panel">{{ JSON.stringify(currentOrder, null, 2) }}</pre>
    </el-dialog>

    <el-dialog v-model="shipVisible" title="订单发货" width="520px">
      <el-form :model="shipForm" label-width="90px">
        <el-form-item label="物流公司"><el-input v-model="shipForm.logisticsCompany" /></el-form-item>
        <el-form-item label="物流单号"><el-input v-model="shipForm.logisticsNo" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrderDetailApi, getOrdersApi, shipOrderApi } from '../../api/orders'
import { useUserStore } from '../../stores/user'

const tableData = ref({})
const currentOrder = ref({})
const detailVisible = ref(false)
const shipVisible = ref(false)
const shipOrderId = ref(null)
const userStore = useUserStore()
const canShip = computed(() => userStore.hasPermission('ORDER_SHIP'))
const query = reactive({
  orderNo: '',
  paymentStatus: '',
  deliveryStatus: '',
  page: 1,
  size: 10,
  sortBy: 'orderTime',
  sortDirection: 'desc'
})
const shipForm = reactive({
  logisticsCompany: '',
  logisticsNo: ''
})

const loadData = async () => {
  tableData.value = await getOrdersApi(query)
}

const showDetail = async (id) => {
  currentOrder.value = await getOrderDetailApi(id)
  detailVisible.value = true
}

const openShip = (row) => {
  shipOrderId.value = row.id
  shipForm.logisticsCompany = ''
  shipForm.logisticsNo = ''
  shipVisible.value = true
}

const submitShip = async () => {
  await shipOrderApi(shipOrderId.value, shipForm)
  ElMessage.success('发货成功')
  shipVisible.value = false
  loadData()
}

const handleSortChange = ({ prop, order }) => {
  query.sortBy = prop || 'orderTime'
  query.sortDirection = order === 'ascending' ? 'asc' : 'desc'
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.json-panel {
  background: #0f172a;
  color: #e2e8f0;
  padding: 16px;
  border-radius: 12px;
  overflow: auto;
}
</style>
