<template>
  <div class="draw-editor">
    <div class="draw-toolbar">
      <el-button @click="handleSave">
        <el-icon><DocumentCopy /></el-icon>
        保存
      </el-button>
      <el-button @click="handleExport">
        <el-icon><Download /></el-icon>
        导出
      </el-button>
      <el-button @click="handleClose">
        <el-icon><Close /></el-icon>
        关闭
      </el-button>
    </div>

    <div class="draw-container">
      <iframe
        ref="drawioFrame"
        :src="drawioUrl"
        frameborder="0"
        class="drawio-frame"
        @load="onFrameLoad"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  DocumentCopy,
  Download,
  Close
} from '@element-plus/icons-vue'
import { fileApi } from '@/api/modules/file'

const router = useRouter()
const route = useRoute()

const drawioFrame = ref<HTMLIFrameElement>()
const fileId = ref<string>(route.params.id as string || '')
const isReady = ref(false)
const currentFileName = ref('未命名绘图')

// Drawio URL - 使用嵌入模式
const drawioUrl = computed(() => {
  const params = new URLSearchParams({
    ui: 'min',
    lang: 'zh',
    embed: '1',
    nav: '1',
    toolbar: '1',
    sync: 'manual'
  })
  return `/drawio/index.html?${params.toString()}`
})

// 监听路由参数变化
watch(() => route.params.id, (newId) => {
  fileId.value = newId as string || ''
})

// iframe加载完成
const onFrameLoad = () => {
  console.log('Drawio iframe 加载完成')
  setupDrawioCommunication()
}

// 设置Drawio通信
const setupDrawioCommunication = () => {
  window.addEventListener('message', handleMessage)
}

// 处理来自Drawio的消息
const handleMessage = (event: MessageEvent) => {
  console.log('收到Drawio消息:', event.data)

  // Drawio嵌入模式的消息格式
  if (typeof event.data === 'string') {
    // 简单字符串消息
    switch (event.data) {
      case 'ready':
        console.log('Drawio 已准备好')
        isReady.value = true
        // 如果是打开已有文件，加载文件内容
        if (fileId.value) {
          loadFileContent()
        }
        break
      default:
        console.log('未知消息:', event.data)
    }
  } else if (event.data && typeof event.data === 'object') {
    // 对象形式的消息
    if (event.data.event === 'save' || event.data.action === 'save') {
      handleSaveData(event.data)
    } else if (event.data.event === 'exit') {
      handleClose()
    } else if (event.data.event === 'title') {
      if (event.data.title) {
        currentFileName.value = event.data.title
      }
    } else if (event.data.xml) {
      // 收到XML数据
      handleSaveData({ xml: event.data.xml, title: currentFileName.value })
    }
  }
}

// 加载文件内容
const loadFileContent = async () => {
  try {
    const response = await fileApi.get(parseInt(fileId.value))
    if (response && response.data && response.data.data) {
      const fileData = response.data.data
      currentFileName.value = fileData.fileName || '未命名绘图'
      
      // 通知Drawio加载文件内容
      if (fileData.fileAddr && drawioFrame.value && drawioFrame.value.contentWindow) {
        drawioFrame.value.contentWindow.postMessage({
          action: 'load',
          xml: fileData.fileAddr
        }, '*')
      }
    }
  } catch (error) {
    console.error('加载文件失败:', error)
    ElMessage.error('加载文件失败')
  }
}

// 保存绘图数据
const handleSaveData = async (data: any) => {
  try {
    console.log('保存绘图数据:', data)

    let drawId: number | undefined
    
    if (fileId.value) {
      // 更新已有文件
      drawId = parseInt(fileId.value)
    } else {
      // 创建新文件，先获取新ID
      const idResponse = await fileApi.createId()
      if (idResponse && idResponse.data && idResponse.data.data) {
        drawId = parseInt(idResponse.data.data)
        fileId.value = idResponse.data.data
      }
    }

    if (drawId) {
      await fileApi.save({
        drawId,
        fileName: data.title || currentFileName.value || '未命名绘图',
        fileAddr: data.xml,
        isDir: 0,
        isDelete: 0,
        shared: 0,
        parentId: 0 // 默认保存到根目录
      })

      ElMessage.success('保存成功')

      // 通知Drawio保存成功
      if (drawioFrame.value && drawioFrame.value.contentWindow) {
        drawioFrame.value.contentWindow.postMessage({
          action: 'saveSuccess',
          id: drawId.toString()
        }, '*')
      }
    } else {
      throw new Error('无法获取文件ID')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
    if (drawioFrame.value && drawioFrame.value.contentWindow) {
      drawioFrame.value.contentWindow.postMessage({
        action: 'saveError'
      }, '*')
    }
  }
}

// 手动保存
const handleSave = () => {
  if (!isReady.value) {
    ElMessage.warning('编辑器未准备好')
    return
  }

  if (drawioFrame.value && drawioFrame.value.contentWindow) {
    drawioFrame.value.contentWindow.postMessage({
      action: 'save'
    }, '*')
  }
}

// 导出
const handleExport = () => {
  if (!isReady.value) {
    ElMessage.warning('编辑器未准备好')
    return
  }

  if (drawioFrame.value && drawioFrame.value.contentWindow) {
    drawioFrame.value.contentWindow.postMessage({
      action: 'export'
    }, '*')
  }
}

// 关闭编辑器
const handleClose = () => {
  router.back()
}

// 组件卸载时清理
onUnmounted(() => {
  window.removeEventListener('message', handleMessage)
})
</script>

<style scoped lang="scss">
.draw-editor {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.draw-toolbar {
  height: 50px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 10px;
}

.draw-container {
  flex: 1;
  overflow: hidden;
}

.drawio-frame {
  width: 100%;
  height: 100%;
  border: none;
}
</style>