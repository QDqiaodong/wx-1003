<template>
  <div class="app-container">
    <el-container>
      <el-header class="header">
        <h1>小区非机动车停车棚充电桩管理系统</h1>
      </el-header>
      <el-container>
        <el-aside width="200px" class="sidebar">
          <el-menu :default-active="activeMenu" mode="vertical" @select="handleMenuSelect">
            <el-menu-item index="building">楼栋管理</el-menu-item>
            <el-menu-item index="shed">停车棚管理</el-menu-item>
            <el-menu-item index="pile">充电桩管理</el-menu-item>
            <el-menu-item index="classification">功率分类</el-menu-item>
          </el-menu>
        </el-aside>
        <el-main class="main">
          <BuildingManagement v-if="activeMenu === 'building'" />
          <ShedManagement v-else-if="activeMenu === 'shed'" />
          <PileManagement v-else-if="activeMenu === 'pile'" />
          <ClassificationManagement v-else-if="activeMenu === 'classification'" />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import BuildingManagement from './components/BuildingManagement.vue'
import ShedManagement from './components/ShedManagement.vue'
import PileManagement from './components/PileManagement.vue'
import ClassificationManagement from './components/ClassificationManagement.vue'

const activeMenu = ref('building')

const handleMenuSelect = (index) => {
  activeMenu.value = index
}
</script>

<style scoped>
.app-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #1989fa;
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-size: 20px;
}

.sidebar {
  background-color: #f5f7fa;
}

.main {
  padding: 20px;
  overflow: auto;
}
</style>