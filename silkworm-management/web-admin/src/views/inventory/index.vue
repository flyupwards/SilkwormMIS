<template>
  <div class="page-container">
    <div class="page-header">
      <h3>库存管理</h3>
      <el-tag type="warning" effect="dark" v-if="warningCount > 0">
        <el-icon><Warning /></el-icon>
        库存预警：{{ warningCount }} 项
      </el-tag>
    </div>
    
    <div class="search-bar">
      <el-input v-model="queryParams.keyword" placeholder="批次号/品系名称" clearable style="width: 240px" @keyup.enter="loadData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="queryParams.warehouseId" placeholder="仓库" clearable style="width: 160px" @change="loadData">
        <el-option v-for="w in warehouseList" :key="w.id" :label="w.warehouseName" :value="w.id" />
      </el-select>
      <el-select v-model="queryParams.productType" placeholder="产品类型" clearable style="width: 140px" @change="loadData">
        <el-option label="蚕卵" value="egg" />
        <el-option label="蚕茧" value="cocoon" />
        <el-option label="蚕丝" value="silk" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
      <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
    </div>
    
    <div class="table-wrapper">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="batchNo" label="批次号" width="140" />
        <el-table-column prop="strainName" label="品系名称" width="130" />
        <el-table-column prop="productType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ getProductType(row.productType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="quantity" label="库存数量" width="110">
          <template #default="{ row }">
            <span :class="{ 'warning-text': row.quantity <= row.warnQuantity }">
              {{ row.quantity }} {{ row.unit }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="warnQuantity" label="预警值" width="90" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="location" label="库位" width="80" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">调整</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Warning, Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const warningCount = ref(0)
const warehouseList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  warehouseId: '',
  productType: ''
})

const getProductType = (type) => {
  const map = { egg: '蚕卵', cocoon: '蚕茧', silk: '蚕丝' }
  return map[type] || type
}

const getStatusLabel = (status) => {
  const map = { normal: '正常', warning: '预警', shortage: '缺货', expired: '过期' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { normal: 'success', warning: 'warning', shortage: 'danger', expired: 'info' }
  return map[status] || ''
}

const loadWarehouseList = async () => {
  try {
    const res = await request.get('/warehouse/list')
    warehouseList.value = res.data || []
  } catch (e) { console.log(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/inventory/page', { params: queryParams })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const loadWarningCount = async () => {
  try {
    const res = await request.get('/inventory/warning')
    warningCount.value = (res.data || []).length
  } catch (e) { console.log(e) }
}

const resetQuery = () => {
  Object.assign(queryParams, { keyword: '', warehouseId: '', productType: '', pageNum: 1 })
  loadData()
}

const handleEdit = (row) => {
  console.log('edit', row)
}

onMounted(() => {
  loadWarehouseList()
  loadData()
  loadWarningCount()
})
</script>

<style scoped lang="scss">
.page-container {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; h3 { margin: 0; font-size: 18px; } }
  .search-bar { background: #fff; padding: 16px; border-radius: 8px; margin-bottom: 16px; display: flex; gap: 12px; flex-wrap: wrap; }
  .table-wrapper { background: #fff; padding: 16px; border-radius: 8px; }
  .pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
  .warning-text { color: #f56c6c; font-weight: bold; }
}
</style>
