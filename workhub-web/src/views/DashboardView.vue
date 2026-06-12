<template>
  <div class="dashboard" v-loading="loading">
    <el-row :gutter="20" v-if="data">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>书签收藏</span>
              <el-tag>{{ data.bookmarkCount }} 个</el-tag>
            </div>
          </template>
          <div v-if="data.recentBookmarks.length > 0">
            <div v-for="b in data.recentBookmarks" :key="b.id" class="list-item">
              <a :href="b.url" target="_blank" class="list-link">{{ b.title || b.url }}</a>
              <span class="list-meta">{{ b.createdAt }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无书签" :image-size="40" />
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>智能笔记</span>
              <el-tag>{{ data.noteCount }} 篇</el-tag>
            </div>
          </template>
          <div v-if="data.recentNotes.length > 0">
            <div v-for="n in data.recentNotes" :key="n.id" class="list-item">
              <router-link :to="`/notes/${n.id}`" class="list-link">{{ n.title }}</router-link>
              <span class="list-meta">{{ n.updatedAt }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无笔记" :image-size="40" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>今日专注</span></template>
          <div class="stat-row">
            <span class="stat-value">{{ data.focusMinutesToday || 0 }}</span>
            <span class="stat-label">分钟</span>
          </div>
          <div class="stat-row" style="margin-top: 8px">
            <span class="stat-label">待完成任务：{{ data.todoPending || 0 }}</span>
            <span class="stat-label">今日完成：{{ data.todoCompletedToday || 0 }}</span>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>最近爬取</span></template>
          <div v-if="data.recentScraperTasks && data.recentScraperTasks.length > 0">
            <div v-for="t in data.recentScraperTasks" :key="t.id" class="list-item">
              <span class="list-link">{{ t.url }}</span>
              <el-tag :type="t.status === 'completed' ? 'success' : t.status === 'failed' ? 'danger' : 'info'" size="small">
                {{ t.status === 'completed' ? '完成' : t.status === 'failed' ? '失败' : '进行中' }}
              </el-tag>
            </div>
          </div>
          <el-empty v-else description="暂无爬取任务" :image-size="40" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getDashboard } from '@/api/dashboard'

const data = ref<Record<string, any> | null>(null)
const loading = ref(true)

async function fetchDashboard() {
  loading.value = true
  data.value = await getDashboard()
  loading.value = false
}

onMounted(fetchDashboard)
</script>

<style scoped>
.dashboard { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.list-item { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px solid var(--el-border-color-lighter); }
.list-item:last-child { border-bottom: none; }
.list-link { color: var(--el-color-primary); text-decoration: none; font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 250px; }
.list-link:hover { text-decoration: underline; }
.list-meta { font-size: 12px; color: var(--el-text-color-secondary); flex-shrink: 0; margin-left: 12px; }
.stat-row { display: flex; align-items: baseline; gap: 8px; }
.stat-value { font-size: 36px; font-weight: bold; color: var(--el-color-primary); }
.stat-label { font-size: 14px; color: var(--el-text-color-secondary); }
</style>
