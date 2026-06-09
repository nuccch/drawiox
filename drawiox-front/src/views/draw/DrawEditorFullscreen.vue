<template>
  <div class="draw-editor-fullscreen">
    <div class="toolbar">
      <div class="toolbar-left">
        <img src="/images/logo.svg" alt="DrawioX" class="logo" />
        <el-input
          v-if="editingName"
          ref="nameInputRef"
          v-model="editName"
          class="title-input"
          size="small"
          @blur="commitNameEdit"
          @keyup.enter="commitNameEdit"
          @keyup.escape="cancelNameEdit"
        />
        <span
          v-else
          class="title"
          @dblclick="startNameEdit"
          title="双击修改名称"
        >{{ currentFileName || '未命名绘图' }}</span>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" @click="handleSave" :loading="saving">
          <el-icon><DocumentCopy /></el-icon>
          保存
        </el-button>
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
        <el-button @click="handleBack">
          <el-icon><Back /></el-icon>
          返回
        </el-button>
      </div>
    </div>

    <div class="drawio-container">
      <iframe
        ref="drawioFrame"
        :src="drawioUrl"
        frameborder="0"
        class="drawio-frame"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  DocumentCopy,
  Download,
  Back
} from '@element-plus/icons-vue'
import { fileApi } from '@/api/modules/file'
import { useAuthStore } from '@/stores/modules/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const drawioFrame = ref<HTMLIFrameElement>()
const fileId = ref<string>('')
const parentDirId = ref<string>('0')
const sourcePage = ref<number>(1)
const sourcePageSize = ref<number>(10)
const isReady = ref(false)
const currentFileName = ref('未命名绘图')
const saving = ref(false)
const hasUnsavedChanges = ref(false)
const editingName = ref(false)
const editName = ref('')
const nameInputRef = ref()

const emptyDiagram = '<mxGraphModel><root><mxCell id="0"/><mxCell id="1" parent="0"/></root></mxGraphModel>'
const latestXml = ref(emptyDiagram)
let saveRequested = false
let pendingAfterSave: (() => void) | undefined
const isNewFileRef = ref(false)
const currentFileShared = ref(0)

onMounted(() => {
  console.log('[DrawioX] component mounted, fileId:', fileId.value, 'isLoggedIn:', authStore.isLoggedIn)
  if (!authStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.replace('/login')
    return
  }
  fileId.value = route.params.id as string || ''
  const q = route.query.parentDirId
  parentDirId.value = Array.isArray(q) ? q[0] : (q as string) || '0'
  const p = route.query.page
  sourcePage.value = Number(p) || 1
  const s = route.query.pageSize
  sourcePageSize.value = Number(s) || 10
  console.log('[DrawioX] parentDirId:', parentDirId.value, 'sourcePage:', sourcePage.value, 'sourcePageSize:', sourcePageSize.value)
  document.title = currentFileName.value + ' - DrawioX'
  window.addEventListener('message', handleMessage)
  console.log('[DrawioX] message listener registered')
})

// Drawio URL with embed mode and JSON protocol
const drawioUrl = computed(() => {
  const params = new URLSearchParams({
    embed: '1',
    proto: 'json',
    lang: 'zh',
    ui: 'min',
    noSaveBtn: '1',
    noExitBtn: '1'
  })
  return `/drawio/index.html?${params.toString()}`
})

// Post message to drawio iframe
const postToDrawio = (msg: Record<string, unknown>) => {
  const win = drawioFrame.value?.contentWindow
  console.log('[DrawioX] postToDrawio:', msg.action, 'contentWindow exists:', !!win)
  if (win) {
    win.postMessage(JSON.stringify(msg), '*')
  }
}

