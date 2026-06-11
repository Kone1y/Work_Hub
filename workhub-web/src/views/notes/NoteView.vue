<template>
  <div class="note-view">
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
            <el-icon class="delete-btn" @click.stop="handleDeleteFolder(folder.id)"><Delete /></el-icon>
          </div>
          <div class="folder-item" :class="{ active: selectedFolder === null }" @click="selectFolder(null)">
            <el-icon><Document /></el-icon>
            <span>全部笔记</span>
          </div>
        </div>
        <el-button size="small" style="margin-top: 8px" @click="showFolderDialog = true">新建文件夹</el-button>
      </div>

      <div class="note-list">
        <el-button type="primary" size="small" @click="handleCreateNote">新建笔记</el-button>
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
        <el-button @click="showFolderDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateFolder">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Folder, Document, Delete } from '@element-plus/icons-vue'
import { getNotes, getFolders, createFolder, deleteFolder, type Note, type NoteFolder } from '@/api/note'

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
.note-view { padding: 20px; height: 100%; }
.note-layout { display: flex; gap: 16px; height: calc(100vh - 120px); }
.sidebar { width: 200px; flex-shrink: 0; border-right: 1px solid var(--el-border-color-light); padding-right: 16px; }
.sidebar-header { margin-bottom: 12px; }
.folder-tree { max-height: calc(100% - 80px); overflow-y: auto; }
.folder-item {
  display: flex; align-items: center; gap: 6px; padding: 6px 8px;
  cursor: pointer; border-radius: 4px; font-size: 14px;
}
.folder-item:hover { background: var(--el-fill-color-light); }
.folder-item.active { background: var(--el-color-primary-light-9); color: var(--el-color-primary); }
.folder-item .delete-btn { margin-left: auto; font-size: 12px; opacity: 0; transition: opacity 0.2s; }
.folder-item:hover .delete-btn { opacity: 1; }
.note-list { flex: 1; min-width: 0; }
.note-items { margin-top: 12px; }
.note-item {
  padding: 12px; border-bottom: 1px solid var(--el-border-color-lighter);
  cursor: pointer;
}
.note-item:hover { background: var(--el-fill-color-light); }
.note-item.active { background: var(--el-color-primary-light-9); }
.note-item-title { font-size: 14px; font-weight: 500; }
.note-item-meta { font-size: 12px; color: var(--el-text-color-secondary); margin-top: 4px; }
</style>
