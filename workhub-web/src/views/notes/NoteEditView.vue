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
          <JellyButton text="返回" sm @click="goBack" />
          <SparkleButton text="AI 摘要" sm :loading="summaryLoading" @click="handleSummary" />
          <ArrowButton text="保存" sm @click="saveNote" />
          <JellyButton text="删除" sm danger @click="handleDelete" />
        </div>
      </div>
      <div class="note-editor">
        <MdEditor v-model="note.content" :style="{ height: 'calc(100vh - 200px)' }" theme="dark" @onSave="saveNote" />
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
  ElMessage.success('已保存')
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
.note-edit { padding: 24px; }
.note-header {
  display: flex; align-items: center; gap: 12px; margin-bottom: 20px;
}
.note-header :deep(.el-input__wrapper) {
  box-shadow: none !important; font-size: 20px; font-weight: 600;
  background: transparent !important; border-color: transparent !important;
}
.note-header :deep(.el-input__wrapper:hover) { border-color: transparent !important; }
.note-actions { margin-left: auto; display: flex; gap: 8px; }
.note-editor {
  margin-bottom: 8px; border-radius: var(--wh-radius-lg);
  overflow: hidden; border: 1px solid var(--wh-border-subtle);
}
.note-editor :deep(.md-editor) {
  --md-bk-color: var(--wh-bg-secondary);
  border: none !important;
  border-radius: 0 !important;
}
.note-footer { font-size: 12px; color: var(--wh-text-muted); padding: 8px 0; }

/* Animated Gradient Border on Editor */
.note-editor {
  border: 1px solid transparent !important;
  background: linear-gradient(var(--wh-bg-secondary), var(--wh-bg-secondary)) padding-box,
              linear-gradient(135deg, rgba(124,58,237,0.25), rgba(236,72,153,0.25)) border-box;
  transition: all 0.4s ease;
}
.note-editor:focus-within {
  background: linear-gradient(var(--wh-bg-secondary), var(--wh-bg-secondary)) padding-box,
              linear-gradient(135deg, rgba(124,58,237,0.5), rgba(236,72,153,0.5)) border-box;
  box-shadow: 0 0 30px rgba(124, 58, 237, 0.1);
}
</style>
