<template>
  <div class="dashboard" v-loading="loading">
    <div class="page-title" v-if="data">
      <h1>工作台</h1>
      <p class="page-subtitle">欢迎回来，这是你的今日概览</p>
    </div>
    <el-row :gutter="20" v-if="data">
      <el-col :span="12">
        <div class="glow-card">
          <div class="glow-card-glow"></div>
          <div class="glow-card-inner"></div>
          <div class="glow-card-content">
            <div class="glow-header">
              <div class="glow-icon">
                <svg fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M5 5a2 2 0 012-2h10a2 2 0 012 2v16l-7-3.5L5 21V5z" /></svg>
              </div>
              <span class="glow-title">书签收藏</span>
              <span class="glow-count">{{ data.bookmarkCount }}</span>
            </div>
            <div v-if="data.recentBookmarks.length > 0" class="glow-list">
              <div v-for="b in data.recentBookmarks" :key="b.id" class="glow-list-item">
                <a :href="b.url" target="_blank" class="glow-link">{{ b.title || b.url }}</a>
                <span class="glow-time">{{ b.createdAt }}</span>
              </div>
            </div>
            <el-empty v-else description="暂无书签" :image-size="40" />
          </div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="glow-card">
          <div class="glow-card-glow"></div>
          <div class="glow-card-inner"></div>
          <div class="glow-card-content">
            <div class="glow-header">
              <div class="glow-icon pink">
                <svg fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" /></svg>
              </div>
              <span class="glow-title">智能笔记</span>
              <span class="glow-count">{{ data.noteCount }}</span>
            </div>
            <div v-if="data.recentNotes.length > 0" class="glow-list">
              <div v-for="n in data.recentNotes" :key="n.id" class="glow-list-item">
                <router-link :to="`/notes/${n.id}`" class="glow-link">{{ n.title }}</router-link>
                <span class="glow-time">{{ n.updatedAt }}</span>
              </div>
            </div>
            <el-empty v-else description="暂无笔记" :image-size="40" />
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px" v-if="data">
      <el-col :span="12">
        <div class="analytics-card">
          <div class="analytics-glow"></div>
          <div class="analytics-inner-bg"></div>
          <div class="analytics-content">
            <div class="analytics-header">
              <div class="analytics-header-left">
                <div class="analytics-icon">
                  <svg fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </div>
                <span class="analytics-title">今日专注</span>
              </div>
              <span class="analytics-badge"><span class="badge-dot"></span> Live</span>
            </div>
            <div class="analytics-stats-grid">
              <div class="analytics-stat-box">
                <p class="analytics-stat-label">专注时间</p>
                <p class="analytics-stat-value">{{ data.focusMinutesToday || 0 }}</p>
                <span class="analytics-stat-unit">分钟</span>
              </div>
              <div class="analytics-stat-box">
                <p class="analytics-stat-label">今日完成</p>
                <p class="analytics-stat-value">{{ data.todoCompletedToday || 0 }}</p>
                <span class="analytics-stat-unit">任务</span>
              </div>
            </div>
            <div class="analytics-chart">
              <div v-for="(h, i) in chartBars" :key="i" class="chart-bar" :style="{ height: h + '%' }">
                <div class="chart-fill" :style="{ height: chartFills[i] + '%' }"></div>
              </div>
            </div>
            <div class="analytics-footer">
              <span class="footer-period">Last 7 days</span>
              <router-link to="/pomodoro" class="footer-btn">
                View Details
                <svg fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7" /></svg>
              </router-link>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="glow-card">
          <div class="glow-card-glow"></div>
          <div class="glow-card-inner"></div>
          <div class="glow-card-content">
            <div class="glow-header">
              <div class="glow-icon cyan">
                <svg fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" /></svg>
              </div>
              <span class="glow-title">最近爬取</span>
            </div>
            <div v-if="data.recentScraperTasks && data.recentScraperTasks.length > 0" class="glow-list">
              <div v-for="t in data.recentScraperTasks" :key="t.id" class="glow-list-item">
                <span class="glow-link">{{ t.url }}</span>
                <el-tag :type="t.status === 'completed' ? 'success' : t.status === 'failed' ? 'danger' : 'info'" size="small">
                  {{ t.status === 'completed' ? '完成' : t.status === 'failed' ? '失败' : '进行中' }}
                </el-tag>
              </div>
            </div>
            <el-empty v-else description="暂无爬取任务" :image-size="40" />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getDashboard } from '@/api/dashboard'

const data = ref<Record<string, any> | null>(null)
const loading = ref(true)
const chartBars = [40, 60, 75, 45, 85, 65, 95]
const chartFills = [60, 40, 80, 50, 90, 70, 85]

async function fetchDashboard() {
  loading.value = true
  data.value = await getDashboard()
  loading.value = false
}

onMounted(fetchDashboard)
</script>

