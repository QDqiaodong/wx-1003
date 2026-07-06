<template>
  <div class="management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>楼栋管理</span>
          <el-button type="primary" @click="openAddDialog">新增楼栋</el-button>
        </div>
      </template>
      <el-table :data="buildings" border>
        <el-table-column prop="name" label="楼栋名称" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" />
        <el-table-column prop="updatedAt" label="更新时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button 
              size="small" 
              :type="scope.row.status === 1 ? 'danger' : 'success'"
              @click="toggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="400px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="楼栋名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入楼栋名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { buildingApi } from '../utils/api'

const buildings = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增楼栋')
const formRef = ref(null)
const form = ref({
  id: null,
  name: ''
})

const rules = {
  name: [
    { required: true, message: '请输入楼栋名称', trigger: 'blur' },
    { max: 100, message: '楼栋名称不能超过100个字符', trigger: 'blur' }
  ]
}

const loadBuildings = async () => {
  try {
    buildings.value = await buildingApi.list()
  } catch (error) {
    ElMessage.error('加载楼栋列表失败')
  }
}

const openAddDialog = () => {
  dialogTitle.value = '新增楼栋'
  form.value = { id: null, name: '' }
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  dialogTitle.value = '编辑楼栋'
  form.value = { id: row.id, name: row.name }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (form.value.id) {
      await buildingApi.update(form.value.id, { name: form.value.name })
      ElMessage.success('更新成功')
    } else {
      await buildingApi.create({ name: form.value.name })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadBuildings()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const toggleStatus = async (row) => {
  try {
    if (row.status === 1) {
      await buildingApi.delete(row.id)
      ElMessage.success('停用成功')
    } else {
      await buildingApi.activate(row.id)
      ElMessage.success('启用成功')
    }
    loadBuildings()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

onMounted(() => {
  loadBuildings()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>