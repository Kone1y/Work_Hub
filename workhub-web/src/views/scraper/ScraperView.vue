<template>
  <div class="scraper-view">
    <div class="page-title">
      <h1>网页爬虫</h1>
    </div>
    <div class="scraper-form glass-card">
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
      <ArrowButton text="开始爬取" :loading="fetching" @click="handleFetch" />
    </div>

    <div v-if="selectedTask" class="result-section glass-card">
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
      <div v-if="selectedTask.status === 'completed' && selectedTask.extractMode === 'fulltext' && fulltextContent" class="fulltext-result">
        <pre>{{ fulltextContent }}</pre>
      </div>

      <!-- 表格模式 -->
      <el-table
        v-else-if="selectedTask.status === 'completed' && selectedTask.extractMode === 'table' && tableData.length > 0"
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
      <template v-else-if="selectedTask.status === 'completed' && selectedTask.extractMode === 'css' && cssData.length > 0">
        <div class="result-toolbar">
          <JellyButton text="复制全部文本" sm @click="copyResults" />
          <JellyButton text="复制文本+链接" sm @click="copyResultsWithLinks" />
        </div>
        <el-table :data="cssData" stripe border>
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="text" label="文本内容" min-width="200" show-overflow-tooltip />
          <el-table-column v-if="cssData.some(r => r.href)" label="链接" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <a v-if="row.href" :href="row.href" target="_blank" class="result-link">{{ row.href }}</a>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column v-if="cssData.some(r => r.extraAttrs)" label="其他属性" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="attrs-text">{{ row.extraAttrs || '-' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </div>

    <div class="history-section">
      <h3>历史任务</h3>
      <el-table :data="tasks" stripe size="small">
        <el-table-column prop="url" label="URL" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <a :href="row.url" target="_blank" class="result-link">{{ row.url }}</a>
          </template>
        </el-table-column>
        <el-table-column label="模式" width="100">
          <template #default="{ row }">
            {{ row.extractMode === 'fulltext' ? '全文' : row.extractMode === 'css' ? 'CSS' : '表格' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resultCount" label="结果数" width="80" />
        <el-table-column prop="createdAt" label="时间" width="160" />
        <el-table-column width="150" label="操作">
          <template #default="{ row }">
            <button class="link-btn" @click="viewTask(row.id)">查看</button>
            <button class="link-btn danger" @click="handleDelete(row.id)">删除</button>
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

const cssData = computed(() => results.value.map(r => {
  const data = r.data || {}
  const attrs = data.attrs || {}
  const { href, text, html, class: _class, style: _style, ...restAttrs } = attrs
  const restStr = Object.entries(restAttrs).map(([k, v]) => `${k}=${v}`).join(', ')
  return {
    text: data.text || '',
    href: typeof href === 'string' ? href : undefined,
    extraAttrs: restStr || undefined,
  }
}))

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

function copyResults() {
  const text = cssData.value.map(r => r.text).join('\n')
  navigator.clipboard.writeText(text)
  ElMessage.success('已复制')
}

function copyResultsWithLinks() {
  const text = cssData.value.map(r => r.href ? `${r.text}\t${r.href}` : r.text).join('\n')
  navigator.clipboard.writeText(text)
  ElMessage.success('已复制（文本+链接）')
}

onMounted(fetchTasks)
</script>

<style scoped>
.scraper-view { padding: 24px; }
.page-title h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 24px;
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.scraper-form {
  display: flex; gap: 12px; align-items: center; margin-bottom: 24px;
  flex-wrap: wrap; padding: 16px;
}
.result-section {
  margin-bottom: 24px; padding: 20px;
}
.result-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;
}
.result-header h3 { margin: 0; font-size: 16px; font-weight: 600; color: var(--wh-text-primary); }
.result-meta {
  display: flex; gap: 12px; align-items: center; font-size: 13px; color: var(--wh-text-muted);
}
.fulltext-result {
  max-height: 400px; overflow-y: auto; border-radius: var(--wh-radius-md);
  background: var(--wh-bg-secondary); padding: 16px;
}
.fulltext-result pre {
  white-space: pre-wrap; font-size: 13px; margin: 0;
  color: var(--wh-text-secondary);
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
}
.history-section h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 600; color: var(--wh-text-primary);
}
.result-toolbar { display: flex; gap: 8px; margin-bottom: 12px; }
.result-link {
  color: var(--wh-color-purple); text-decoration: none; word-break: break-all;
  transition: color 0.15s ease;
}
.result-link:hover { color: var(--wh-color-pink); }
.attrs-text { font-size: 12px; color: var(--wh-text-muted); }
:deep(.el-table) { border-radius: var(--wh-radius-md); overflow: hidden; }
.link-btn {
  background: none; border: none; cursor: pointer; padding: 4px 8px;
  font-size: 13px; color: var(--wh-color-purple); transition: color 0.15s ease;
}
.link-btn:hover { color: var(--wh-color-pink); }
.link-btn.danger { color: var(--wh-color-red); }
.link-btn.danger:hover { color: #fb923c; }

/* Enhanced Form Area */
.scraper-form {
  position: relative;
  border: 1px solid transparent;
  background: linear-gradient(var(--wh-bg-card), var(--wh-bg-card)) padding-box,
              linear-gradient(135deg, rgba(124,58,237,0.2), rgba(236,72,153,0.2)) border-box;
}
.scraper-form::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: linear-gradient(135deg, rgba(124,58,237,0.08), rgba(236,72,153,0.08));
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}
.scraper-form:hover::before { opacity: 1; }

/* Enhanced Result Section */
.result-section {
  border: 1px solid transparent !important;
  background: linear-gradient(var(--wh-bg-card), var(--wh-bg-card)) padding-box,
              linear-gradient(135deg, rgba(124,58,237,0.15), rgba(236,72,153,0.15)) border-box;
}
.result-header h3 {
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* Enhanced Fulltext Result */
.fulltext-result {
  border: 1px solid transparent;
  background: linear-gradient(var(--wh-bg-secondary), var(--wh-bg-secondary)) padding-box,
              linear-gradient(135deg, rgba(124,58,237,0.1), rgba(236,72,153,0.1)) border-box;
}

/* Enhanced History Section */
.history-section h3 {
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* Enhanced Table Row Hover */
:deep(.el-table__body tr:hover > td) {
  background: rgba(124, 58, 237, 0.06) !important;
}
</style>