<style scoped>
.dashboard { padding: 24px; }
.page-title { margin-bottom: 24px; }
.page-title h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0;
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
}
.page-subtitle {
  font-size: 14px;
  color: var(--wh-text-muted);
  margin: 4px 0 0;
}

/* Glow Card (shared) */
.glow-card {
  position: relative;
  display: flex;
  flex-direction: column;
  border-radius: 16px;
  background: #0a0a14;
  padding: 16px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  transition: all 0.3s ease;
  overflow: hidden;
}
.glow-card:hover {
  transform: scale(1.01);
  box-shadow: 0 25px 50px -12px rgba(99, 102, 241, 0.15);
}
.glow-card-glow {
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: linear-gradient(to right, #6366f1, #a855f7, #ec4899);
  opacity: 0.12;
  filter: blur(8px);
  transition: opacity 0.3s ease;
}
.glow-card:hover .glow-card-glow { opacity: 0.22; }
.glow-card-inner {
  position: absolute;
  inset: 1px;
  border-radius: 15px;
  background: #0a0a14;
}
.glow-card-content { position: relative; z-index: 1; }
.glow-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}
.glow-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  flex-shrink: 0;
}
.glow-icon svg { width: 16px; height: 16px; color: #fff; }
.glow-icon.pink { background: linear-gradient(135deg, #ec4899, #f472b6); }
.glow-icon.cyan { background: linear-gradient(135deg, #06b6d4, #22d3ee); }
.glow-title { font-size: 14px; font-weight: 600; color: #fff; }
.glow-count {
  margin-left: auto;
  font-size: 12px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 9999px;
  background: rgba(124, 58, 237, 0.15);
  color: var(--wh-color-purple);
}
.glow-list-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  margin-bottom: 4px;
  border-left: 3px solid transparent;
  transition: all 0.2s ease;
}
.glow-list-item:hover {
  background: rgba(255, 255, 255, 0.03);
  border-left-color: var(--wh-color-purple);
}
.glow-link {
  color: var(--wh-color-purple);
  text-decoration: none;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 200px;
  transition: color 0.15s ease;
}
.glow-link:hover { color: var(--wh-color-pink); }
.glow-time {
  font-size: 12px;
  color: var(--wh-text-muted);
  flex-shrink: 0;
  margin-left: 12px;
}

/* Analytics Card */
.analytics-card {
  position: relative;
  display: flex;
  flex-direction: column;
  border-radius: 16px;
  background: #0a0a14;
  padding: 16px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  transition: all 0.3s ease;
  overflow: hidden;
}
.analytics-card:hover {
  transform: scale(1.02);
  box-shadow: 0 25px 50px -12px rgba(99, 102, 241, 0.2);
}
.analytics-glow {
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: linear-gradient(to right, #6366f1, #a855f7, #ec4899);
  opacity: 0.2;
  filter: blur(8px);
  transition: opacity 0.3s ease;
}
.analytics-card:hover .analytics-glow { opacity: 0.3; }
.analytics-inner-bg {
  position: absolute;
  inset: 1px;
  border-radius: 11px;
  background: #0a0a14;
}
.analytics-content { position: relative; z-index: 1; }
.analytics-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.analytics-header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}
.analytics-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #6366f1, #a855f7);
}
.analytics-icon svg { width: 16px; height: 16px; color: #fff; }
.analytics-title { font-size: 14px; font-weight: 600; color: #fff; }
.analytics-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  border-radius: 9999px;
  background: rgba(52, 211, 153, 0.1);
  padding: 4px 8px;
  font-size: 12px;
  font-weight: 500;
  color: #34d399;
}
.badge-dot { width: 6px; height: 6px; border-radius: 50%; background: #34d399; }
.analytics-stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}
.analytics-stat-box {
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.03);
  padding: 12px;
}
.analytics-stat-label { font-size: 12px; font-weight: 500; color: #94a3b8; margin: 0; }
.analytics-stat-value { font-size: 20px; font-weight: 600; color: #fff; margin: 0; }
.analytics-stat-unit { font-size: 12px; font-weight: 500; color: #34d399; }
.analytics-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 4px;
  height: 96px;
  padding: 12px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.03);
  margin-bottom: 16px;
}
.chart-bar {
  width: 12px;
  border-radius: 2px;
  background: rgba(99, 102, 241, 0.3);
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}
.chart-fill {
  width: 100%;
  border-radius: 2px;
  background: #6366f1;
  transition: all 0.3s ease;
}
.analytics-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.footer-period {
  font-size: 12px;
  font-weight: 500;
  color: #94a3b8;
}
.footer-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  border-radius: 8px;
  background: linear-gradient(to right, #6366f1, #a855f7);
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 500;
  color: #fff;
  text-decoration: none;
  transition: all 0.3s ease;
}
.footer-btn:hover {
  background: linear-gradient(to right, #4f46e5, #9333ea);
}
.footer-btn svg { width: 12px; height: 12px; }
</style>
