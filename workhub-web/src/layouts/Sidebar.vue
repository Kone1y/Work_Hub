<template>
  <div class="sidebar">
    <div class="logo">WorkHub</div>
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
.logo {
  font-size: 20px;
  font-weight: bold;
  text-align: center;
  padding: 20px 0;
  color: var(--el-color-primary);
}
.sidebar {
  height: 100%;
}
</style>
