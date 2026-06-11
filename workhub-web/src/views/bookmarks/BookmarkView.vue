<template>
  <div class="bookmark-view">
    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索书签..."
        clearable
        style="width: 300px"
        @keyup.enter="search"
      />
      <el-select
        v-model="selectedTag"
        placeholder="按标签筛选"
        clearable
        style="width: 150px"
        @change="search"
      >
        <el-option v-for="tag in tags" :key="tag" :label="tag" :value="tag" />
      </el-select>
      <el-button type="primary" @click="showAddDialog = true">添加书签</el-button>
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
          <el-button link @click="handleToggleStar(row)">
            <el-icon :color="row.isStarred ? '#e6a23c' : ''">
              <Star />
            </el-icon>
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">添加</el-button>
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
.bookmark-view {
  padding: 20px;
}
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: center;
}
.bookmark-link {
  color: var(--el-color-primary);
  text-decoration: none;
}
.bookmark-link:hover {
  text-decoration: underline;
}
</style>
