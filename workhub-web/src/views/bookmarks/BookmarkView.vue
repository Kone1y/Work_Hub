<template>
  <div class="bookmark-view">
    <div class="page-title">
      <h1>书签收藏</h1>
      <p class="page-subtitle">收藏和管理你的网络资源</p>
    </div>

    <div class="toolbar glass-card">
      <div class="search-3d">
        <div class="search-3d-shadow"></div>
        <button class="search-3d-btn" @click="search">
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="20" height="20">
            <path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0016 9.5 6.5 6.5 0 109.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/>
          </svg>
        </button>
        <input
          v-model="searchKeyword"
          class="search-3d-input"
          placeholder="搜索书签..."
          @keyup.enter="search"
        />
      </div>
      <el-select
        v-model="selectedTag"
        placeholder="按标签筛选"
        clearable
        style="width: 150px"
        @change="search"
      >
        <el-option v-for="tag in tags" :key="tag" :label="tag" :value="tag" />
      </el-select>
      <SparkleButton text="添加书签" sm @click="showAddDialog = true" />
    </div>

    <el-table :data="bookmarks" stripe>
      <el-table-column prop="faviconUrl" width="50" label="">
        <template #default="{ row }">
          <img v-if="row.faviconUrl" :src="row.faviconUrl" style="width: 16px; height: 16px" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200">
        <template #default="{ row }">
          <a :href="row.url" target="_blank" class="bookmark-link">
            {{ row.title || row.url }}
          </a>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="添加时间" width="180" />
      <el-table-column width="100" label="操作">
        <template #default="{ row }">
          <button class="icon-btn" @click="handleToggleStar(row)">
            <el-icon :color="row.isStarred ? '#e6a23c' : ''">
              <Star />
            </el-icon>
          </button>
          <button class="icon-btn danger" @click="handleDelete(row)">删除</button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="currentPage"
      :total="total"
      :page-size="pageSize"
      layout="total, prev, pager, next"
      @current-change="fetchBookmarks"
      style="margin-top: 16px; justify-content: center"
    />

    <el-dialog v-model="showAddDialog" title="添加书签" width="480px">
      <el-form :model="addForm">
        <el-form-item label="网址">
          <el-input v-model="addForm.url" placeholder="https://example.com" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="addForm.tags"
            multiple
            filterable
            allow-create
            placeholder="输入标签"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <JellyButton text="取消" @click="showAddDialog = false" />
        <ArrowButton text="添加" @click="handleAdd" />
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import {
  getBookmarks,
  createBookmark,
  deleteBookmark,
  toggleStar,
  getTags,
  type Bookmark,
} from '@/api/bookmark'

const bookmarks = ref<Bookmark[]>([])
const tags = ref<string[]>([])
const currentPage = ref(1)
const total = ref(0)
const pageSize = ref(20)
const searchKeyword = ref('')
const selectedTag = ref('')
const showAddDialog = ref(false)
const addForm = ref({ url: '', tags: [] as string[] })

async function fetchBookmarks() {
  const result = await getBookmarks({
    page: currentPage.value,
    size: pageSize.value,
    keyword: searchKeyword.value || undefined,
    tag: selectedTag.value || undefined,
  })
  bookmarks.value = result.records
  total.value = result.total
}

async function fetchTags() {
  tags.value = await getTags()
}

function search() {
  currentPage.value = 1
  fetchBookmarks()
}

async function handleAdd() {
  if (!addForm.value.url) {
    ElMessage.warning('请输入网址')
    return
  }
  await createBookmark(addForm.value.url, addForm.value.tags)
  ElMessage.success('添加成功')
  showAddDialog.value = false
  addForm.value = { url: '', tags: [] }
  fetchBookmarks()
  fetchTags()
}

async function handleToggleStar(row: Bookmark) {
  await toggleStar(row.id)
  row.isStarred = !row.isStarred
}

async function handleDelete(row: Bookmark) {
  await ElMessageBox.confirm('确认删除这个书签？', '确认')
  await deleteBookmark(row.id)
  ElMessage.success('删除成功')
  fetchBookmarks()
}

