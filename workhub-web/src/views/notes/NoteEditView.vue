<template>
  <div class="note-edit" v-loading="loading">
    <template v-if="note">
      <div class="note-header">
        <el-input
          v-model="note.title"
          placeholder="笔记标题"
          size="large"
          borderless
          @blur="saveNote"
        />
        <div class="note-actions">
          <el-button size="small" @click="goBack">返回</el-button>
          <el-button size="small" @click="handleSummary" :loading="summaryLoading">AI 摘要</el-button>
          <el-button size="small" type="primary" @click="saveNote">保存</el-button>
          <el-button size="small" type="danger" @click="handleDelete">删除</el-button>
        </div>
      </div>
      <div class="note-editor">
        <MdEditor v-model="note.content" :style="{ height: 'calc(100vh - 200px)' }" @onSave="saveNote" />
      </div>
      <div class="note-footer">
        {{ note.wordCount }} 字 · 更新于 {{ note.updatedAt }}
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { getNote, updateNote, deleteNote as deleteNoteApi, generateSummary, type Note } from '@/api/note'

const route = useRoute()
const router = useRouter()
const note = ref<Note | null>(null)
const loading = ref(false)
const summaryLoading = ref(false)

async function fetchNote() {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  note.value = await getNote(id)
  loading.value = false
}

async function saveNote() {
  if (!note.value) return
  await updateNote(note.value.id, {
    title: note.value.title,
    content: note.value.content,
  })
  note.value.wordCount = note.value.content.length
}

async function handleDelete() {
  await ElMessageBox.confirm('确认删除这个笔记？', '确认')
  await deleteNoteApi(note.value!.id)
  ElMessage.success('已删除')
  goBack()
}

async function handleSummary() {
  if (!note.value || !note.value.content) {
    ElMessage.warning('笔记内容为空')
    return
  }
  summaryLoading.value = true
  try {
    const summary = await generateSummary(note.value.id)
    if (summary) {
      note.value.summary = summary
      ElMessage.success('摘要已生成')
    } else {
      ElMessage.info('AI 未配置，请设置 AI_API_KEY')
    }
  } catch {
    ElMessage.error('生成摘要失败')
  } finally {
    summaryLoading.value = false
  }
}

function goBack() {
  router.push('/notes')
}

onMounted(fetchNote)
watch(() => route.params.id, fetchNote)
</script>

<style scoped>
.note-edit { padding: 20px; }
.note-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.note-header :deep(.el-input__wrapper) { box-shadow: none !important; font-size: 20px; font-weight: 600; }
.note-actions { margin-left: auto; display: flex; gap: 8px; }
.note-editor { margin-bottom: 8px; }
.note-footer { font-size: 12px; color: var(--el-text-color-secondary); }
</style>
