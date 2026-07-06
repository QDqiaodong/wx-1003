<template>
  <div class="management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>功率分类模板</span>
          <div>
            <el-button type="primary" @click="openAddDialog">新增分类</el-button>
            <el-button @click="resetClassification">重置模板</el-button>
          </div>
        </div>
      </template>
      <el-table :data="classifications" border>
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="minPower" label="最小功率(kW)">
          <template #default="scope">
            {{ scope.row.minPower.toFixed(1) }}
          </template>
        </el-table-column>
        <el-table-column prop="maxPower" label="最大功率(kW)">
          <template #default="scope">
            {{ scope.row.maxPower.toFixed(1) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button 
              size="small" 
              type="danger"
              @click="deleteClassification(scope.row)"
              :disabled="classifications.length <= 1"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="400px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="最小功率(kW)" prop="minPower">
          <el-input 
            v-model.number="form.minPower" 
            type="number" 
            placeholder="请输入最小功率"
            :min="0"
            step="0.1"
          />
        </el-form-item>
        <el-form-item label="最大功率(kW)" prop="maxPower">
          <el-input 
            v-model.number="form.maxPower" 
            type="number" 
            placeholder="请输入最大功率"
            :min="0.1"
            step="0.1"
          />
        </el-form-item>
        <el-form-item label="说明" prop="description">
          <el-input v-model="form.description" placeholder="请输入分类说明" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { classificationApi } from '../utils/api'

const classifications = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const formRef = ref(null)
const form = ref({
  id: null,
  name: '',
  minPower: 0,
  maxPower: 1,
  description: ''
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称不能超过50个字符', trigger: 'blur' }
  ],
  minPower: [
    { required: true, message: '请输入最小功率', trigger: 'blur' },
    { type: 'number', message: '最小功率必须是数字', trigger: 'blur' },
    { min: 0, message: '最小功率不能为负数', trigger: 'blur' }
  ],
  maxPower: [
    { required: true, message: '请输入最大功率', trigger: 'blur' },
    { type: 'number', message: '最大功率必须是数字', trigger: 'blur' },
    { min: 0.1, message: '最大功率至少为0.1', trigger: 'blur' }
  ]
}

const loadClassifications = async () => {
  try {
    classifications.value = await classificationApi.get()
  } catch (error) {
    ElMessage.error('加载功率分类失败')
  }
}

const openAddDialog = () => {
  dialogTitle.value = '新增分类'
  form.value = { id: null, name: '', minPower: 0, maxPower: 1, description: '' }
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  dialogTitle.value = '编辑分类'
  form.value = { 
    id: row.id, 
    name: row.name, 
    minPower: row.minPower, 
    maxPower: row.maxPower, 
    description: row.description 
  }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return
  
  if (form.value.minPower >= form.value.maxPower) {
    ElMessage.error('最小功率必须小于最大功率')
    return
  }
  
  await formRef.value.validate()
  try {
    if (form.value.id) {
      const index = classifications.value.findIndex(c => c.id === form.value.id)
      if (index !== -1) {
        classifications.value[index] = { ...form.value }
      }
    } else {
      const maxId = Math.max(...classifications.value.map(c => c.id), 0)
      classifications.value.push({ ...form.value, id: maxId + 1 })
    }
    await classificationApi.update(classifications.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadClassifications()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const deleteClassification = async (row) => {
  if (classifications.value.length <= 1) {
    ElMessage.warning('至少保留一个分类')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    classifications.value = classifications.value.filter(c => c.id !== row.id)
    await classificationApi.update(classifications.value)
    ElMessage.success('删除成功')
    loadClassifications()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const resetClassification = async () => {
  try {
    await ElMessageBox.confirm('确定要重置为默认模板吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await classificationApi.clear()
    loadClassifications()
    ElMessage.success('重置成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  loadClassifications()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>