<template>
  <div class="note-view">
    <div class="page-title">
      <h1>智能笔记</h1>
    </div>
    <div class="note-layout">
      <div class="sidebar">
        <div class="sidebar-header">
          <el-input v-model="searchKeyword" placeholder="搜索笔记..." clearable size="small" @keyup.enter="search" />
        </div>
        <div class="folder-tree">
          <div
            v-for="folder in folders"
            :key="folder.id"
            class="folder-item"
            :class="{ active: selectedFolder === folder.id }"
            @click="selectFolder(folder.id)"
          >
            <el-icon><Folder /></el-icon>
            <span>{{ folder.name }}</span>
            <button class="icon-btn danger" @click.stop="handleDeleteFolder(folder.id)"><Delete /></button>
          </div>
          <div class="folder-item" :class="{ active: selectedFolder === null }" @click="selectFolder(null)">
            <el-icon><Document /></el-icon>
            <span>全部笔记</span>
          </div>
        </div>
        <JellyButton text="新建文件夹" sm @click="showFolderDialog = true" />
      </div>

      <div class="note-list">
        <SparkleButton text="新建笔记" sm @click="handleCreateNote" />
        <div class="note-items">
          <div
            v-for="note in notes"
            :key="note.id"
            class="note-item"
            :class="{ active: currentNoteId === note.id }"
            @click="openNote(note.id)"
          >
            <div class="note-item-title">{{ note.title }}</div>
            <div class="note-item-meta">{{ note.updatedAt }} · {{ note.wordCount }}字</div>
          </div>
          <el-empty v-if="notes.length === 0" description="暂无笔记" />
        </div>
      </div>
    </div>

    <el-dialog v-model="showFolderDialog" title="新建文件夹" width="360px">
      <el-input v-model="newFolderName" placeholder="文件夹名称" />
      <template #footer>
        <JellyButton text="取消" @click="showFolderDialog = false" />
        <ArrowButton text="创建" @click="handleCreateFolder" />
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Folder, Document, Delete } from '@element-plus/icons-vue'
import { getNotes, getFolders, createFolder, createNote, deleteFolder, type Note, type NoteFolder } from '@/api/note'

const router = useRouter()
const notes = ref<Note[]>([])
const folders = ref<NoteFolder[]>([])
const selectedFolder = ref<number | null>(null)
const currentNoteId = ref<number | null>(null)
const searchKeyword = ref('')
const showFolderDialog = ref(false)
const newFolderName = ref('')

async function fetchNotes() {
  const result = await getNotes({
    page: 1,
    size: 50,
    folderId: selectedFolder.value ?? undefined,
    keyword: searchKeyword.value || undefined,
  })
  notes.value = result.records
}

async function fetchFolders() {
  folders.value = await getFolders()
}

function selectFolder(folderId: number | null) {
  selectedFolder.value = folderId
  fetchNotes()
}

function search() {
  fetchNotes()
}

function openNote(id: number) {
  currentNoteId.value = id
  router.push(`/notes/${id}`)
}

async function handleCreateNote() {
  const note = await createNote({
    title: '未命名笔记',
    content: '',
    folderId: selectedFolder.value ?? undefined,
  })
  ElMessage.success('笔记已创建')
  openNote(note.id)
  fetchNotes()
}

async function handleCreateFolder() {
  if (!newFolderName.value.trim()) {
    ElMessage.warning('请输入文件夹名称')
    return
  }
  await createFolder(newFolderName.value.trim())
  ElMessage.success('文件夹已创建')
  showFolderDialog.value = false
  newFolderName.value = ''
  fetchFolders()
}

async function handleDeleteFolder(id: number) {
  await ElMessageBox.confirm('删除文件夹后，其中的笔记将移到根目录', '确认删除')
  await deleteFolder(id)
  ElMessage.success('已删除')
  if (selectedFolder.value === id) selectedFolder.value = null
  fetchFolders()
  fetchNotes()
}

onMounted(() => {
  fetchNotes()
  fetchFolders()
})
</script>

<style scoped>
.note-view { padding: 24px; height: 100%; }
.page-title h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 20px;
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.note-layout { display: flex; gap: 20px; height: calc(100vh - 120px); }
.sidebar { width: 200px; flex-shrink: 0; }
.sidebar-header { margin-bottom: 12px; }
.folder-tree { max-height: calc(100% - 80px); overflow-y: auto; margin-bottom: 12px; }
.folder-item {
  display: flex; align-items: center; gap: 8px; padding: 8px 12px;
  cursor: pointer; border-radius: var(--wh-radius-sm); font-size: 14px;
  color: var(--wh-text-secondary); transition: all 0.15s ease;
  border: 1px solid transparent;
}
.folder-item:hover {
  background: var(--wh-bg-card); color: var(--wh-text-primary);
}
.folder-item.active {
  background: var(--wh-gradient-subtle); color: var(--wh-color-purple);
  border-color: rgba(124, 58, 237, 0.2);
  box-shadow: 0 0 12px rgba(124, 58, 237, 0.08);
}
.folder-item .el-icon { font-size: 16px; }
.folder-item .icon-btn {
  margin-left: auto; background: none; border: none; cursor: pointer;
  font-size: 12px; color: var(--wh-text-muted); opacity: 0;
  transition: opacity 0.15s ease;
}
.folder-item:hover .icon-btn { opacity: 1; }
.folder-item .icon-btn:hover { color: var(--wh-color-red); }
.note-list { flex: 1; min-width: 0; }
.note-items { margin-top: 12px; }
.note-item {
  padding: 14px 16px; border-radius: var(--wh-radius-md); cursor: pointer;
  margin-bottom: 4px; border: 1px solid transparent; transition: all 0.15s ease;
}
.note-item:hover { background: var(--wh-bg-card); }
.note-item.active {
  background: var(--wh-gradient-subtle); border-color: rgba(124, 58, 237, 0.2);
}
.note-item-title { font-size: 14px; font-weight: 500; color: var(--wh-text-primary); }
.note-item-meta { font-size: 12px; color: var(--wh-text-muted); margin-top: 4px; }

/* Enhanced Folder Items */
.folder-item {
  position: relative;
  overflow: hidden;
}
.folder-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 0;
  background: var(--wh-gradient-primary);
  border-radius: 0 2px 2px 0;
  transition: height 0.25s ease;
}
.folder-item:hover::before { height: 60%; }
.folder-item.active::before { height: 70%; }

/* Enhanced Note Items */
.note-item {
  position: relative;
  border-left: 3px solid transparent;
  transition: all 0.25s ease;
}
.note-item:hover {
  border-left-color: var(--wh-color-purple);
  background: rgba(124, 58, 237, 0.06) !important;
}
.note-item.active {
  border-left-color: var(--wh-color-purple);
}
</style>
