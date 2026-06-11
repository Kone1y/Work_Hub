<template>
  <el-container class="app-layout">
    <el-aside width="220px">
      <Sidebar />
    </el-aside>
    <el-container>
      <el-header>
        <Header />
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import { onMounted } from 'vue'
import { usePluginStore } from '@/stores/plugins'

const pluginStore = usePluginStore()
onMounted(() => pluginStore.fetchPlugins())
</script>

<style scoped>
.app-layout {
  height: 100vh;
}
.el-aside {
  border-right: 1px solid var(--el-border-color-light);
  overflow-y: auto;
}
.el-header {
  border-bottom: 1px solid var(--el-border-color-light);
  display: flex;
  align-items: center;
  padding: 0 20px;
  height: 56px;
}
.el-main {
  overflow-y: auto;
}
</style>
