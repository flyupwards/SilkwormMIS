<template>
  <div class="page-container">
    <div class="page-header">
      <h3>繁育批次管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增批次</el-button>
    </div>
    
    <div class="search-bar">
      <el-input v-model="queryParams.keyword" placeholder="批次号/品系名称" clearable style="width: 240px" @keyup.enter="loadData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px" @change="loadData">
        <el-option label="繁育中" value="breeding" />
        <el-option label="已完成" value="completed" />
        <el-option label="异常" value="abnormal" />
      </el-select>
      <el-select v-model="queryParams.growthStage" placeholder="生长阶段" clearable style="width: 140px" @change="loadData">
        <el-option label="蚕卵" value="egg" />
        <el-option label="1龄" value="instar1" />
        <el-option label="2龄" value="instar2" />
        <el-option label="3龄" value="instar3" />
        <el-option label="4龄" value="instar4" />
        <el-option label="5龄" value="instar5" />
        <el-option label="蚕茧" value="cocoon" />
        <el-option label="蚕蛾" value="moth" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
      <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
    </div>
    
    <div class="table-wrapper">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="batchNo" label="批次号" width="140" />
        <el-table-column prop="strainName" label="品系名称" width="130" />
        <el-table-column prop="breedingType" label="繁育类型" width="100" />
        <el-table-column prop="breedDate" label="繁育日期" width="120" />
        <el-table-column prop="eggQuantity" label="蚕卵数量" width="100" />
        <el-table-column prop="growthStage" label="生长阶段" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getStageLabel(row.growthStage) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="breedingBase" label="繁育基地" width="120" />
        <el-table-column prop="breeder" label="负责人" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const total = ref(0)
const tableData = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: '',
  growthStage: ''
})

const getStageLabel = (stage) => {
  const map = { egg: '蚕卵', instar1: '1龄', instar2: '2龄', instar3: '3龄', instar4: '4龄', instar5: '5龄', cocoon: '蚕茧', moth: '蚕蛾' }
  return map[stage] || stage
}

const getStatusLabel = (status) => {
  const map = { breeding: '繁育中', completed: '已完成', abnormal: '异常' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { breeding: 'primary', completed: 'success', abnormal: 'danger' }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/breeding/page', { params: queryParams })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  Object.assign(queryParams, { keyword: '', status: '', growthStage: '', pageNum: 1 })
  loadData()
}

const handleAdd = () => {
  ElMessage.info('新增功能开发中')
}

const handleEdit = (row) => {
  ElMessage.info('编辑功能开发中')
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该批次吗？', '提示', { type: 'warning' })
    await request.delete(`/breeding/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { console.log(e) }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.page-container {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; h3 { margin: 0; font-size: 18px; } }
  .search-bar { background: #fff; padding: 16px; border-radius: 8px; margin-bottom: 16px; display: flex; gap: 12px; flex-wrap: wrap; }
  .table-wrapper { background: #fff; padding: 16px; border-radius: 8px; }
  .pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
}
</style>
