import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/api/request'

export interface WorkHubPlugin {
  id: string
  name: string
  icon: string
  route: string
  visible: boolean
  order: number
}

export const usePluginStore = defineStore('plugins', () => {
  const plugins = ref<WorkHubPlugin[]>([])
  const loaded = ref(false)

  async function fetchPlugins() {
    plugins.value = await request.get('/plugins')
    loaded.value = true
  }

  return { plugins, loaded, fetchPlugins }
})