// Handle messages from drawio
const handleMessage = (event: MessageEvent) => {
  if (event.source !== drawioFrame.value?.contentWindow) return

  let data: Record<string, any>
  try {
    data = typeof event.data === 'string' ? JSON.parse(event.data) : event.data
  } catch {
    return
  }

  console.log('[DrawioX] received event:', data.event, data)

  const eventType = data.event

  if (eventType === 'init') {
    console.log('[DrawioX] drawio ready, calling handleDrawioInit')
    handleDrawioInit()
  } else if (eventType === 'save') {
    handleSaveData(data.xml, data.title)
  } else if (eventType === 'load') {
    console.log('[DrawioX] diagram loaded confirmation')
  } else if (eventType === 'autosave') {
    console.log('[DrawioX] autosave received')
    latestXml.value = data.xml || emptyDiagram
    currentFileName.value = data.title || currentFileName.value
    hasUnsavedChanges.value = false
  } else if (eventType === 'export') {
    if (saveRequested) {
      saveRequested = false
      console.log('[DrawioX] received xml from export for save, length:', data.xml?.length)
      if (data.xml) {
        latestXml.value = data.xml
        handleSaveData(data.xml, currentFileName.value, pendingAfterSave)
      } else {
        ElMessage.error('未能获取绘图数据')
        saving.value = false
      }
    } else {
      handleExportDownload(data)
    }
  } else if (eventType === 'exit') {
    handleBack()
  } else if (eventType === 'configure') {
    // Initial configuration response
  }
}

// Drawio initialized: load content
const handleDrawioInit = async () => {
  isReady.value = true

  if (fileId.value) {
    try {
      const drawId = fileId.value
      console.log('[DrawioX] loading file, drawId:', drawId, 'parsed:', parseInt(drawId))
      const response = await fileApi.get(drawId)
      const fileData = response?.data?.data
      console.log('[DrawioX] file data received:', !!fileData, fileData)
      if (fileData) {
        currentFileName.value = fileData.name || '未命名绘图'
        currentFileShared.value = fileData.shared || 0
        document.title = currentFileName.value + ' - DrawioX'

        const xml = fileData.content
        if (xml) {
          latestXml.value = xml
          postToDrawio({ action: 'load', xml, noSaveBtn: '1', noExitBtn: '1' })
        } else {
          postToDrawio({ action: 'load', xml: emptyDiagram, noSaveBtn: '1', noExitBtn: '1' })
        }
        return
      }
      // File exists in DB but has no content yet — treat as new
      isNewFileRef.value = true
    } catch (error) {
      console.error('[DrawioX] 加载文件失败:', error)
      // Load failed — treat as new
      isNewFileRef.value = true
    }
  }
  postToDrawio({ action: 'load', xml: emptyDiagram, noSaveBtn: '1', noExitBtn: '1' })
}

// Save data received from drawio via postMessage
const handleSaveData = async (xml: string, title?: string, afterSave?: () => void) => {
  saving.value = true
  try {
    let drawId: string
    if (fileId.value) {
      drawId = fileId.value
    } else {
      const idResponse = await fileApi.createId()
      drawId = idResponse?.data?.data || ''
      fileId.value = drawId
      isNewFileRef.value = true
    }

    if (!drawId) throw new Error('无法获取文件ID')

    const saveTitle = title || currentFileName.value || '未命名绘图'

    await fileApi.save({
      drawId,
      name: saveTitle,
      content: xml,
      isDir: 0,
      isDelete: 0,
      shared: currentFileShared.value,
      parentDirId: isNewFileRef.value ? parentDirId.value : undefined
    })

    currentFileName.value = saveTitle
    document.title = saveTitle + ' - DrawioX'
    hasUnsavedChanges.value = false
    isNewFileRef.value = false
    ElMessage.success('保存成功')

    postToDrawio({ action: 'saveSuccess' })
    if (afterSave) afterSave()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
    postToDrawio({ action: 'saveError' })
  } finally {
    saving.value = false
  }
}