onMounted(() => {
  fetchBookmarks()
  fetchTags()
})
</script>

<style scoped>
.bookmark-view { padding: 24px; }
.page-title h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0;
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.page-subtitle {
  font-size: 14px;
  color: var(--wh-text-muted);
  margin: 4px 0 20px;
}
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: center;
  padding: 16px;
}
.bookmark-link {
  color: var(--wh-color-purple);
  text-decoration: none;
  transition: color 0.15s ease;
}
.bookmark-link:hover { color: var(--wh-color-pink); }
:deep(.el-table) {
  border-radius: var(--wh-radius-lg);
  overflow: hidden;
}
:deep(.el-pagination) {
  margin-top: 20px;
  justify-content: center;
}
.icon-btn {
  background: none; border: none; cursor: pointer; padding: 4px 8px;
  color: var(--wh-text-muted); transition: color 0.15s ease; font-size: 16px;
}
.icon-btn:hover { color: var(--wh-color-purple); }
.icon-btn.danger { color: var(--wh-text-muted); }
.icon-btn.danger:hover { color: var(--wh-color-red); }

/* 3D Search Input */
.search-3d {
  position: relative;
  background: #16162a;
  padding: 12px 16px;
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 12px;
  border: 2px solid rgba(255, 255, 255, 0.12);
  max-width: 350px;
  transition: all 400ms cubic-bezier(0.23, 1, 0.32, 1);
  transform-style: preserve-3d;
  transform: rotateX(10deg) rotateY(-10deg);
  perspective: 1000px;
  box-shadow: 8px 8px 0 rgba(124, 58, 237, 0.3);
  border-radius: 12px;
}
.search-3d:hover {
  transform: rotateX(5deg) rotateY(1deg) scale(1.05);
  box-shadow: 20px 20px 0 -5px #e9b50b, 20px 20px 0 0 rgba(124, 58, 237, 0.3);
}
.search-3d-shadow {
  position: absolute;
  width: 100%;
  height: 100%;
  left: 0;
  bottom: 0;
  z-index: -1;
  transform: translateZ(-50px);
  background: linear-gradient(45deg, rgba(124, 58, 237, 0.4) 0%, rgba(236, 72, 153, 0.1) 100%);
  filter: blur(20px);
}
.search-3d-btn {
  cursor: pointer;
  border: 2px solid rgba(255, 255, 255, 0.12);
  background: #e9b50b;
  transition: all 400ms cubic-bezier(0.23, 1, 0.32, 1);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 8px;
  transform: translateZ(20px);
  position: relative;
  z-index: 3;
  border-radius: 8px;
  color: #000;
}
.search-3d-btn:hover {
  transform: translateZ(10px) translateX(-3px) translateY(-3px);
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.3);
}
.search-3d-btn svg { fill: #000; width: 20px; height: 20px; }
.search-3d-input {
  width: 100%;
  outline: none;
  border: 2px solid rgba(255, 255, 255, 0.08);
  padding: 10px 12px;
  font-size: 15px;
  background: #1c1c36;
  color: #f1f5f9;
  transform: translateZ(10px);
  transition: all 400ms cubic-bezier(0.23, 1, 0.32, 1);
  position: relative;
  z-index: 3;
  border-radius: 8px;
  font-family: inherit;
}
.search-3d-input::placeholder {
  color: #64748b;
  text-transform: uppercase;
  font-weight: 600;
  letter-spacing: 0.5px;
  font-size: 12px;
}
.search-3d-input:hover,
.search-3d-input:focus {
  background: #232344;
  transform: translateZ(20px) translateX(-3px) translateY(-3px);
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.3);
}
.search-3d::before {
  content: "搜索书签";
  position: absolute;
  top: -12px;
  left: 16px;
  background: #e9b50b;
  color: #000;
  font-weight: 700;
  padding: 2px 8px;
  font-size: 12px;
  transform: translateZ(50px);
  z-index: 4;
  border: 1px solid rgba(0, 0, 0, 0.15);
  border-radius: 4px;
}
</style>
