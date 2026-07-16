<template>
  <div class="page-container">
    <div class="page-header">
      <h3>农户档案管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增农户</el-button>
    </div>
    
    <div class="search-bar">
      <el-input v-model="queryParams.keyword" placeholder="姓名/编号/手机号" clearable style="width: 240px" @keyup.enter="loadData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="queryParams.breedingScale" placeholder="养殖规模" clearable style="width: 140px" @change="loadData">
        <el-option label="小户" value="small" />
        <el-option label="中户" value="medium" />
        <el-option label="大户" value="large" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
      <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
    </div>
    
    <div class="table-wrapper">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="farmerNo" label="农户编号" width="130" />
        <el-table-column prop="farmerName" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60" />
        <el-table-column prop="age" label="年龄" width="60" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="breedingArea" label="养殖面积(㎡)" width="110" />
        <el-table-column prop="rearingHouse" label="蚕室数" width="80" />
        <el-table-column prop="experienceYears" label="养殖年限" width="90" />
        <el-table-column prop="breedingScale" label="规模" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="getScaleType(row.breedingScale)">{{ getScaleLabel(row.breedingScale) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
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
  breedingScale: '',
  district: ''
})

const getScaleLabel = (scale) => {
  const map = { small: '小户', medium: '中户', large: '大户' }
  return map[scale] || scale
}

const getScaleType = (scale) => {
  const map = { small: 'info', medium: '', large: 'warning' }
  return map[scale] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/farmer/page', { params: queryParams })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  Object.assign(queryParams, { keyword: '', breedingScale: '', pageNum: 1 })
  loadData()
}

const handleAdd = () => { ElMessage.info('新增功能开发中') }
const handleView = (row) => { console.log('view', row) }
const handleEdit = (row) => { ElMessage.info('编辑功能开发中') }
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该农户吗？', '提示', { type: 'warning' })
    await request.delete(`/farmer/${row.id}`)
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
