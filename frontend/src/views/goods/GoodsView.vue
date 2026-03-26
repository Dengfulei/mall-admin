<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">商品管理</div>
      <el-button v-if="canCreate" type="primary" @click="openDialog()">新增商品</el-button>
    </div>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="商品名称" clearable />
      <el-select v-model="query.categoryId" placeholder="商品分类" clearable>
        <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="商品状态" clearable>
        <el-option label="待审核" value="PENDING_REVIEW" />
        <el-option label="已上架" value="ON_SALE" />
        <el-option label="已下架" value="OFF_SALE" />
        <el-option label="已驳回" value="REJECTED" />
      </el-select>
      <el-select v-model="query.sortBy" placeholder="排序字段">
        <el-option label="创建时间" value="createdAt" />
        <el-option label="售价" value="salePrice" />
        <el-option label="库存" value="stock" />
        <el-option label="名称" value="name" />
      </el-select>
      <el-select v-model="query.sortDirection" placeholder="排序方向">
        <el-option label="降序" value="desc" />
        <el-option label="升序" value="asc" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>

    <el-table :data="tableData.records || []" @sort-change="handleSortChange">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="商品名称" min-width="180" />
      <el-table-column prop="salePrice" label="售价" width="120" sortable="custom" />
      <el-table-column prop="stock" label="库存" width="100" sortable="custom" />
      <el-table-column prop="status" label="状态" width="140">
        <template #default="{ row }">
          <el-tag :type="statusTag[row.status] || 'info'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" sortable="custom" />
      <el-table-column label="操作" width="320" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEdit" link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="canPublish" link type="success" @click="toggleStatus(row.id)">上下架</el-button>
          <el-button v-if="canReview" link type="warning" @click="review(row, true)">通过</el-button>
          <el-button v-if="canReview" link type="danger" @click="review(row, false)">驳回</el-button>
          <el-button v-if="canDelete" link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      style="margin-top: 16px"
      background
      layout="total, prev, pager, next"
      :current-page="query.page"
      :page-size="query.size"
      :total="tableData.total || 0"
      @current-change="handlePageChange"
    />

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '新增商品'" width="720px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="主图">
          <div class="upload-row">
            <el-input v-model="form.mainImage" placeholder="图片 URL" />
            <el-upload :show-file-list="false" :http-request="handleMainImageUpload" accept="image/*">
              <el-button v-if="canUpload" type="primary" plain>上传图片</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="图册"><el-input v-model="form.galleryImages" type="textarea" placeholder='JSON 数组，例如 ["url1","url2"]' /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" rows="3" /></el-form-item>
        <el-form-item label="售价"><el-input-number v-model="form.salePrice" :min="0" /></el-form-item>
        <el-form-item label="市场价"><el-input-number v-model="form.marketPrice" :min="0" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="预警库存"><el-input-number v-model="form.warningStock" :min="0" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="属性"><el-input v-model="form.attributes" type="textarea" placeholder='JSON 对象，例如 {"颜色":["白色"]}' /></el-form-item>
        <el-form-item label="标签"><el-input v-model="form.tags" placeholder="新品,热销" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="待审核" value="PENDING_REVIEW" />
            <el-option label="已上架" value="ON_SALE" />
            <el-option label="已下架" value="OFF_SALE" />
          </el-select>
        </el-form-item>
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
import { createGoodsApi, deleteGoodsApi, getGoodsApi, reviewGoodsApi, toggleGoodsStatusApi, updateGoodsApi } from '../../api/goods'
import { getCategoriesApi } from '../../api/categories'
import { uploadFileApi } from '../../api/files'
import { useUserStore } from '../../stores/user'

const statusTag = {
  PENDING_REVIEW: 'warning',
  ON_SALE: 'success',
  OFF_SALE: 'info',
  REJECTED: 'danger'
}

const dialogVisible = ref(false)
const categories = ref([])
const tableData = ref({})
const userStore = useUserStore()
const query = reactive({
  keyword: '',
  categoryId: '',
  status: '',
  page: 1,
  size: 10,
  sortBy: 'createdAt',
  sortDirection: 'desc'
})

const createDefaultForm = () => ({
  id: null,
  name: '',
  mainImage: '',
  galleryImages: '[]',
  description: '',
  salePrice: 0,
  marketPrice: 0,
  stock: 0,
  warningStock: 0,
  categoryId: null,
  attributes: '{}',
  tags: '',
  status: 'PENDING_REVIEW'
})

const form = reactive(createDefaultForm())
const canCreate = computed(() => userStore.hasPermission('GOODS_CREATE'))
const canEdit = computed(() => userStore.hasPermission('GOODS_EDIT'))
const canDelete = computed(() => userStore.hasPermission('GOODS_DELETE'))
const canReview = computed(() => userStore.hasPermission('GOODS_REVIEW'))
const canPublish = computed(() => userStore.hasPermission('GOODS_PUBLISH'))
const canUpload = computed(() => userStore.hasPermission('FILE_UPLOAD'))

const resetForm = () => Object.assign(form, createDefaultForm())

const loadCategories = async () => {
  categories.value = await getCategoriesApi()
}

const loadData = async () => {
  tableData.value = await getGoodsApi(query)
}

const openDialog = (row) => {
  resetForm()
  if (row) {
    Object.assign(form, row)
  }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (form.id) {
    await updateGoodsApi(form.id, form)
  } else {
    await createGoodsApi(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const remove = async (id) => {
  await ElMessageBox.confirm('确认删除该商品吗？', '提示', { type: 'warning' })
  await deleteGoodsApi(id)
  ElMessage.success('删除成功')
  loadData()
}

const review = async (row, approved) => {
  const rejectReason = approved ? '' : '信息不完整，请补充后重新提交'
  await reviewGoodsApi(row.id, { approved, rejectReason })
  ElMessage.success(approved ? '审核通过' : '已驳回')
  loadData()
}

const toggleStatus = async (id) => {
  await toggleGoodsStatusApi(id)
  ElMessage.success('状态已更新')
  loadData()
}

const handlePageChange = (page) => {
  query.page = page
  loadData()
}

const handleSortChange = ({ prop, order }) => {
  if (!prop || !order) {
    query.sortBy = 'createdAt'
    query.sortDirection = 'desc'
  } else {
    query.sortBy = prop
    query.sortDirection = order === 'ascending' ? 'asc' : 'desc'
  }
  loadData()
}

const handleMainImageUpload = async ({ file }) => {
  const result = await uploadFileApi(file)
  form.mainImage = result.url
  ElMessage.success('主图上传成功')
}

onMounted(async () => {
  await loadCategories()
  await loadData()
})
</script>

<style scoped lang="scss">
.upload-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.upload-row .el-input {
  flex: 1;
}
</style>
