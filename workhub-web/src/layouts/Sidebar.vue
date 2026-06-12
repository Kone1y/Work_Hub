<template>
  <div class="sidebar">
    <div class="logo-area">
      <div class="logo">WorkHub</div>
      <div class="logo-line"></div>
    </div>
    <el-menu :default-active="currentRoute" router>
      <el-menu-item index="/">
        <el-icon><DataBoard /></el-icon>
        <span>仪表盘</span>
      </el-menu-item>
      <el-menu-item
        v-for="plugin in pluginStore.plugins"
        :key="plugin.id"
        :index="'/' + plugin.route"
      >
        <el-icon><component :is="plugin.icon" /></el-icon>
        <span>{{ plugin.name }}</span>
      </el-menu-item>
    </el-menu>
    <div class="sidebar-footer">
      <div class="version-text">v0.1.0</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { usePluginStore } from '@/stores/plugins'
import { DataBoard } from '@element-plus/icons-vue'

const route = useRoute()
const pluginStore = usePluginStore()
const currentRoute = computed(() => route.path)
</script>

<style scoped>
.sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: var(--wh-sidebar-bg);
}
.logo-area {
  padding: 20px 0 16px;
  text-align: center;
}
.logo {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: -0.5px;
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.logo-line {
  width: 40px;
  height: 2px;
  background: var(--wh-gradient-primary);
  border-radius: 1px;
  margin: 8px auto 0;
  opacity: 0.6;
}
:deep(.el-menu) {
  padding: 4px 0;
  flex: 1;
}
:deep(.el-menu-item) {
  height: 40px;
  line-height: 40px;
  margin: 2px 10px;
  font-size: 14px;
  gap: 10px;
  padding-left: 16px !important;
}
:deep(.el-menu-item .el-icon) {
  font-size: 18px;
}
:deep(.el-menu-item.is-active) {
  background: var(--wh-gradient-subtle) !important;
  color: var(--wh-color-purple) !important;
  box-shadow: 0 0 16px rgba(124, 58, 237, 0.1);
}
:deep(.el-menu-item.is-active .el-icon) {
  color: var(--wh-color-purple) !important;
}
.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--wh-border-subtle);
  text-align: center;
}
.version-text {
  font-size: 11px;
  color: var(--wh-text-muted);
  opacity: 0.5;
}
</style>