// User clicks save button: request current XML from drawio
const handleSave = () => {
  if (!isReady.value) {
    ElMessage.warning('编辑器未准备好')
    return
  }
  saving.value = true
  saveRequested = true
  pendingAfterSave = undefined
  console.log('[DrawioX] manual save, requesting export from drawio')
  // Use export action to get current XML from drawio
  // Drawio responds with {event: 'export', xml: '...'}
  postToDrawio({ action: 'export', format: 'xmlsvg' })
}

// Handle export download data from drawio
const handleExportDownload = (data: any) => {
  if (data.data) {
    const link = document.createElement('a')
    link.href = data.data
    const ext = data.format === 'xmlsvg' ? 'svg' : data.format || 'png'
    link.download = `${currentFileName.value || 'diagram'}.${ext}`
    link.click()
  }
}

// User clicks export button
const handleExport = () => {
  if (!isReady.value) {
    ElMessage.warning('编辑器未准备好')
    return
  }
  saveRequested = false
  postToDrawio({ action: 'export', format: 'xmlsvg' })
}

const startNameEdit = () => {
  editName.value = currentFileName.value || '未命名绘图'
  editingName.value = true
  // Focus the input on next tick after rendering
  setTimeout(() => {
    nameInputRef.value?.focus()
    nameInputRef.value?.select()
  })
}

const commitNameEdit = async () => {
  const newName = editName.value.trim()
  editingName.value = false
  if (!newName || newName === currentFileName.value) return

  currentFileName.value = newName
  document.title = newName + ' - DrawioX'

  if (fileId.value && !isNewFileRef.value) {
    try {
      await fileApi.updateInfo({ drawId: fileId.value, name: newName })
    } catch {
      // Non-critical, silently ignore
    }
  }
}

const cancelNameEdit = () => {
  editingName.value = false
}

const handleBack = async () => {
  if (hasUnsavedChanges.value) {
    try {
      await ElMessageBox.confirm('有未保存的更改，确定要离开吗？', '提示', {
        confirmButtonText: '保存并离开',
        cancelButtonText: '取消',
        distinguishCancelAndClose: true,
        type: 'warning'
      })
      saveRequested = true
      pendingAfterSave = () => navigateBack()
      postToDrawio({ action: 'export', format: 'xmlsvg' })
    } catch {
      // cancelled
      return
    }
  } else {
    navigateBack()
  }
}

const sourceRouteMap: Record<string, string> = {
  files: '/files',
  shared: '/shared',
  recent: '/recent',
  dashboard: '/'
}

const navigateBack = () => {
  const source = route.query.source as string
  if (source && sourceRouteMap[source]) {
    const query: Record<string, any> = {}
    if (source === 'files' && parentDirId.value && parentDirId.value !== '0') {
      query.parentDirId = parentDirId.value
    }
    if (sourcePage.value > 1) {
      query.page = sourcePage.value
    }
    if (sourcePageSize.value !== 10) {
      query.pageSize = sourcePageSize.value
    }
    router.replace(Object.keys(query).length > 0
      ? { path: sourceRouteMap[source], query }
      : sourceRouteMap[source])
  } else {
    router.back()
  }
}

onUnmounted(() => {
  window.removeEventListener('message', handleMessage)
})
</script>

<style scoped lang="scss">
.draw-editor-fullscreen {
  width: 100vw;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
  overflow: hidden;
}

.toolbar {
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  z-index: 100;

  .toolbar-left {
    display: flex;
    align-items: center;
    gap: 15px;

    .logo {
      width: 40px;
      height: 40px;
      border-radius: 8px;
    }

    .title {
      font-size: 18px;
      font-weight: 600;
      color: #fff;
      max-width: 400px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      cursor: pointer;
      user-select: none;
    }

    .title-input {
      max-width: 400px;
    }
  }

  .toolbar-right {
    display: flex;
    align-items: center;
    gap: 10px;
  }
}

.drawio-container {
  flex: 1;
  width: 100%;
  height: calc(100vh - 60px);
  overflow: hidden;
}

.drawio-frame {
  width: 100%;
  height: 100%;
  border: none;
  display: block;
}
</style>
