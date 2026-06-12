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
  background-color: var(--wh-bg-primary);
}
.el-aside {
  width: var(--wh-sidebar-width) !important;
  background-color: var(--wh-sidebar-bg) !important;
  border-right: 1px solid var(--wh-border-subtle) !important;
  overflow-y: auto;
  overflow-x: hidden;
}
.el-header {
  height: var(--wh-header-height) !important;
  background-color: rgba(15, 15, 26, 0.6) !important;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--wh-border-subtle) !important;
  display: flex;
  align-items: center;
  padding: 0 24px;
  z-index: 10;
}
.el-main {
  background-color: var(--wh-bg-primary);
  overflow-y: auto;
  padding: 0;
}
</style>
