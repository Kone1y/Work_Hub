<template>
  <div class="scraper-view">
    <div class="scraper-form">
      <el-input v-model="form.url" placeholder="输入网址 URL" style="flex: 1" />
      <el-select v-model="form.mode" style="width: 140px">
        <el-option label="全文提取" value="fulltext" />
        <el-option label="CSS 选择器" value="css" />
        <el-option label="表格提取" value="table" />
      </el-select>
      <el-input
        v-if="form.mode !== 'fulltext'"
        v-model="form.rule"
        :placeholder="form.mode === 'css' ? 'CSS 选择器，如 h1, .article p' : '规则'"
        style="width: 240px"
      />
      <el-button type="primary" @click="handleFetch" :loading="fetching">
        {{ fetching ? '爬取中...' : '开始爬取' }}
      </el-button>
    </div>

    <div v-if="selectedTask" class="result-section">
      <div class="result-header">
        <h3>爬取结果</h3>
        <div class="result-meta">
          <el-tag :type="statusType(selectedTask.status)">{{ statusLabel(selectedTask.status) }}</el-tag>
          <span>{{ selectedTask.url }}</span>
          <span>{{ selectedTask.resultCount }} 条结果</span>
        </div>
      </div>

      <el-alert
        v-if="selectedTask.status === 'failed' && selectedTask.errorMessage"
        :title="selectedTask.errorMessage"
        type="error"
        show-icon
        style="margin-bottom: 16px"
      />

      <!-- 全文模式 -->
      <div v-if="selectedTask.status === 'completed' && fulltextContent" class="fulltext-result">
        <pre>{{ fulltextContent }}</pre>
      </div>

      <!-- 表格模式 -->
      <el-table
        v-else-if="selectedTask.status === 'completed' && tableData.length > 0"
        :data="tableData"
        stripe
        border
      >
        <el-table-column
          v-for="(col, i) in tableHeaders"
          :key="i"
          :prop="i.toString()"
          :label="col"
          min-width="150"
        />
      </el-table>

      <!-- CSS 模式 -->
      <el-table
        v-else-if="selectedTask.status === 'completed' && cssData.length > 0"
        :data="cssData"
        stripe
        border
      >
        <el-table-column prop="text" label="文本内容" min-width="300" />
      </el-table>
    </div>

    <div class="history-section">
      <h3>历史任务</h3>
      <el-table :data="tasks" stripe size="small">
        <el-table-column prop="url" label="URL" min-width="200" show-overflow-tooltip />
        <el-table-column prop="extractMode" label="模式" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resultCount" label="结果数" width="80" />
        <el-table-column prop="createdAt" label="时间" width="160" />
        <el-table-column width="150" label="操作">
          <template #default="{ row }">
            <el-button link size="small" @click="viewTask(row.id)">查看</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { createScraperTask, getScraperTasks, getScraperTask, deleteScraperTask, type ScraperTask, type ScraperResult } from '@/api/scraper'

const form = ref({ url: '', mode: 'fulltext', rule: '' })
const fetching = ref(false)
const tasks = ref<ScraperTask[]>([])
const selectedTask = ref<ScraperTask | null>(null)
const results = ref<ScraperResult[]>([])

const fulltextContent = computed(() => {
  if (results.value.length === 0) return ''
  return results.value[0].data?.text || ''
})

const tableData = computed(() => {
  return results.value.map(r => {
    const row = r.data
    if (row.rows) return row.rows
    if (row.text) return [row.text]
    return [row]
  }).flat()
})

const tableHeaders = computed(() => {
  if (results.value.length === 0) return []
  const first = results.value[0].data
  if (first.headers && first.headers.length > 0) return first.headers
  return ['内容']
})

const cssData = computed(() => results.value.map(r => ({ text: r.data?.text || JSON.stringify(r.data) })))

function statusType(status: string) {
  return status === 'completed' ? 'success' : status === 'failed' ? 'danger' : status === 'running' ? 'warning' : 'info'
}

function statusLabel(status: string) {
  return status === 'completed' ? '完成' : status === 'failed' ? '失败' : status === 'running' ? '运行中' : '等待中'
}

async function handleFetch() {
  if (!form.value.url) {
    ElMessage.warning('请输入网址')
    return
  }
  fetching.value = true
  try {
    const task = await createScraperTask(form.value.url, form.value.mode, form.value.rule)
    ElMessage.success('爬取完成')
    await viewTask(task.id)
    fetchTasks()
  } catch (e: any) {
    ElMessage.error(e.message || '爬取失败')
  } finally {
    fetching.value = false
  }
}

async function viewTask(id: number) {
  const detail = await getScraperTask(id)
  selectedTask.value = detail.task
  results.value = detail.results
}

async function fetchTasks() {
  const result = await getScraperTasks(1, 50)
  tasks.value = result.records
}

async function handleDelete(id: number) {
  await deleteScraperTask(id)
  ElMessage.success('已删除')
  fetchTasks()
  if (selectedTask.value?.id === id) selectedTask.value = null
}

onMounted(fetchTasks)
</script>

<style scoped>
.scraper-view { padding: 20px; }
.scraper-form { display: flex; gap: 12px; align-items: center; margin-bottom: 24px; flex-wrap: wrap; }
.result-section { margin-bottom: 24px; border: 1px solid var(--el-border-color-light); border-radius: 8px; padding: 16px; }
.result-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.result-header h3 { margin: 0; }
.result-meta { display: flex; gap: 12px; align-items: center; font-size: 13px; color: var(--el-text-color-secondary); }
.fulltext-result { max-height: 400px; overflow-y: auto; }
.fulltext-result pre { white-space: pre-wrap; font-size: 13px; margin: 0; }
.history-section h3 { margin: 0 0 12px; }
</style>
