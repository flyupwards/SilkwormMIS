<template>
  <div class="page-container">
    <div class="page-header">
      <h3>蚕种品系管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增品系</el-button>
    </div>
    
    <div class="search-bar">
      <el-input v-model="queryParams.keyword" placeholder="请输入品系名称/编号" clearable style="width: 240px" @clear="loadData" @keyup.enter="loadData">
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-select v-model="queryParams.strainType" placeholder="品系类型" clearable style="width: 150px" @change="loadData">
        <el-option label="中系" value="中系" />
        <el-option label="日系" value="日系" />
        <el-option label="欧系" value="欧系" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
      <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
    </div>
    
    <div class="table-wrapper">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="strainCode" label="品系编号" width="120" />
        <el-table-column prop="strainName" label="品系名称" width="150" />
        <el-table-column prop="strainType" label="类型" width="80" />
        <el-table-column prop="origin" label="原产地" width="120" />
        <el-table-column prop="breedYear" label="育成年份" width="100" />
        <el-table-column prop="breeder" label="育种单位" width="150" />
        <el-table-column prop="characteristics" label="特征特性" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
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
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="品系编号" prop="strainCode">
          <el-input v-model="formData.strainCode" :disabled="!isAdd" />
        </el-form-item>
        <el-form-item label="品系名称" prop="strainName">
          <el-input v-model="formData.strainName" />
        </el-form-item>
        <el-form-item label="品系类型" prop="strainType">
          <el-select v-model="formData.strainType" style="width: 100%">
            <el-option label="中系" value="中系" />
            <el-option label="日系" value="日系" />
            <el-option label="欧系" value="欧系" />
          </el-select>
        </el-form-item>
        <el-form-item label="原产地" prop="origin">
          <el-input v-model="formData.origin" />
        </el-form-item>
        <el-form-item label="育成年份" prop="breedYear">
          <el-input-number v-model="formData.breedYear" :min="1900" :max="2100" />
        </el-form-item>
        <el-form-item label="育种单位" prop="breeder">
          <el-input v-model="formData.breeder" />
        </el-form-item>
        <el-form-item label="适宜区域" prop="suitableArea">
          <el-input v-model="formData.suitableArea" />
        </el-form-item>
        <el-form-item label="特征特性" prop="characteristics">
          <el-input v-model="formData.characteristics" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="详细描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitLoading = ref(false)
const total = ref(0)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isAdd = ref(true)
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  strainType: ''
})

const formData = reactive({
  id: null,
  strainCode: '',
  strainName: '',
  strainType: '',
  origin: '',
  breedYear: null,
  breeder: '',
  suitableArea: '',
  characteristics: '',
  description: '',
  status: 1
})

const rules = {
  strainCode: [{ required: true, message: '请输入品系编号', trigger: 'blur' }],
  strainName: [{ required: true, message: '请输入品系名称', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/strain/page', { params: queryParams })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.log(e)
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryParams.keyword = ''
  queryParams.strainType = ''
  queryParams.pageNum = 1
  loadData()
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    strainCode: '',
    strainName: '',
    strainType: '',
    origin: '',
    breedYear: null,
    breeder: '',
    suitableArea: '',
    characteristics: '',
    description: '',
    status: 1
  })
}

const handleAdd = () => {
  isAdd.value = true
  dialogTitle.value = '新增品系'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isAdd.value = false
  dialogTitle.value = '编辑品系'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleView = (row) => {
  isAdd.value = false
  dialogTitle.value = '查看品系'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该品系吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/strain/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    console.log(e)
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    if (isAdd.value) {
      await request.post('/strain', formData)
      ElMessage.success('新增成功')
    } else {
      await request.put('/strain', formData)
      ElMessage.success('修改成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.log(e)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.page-container {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    h3 {
      margin: 0;
      font-size: 18px;
    }
  }
  
  .search-bar {
    background: #fff;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 16px;
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
  }
  
  .table-wrapper {
    background: #fff;
    padding: 16px;
    border-radius: 8px;
  }
  
  .pagination-wrapper {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
