<template>
  <div class="management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>充电桩管理</span>
          <el-button type="primary" @click="openAddDialog">新增充电桩</el-button>
        </div>
      </template>
      <div class="filter-bar">
        <el-select v-model="filterBuildingId" placeholder="按楼栋筛选" @change="handleBuildingChange">
          <el-option label="全部" :value="null" />
          <el-option 
            v-for="building in buildings" 
            :key="building.id" 
            :label="building.name" 
            :value="building.id" 
          />
        </el-select>
        <el-select v-model="filterShedId" placeholder="按停车棚筛选" :disabled="!filterBuildingId">
          <el-option label="全部" :value="null" />
          <el-option 
            v-for="shed in filteredSheds" 
            :key="shed.id" 
            :label="shed.name" 
            :value="shed.id" 
          />
        </el-select>
      </div>
      <el-table :data="filteredPiles" border>
        <el-table-column prop="deviceNo" label="设备编号" />
        <el-table-column prop="ratedPower" label="额定功率(kW)">
          <template #default="scope">
            {{ scope.row.ratedPower.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="installationLocation" label="安装位置" />
        <el-table-column prop="buildingName" label="所属楼栋" />
        <el-table-column prop="shedName" label="所属停车棚" />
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="设备编号" prop="deviceNo">
          <el-input v-model="form.deviceNo" placeholder="请输入设备编号" />
        </el-form-item>
        <el-form-item label="额定功率(kW)" prop="ratedPower">
          <el-input 
            v-model.number="form.ratedPower" 
            type="number" 
            placeholder="请输入额定功率"
            :min="0.1"
            :max="10"
            step="0.1"
          />
          <span class="range-tip">范围：0.1 - 10 kW</span>
        </el-form-item>
        <el-form-item label="安装位置" prop="installationLocation">
          <el-input v-model="form.installationLocation" placeholder="请输入安装位置" />
        </el-form-item>
        <el-form-item label="所属楼栋" prop="buildingId">
          <el-select v-model="form.buildingId" placeholder="请选择楼栋" @change="handleFormBuildingChange">
            <el-option 
              v-for="building in buildings" 
              :key="building.id" 
              :label="building.name" 
              :value="building.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所属停车棚" prop="shedId">
          <el-select v-model="form.shedId" placeholder="请选择停车棚" :disabled="!form.buildingId">
            <el-option 
              v-for="shed in formSheds" 
              :key="shed.id" 
              :label="shed.name" 
              :value="shed.id" 
            />
          </el-select>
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { pileApi, buildingApi, shedApi } from '../utils/api'

const piles = ref([])
const buildings = ref([])
const allSheds = ref([])
const filterBuildingId = ref(null)
const filterShedId = ref(null)
const dialogVisible = ref(false)
const dialogTitle = ref('新增充电桩')
const formRef = ref(null)
const form = ref({
  id: null,
  deviceNo: '',
  ratedPower: null,
  installationLocation: '',
  buildingId: null,
  shedId: null
})
const formSheds = ref([])

const rules = {
  deviceNo: [
    { required: true, message: '请输入设备编号', trigger: 'blur' },
    { max: 50, message: '设备编号不能超过50个字符', trigger: 'blur' }
  ],
  ratedPower: [
    { required: true, message: '请输入额定功率', trigger: 'blur' },
    { type: 'number', message: '额定功率必须是数字', trigger: 'blur' },
    { min: 0.1, message: '额定功率最小值为0.1', trigger: 'blur' },
    { max: 10, message: '额定功率最大值为10', trigger: 'blur' }
  ],
  buildingId: [
    { required: true, message: '请选择所属楼栋', trigger: 'change' }
  ],
  shedId: [
    { required: true, message: '请选择所属停车棚', trigger: 'change' }
  ]
}

const filteredSheds = computed(() => {
  if (!filterBuildingId.value) return []
  return allSheds.value.filter(s => s.buildingId === filterBuildingId.value && s.status === 1)
})

const filteredPiles = computed(() => {
  let result = piles.value
  if (filterBuildingId.value) {
    result = result.filter(p => p.buildingId === filterBuildingId.value)
  }
  if (filterShedId.value) {
    result = result.filter(p => p.shedId === filterShedId.value)
  }
  return result
})

const loadPiles = async () => {
  try {
    piles.value = await pileApi.list()
  } catch (error) {
    ElMessage.error('加载充电桩列表失败')
  }
}

const loadBuildings = async () => {
  try {
    buildings.value = await buildingApi.list(true)
  } catch (error) {
    ElMessage.error('加载楼栋列表失败')
  }
}

const loadAllSheds = async () => {
  try {
    allSheds.value = await shedApi.list()
  } catch (error) {
    ElMessage.error('加载停车棚列表失败')
  }
}

const handleBuildingChange = () => {
  filterShedId.value = null
}

const handleFormBuildingChange = async () => {
  if (form.value.buildingId) {
    try {
      formSheds.value = await shedApi.listByBuilding(form.value.buildingId, true)
      form.value.shedId = null
    } catch (error) {
      ElMessage.error('加载停车棚列表失败')
    }
  } else {
    formSheds.value = []
    form.value.shedId = null
  }
}

const openAddDialog = () => {
  dialogTitle.value = '新增充电桩'
  form.value = { id: null, deviceNo: '', ratedPower: null, installationLocation: '', buildingId: null, shedId: null }
  formSheds.value = []
  dialogVisible.value = true
}

const openEditDialog = async (row) => {
  dialogTitle.value = '编辑充电桩'
  form.value = { 
    id: row.id, 
    deviceNo: row.deviceNo, 
    ratedPower: row.ratedPower, 
    installationLocation: row.installationLocation,
    buildingId: row.buildingId,
    shedId: row.shedId
  }
  if (row.buildingId) {
    try {
      formSheds.value = await shedApi.listByBuilding(row.buildingId, true)
    } catch (error) {
      ElMessage.error('加载停车棚列表失败')
    }
  }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (form.value.id) {
      await pileApi.update(form.value.id, {
        deviceNo: form.value.deviceNo,
        ratedPower: form.value.ratedPower,
        installationLocation: form.value.installationLocation,
        buildingId: form.value.buildingId,
        shedId: form.value.shedId
      })
      ElMessage.success('更新成功')
    } else {
      await pileApi.create({
        deviceNo: form.value.deviceNo,
        ratedPower: form.value.ratedPower,
        installationLocation: form.value.installationLocation,
        buildingId: form.value.buildingId,
        shedId: form.value.shedId
      })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadPiles()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const toggleStatus = async (row) => {
  try {
    if (row.status === 1) {
      await pileApi.delete(row.id)
      ElMessage.success('停用成功')
    } else {
      await pileApi.activate(row.id)
      ElMessage.success('启用成功')
    }
    loadPiles()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

onMounted(() => {
  loadPiles()
  loadBuildings()
  loadAllSheds()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.range-tip {
  margin-left: 10px;
  color: #999;
  font-size: 12px;
}
</style>