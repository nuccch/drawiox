<template>
  <div class="trash-files">
    <div class="toolbar">
      <el-button @click="refreshFiles">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <el-button type="danger" @click="clearAllTrash" :disabled="fileList.length === 0 || loading">
        <el-icon><Delete /></el-icon>
        清空回收站
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索已删除文件"
        style="width: 200px; margin-left: auto"
        clearable
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 文件列表 -->
    <el-table
      :data="fileList"
      v-loading="loading"
      style="margin-top: 20px"
    >
      <el-table-column prop="name" label="文件名" min-width="250">
        <template #default="{ row }">
          <div class="file-name-cell">
            <el-icon :size="20" :color="row.isDir === 1 ? '#909399' : '#c0c4cc'">
              <component :is="row.isDir === 1 ? Folder : Document" />
            </el-icon>
            <div class="file-name-info">
              <span class="text-muted">{{ row.name }}</span>
              <span class="file-path" :title="getFilePath(row)">{{ getFilePath(row) }}</span>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column prop="modifyTime" label="删除时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button
            type="primary"
            text
            @click="restoreFile(row)"
          >
            恢复
          </el-button>
          <el-button
            type="danger"
            text
            @click="permanentlyDelete(row)"
          >
            彻底删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty
      v-if="!loading && fileList.length === 0"
      description="回收站为空"
    />

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px; justify-content: flex-end"
      @size-change="handleSizeChange"
      @current-change="handlePageChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh,
  Search,
  Delete,
  Folder,
  Document
} from '@element-plus/icons-vue'
import { fileApi } from '@/api/modules/file'

// 状态
const loading = ref(false)
const searchKeyword = ref('')
const fileList = ref<any[]>([])

// 路径缓存
const pathCache = ref<Record<string, string>>({})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载回收站文件列表
const loadFiles = async () => {
  loading.value = true
  try {
    const response = await fileApi.list({
      page: pagination.page,
      size: pagination.pageSize,
      name: searchKeyword.value || undefined,
      isDelete: 1,
      orderCol: 'create_time',
      orderType: 'desc'
    })

    if (response && response.data && response.data.data) {
      fileList.value = response.data.data.records
      pagination.total = response.data.data.total
      await resolvePaths()
    }
  } catch (error) {
    console.error('加载回收站失败:', error)
    ElMessage.error('加载回收站失败')
  } finally {
    loading.value = false
  }
}

// 刷新文件列表
const refreshFiles = () => {
  loadFiles()
}

// 搜索文件
const handleSearch = () => {
  pagination.page = 1
  loadFiles()
}

// 恢复文件
const restoreFile = async (file: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要恢复${file.isDir === 1 ? '目录' : '文件'}"${file.name}"吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    loading.value = true
    await fileApi.restore(file.drawId)

    ElMessage.success('恢复成功')
    loadFiles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复失败:', error)
      ElMessage.error('恢复失败')
    }
  } finally {
    loading.value = false
  }
}

// 彻底删除
const permanentlyDelete = async (file: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要彻底删除${file.isDir === 1 ? '目录' : '文件'}"${file.name}"吗？此操作无法撤销！`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    loading.value = true
    await fileApi.clean(file.drawId)

    ElMessage.success('彻底删除成功')
    loadFiles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('彻底删除失败:', error)
      ElMessage.error('彻底删除失败')
    }
  } finally {
    loading.value = false
  }
}

// 清空回收站
const clearAllTrash = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清空回收站吗？此操作将删除所有已删除的文件，且无法撤销！',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    loading.value = true
    const allDeletedResponse = await fileApi.list({
      page: 1,
      size: 9999,
      isDelete: 1
    })
    const allDeletedIds = (allDeletedResponse.data.data?.records || []).map((item: any) => item.drawId)
    if (allDeletedIds.length > 0) {
      await fileApi.deleteFiles(allDeletedIds)
    }

    ElMessage.success('清空回收站成功')
    loadFiles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空回收站失败:', error)
      ElMessage.error('清空回收站失败')
    }
  } finally {
    loading.value = false
  }
}

// 获取文件完整路径
const resolvePaths = async () => {
  const dirIds = new Set<string>()
  for (const file of fileList.value) {
    if (file.parentDirId && file.parentDirId !== 0 && file.parentDirId !== '0') {
      dirIds.add(String(file.parentDirId))
    }
  }
  if (dirIds.size === 0) return

  for (const dirId of dirIds) {
    if (pathCache.value[dirId]) continue
    try {
      const chain: string[] = []
      let currentId: string | number = dirId
      let depth = 0
      while (currentId && currentId !== '0' && currentId !== 0 && depth < 10) {
        const res = await fileApi.get(String(currentId))
        const dir = res?.data?.data
        if (dir && dir.isDir === 1) {
          chain.unshift(dir.name)
          currentId = dir.parentDirId
        } else {
          break
        }
        depth++
      }
      pathCache.value[dirId] = chain.length > 0 ? '根目录/' + chain.join('/') : '根目录'
    } catch {
      pathCache.value[dirId] = '根目录'
    }
  }
}

const getFilePath = (row: any) => {
  if (!row.parentDirId || row.parentDirId === 0 || row.parentDirId === '0') {
    return '根目录'
  }
  return pathCache.value[String(row.parentDirId)] || '根目录'
}

// 分页变更
const handlePageChange = (page: number) => {
  pagination.page = page
  loadFiles()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  loadFiles()
}

// 初始化
onMounted(() => {
  loadFiles()
})
</script>

<style scoped lang="scss">
.trash-files {
  padding: 20px;

  .toolbar {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .file-name-cell {
    display: flex;
    align-items: center;
    gap: 8px;

    .file-name-info {
      display: flex;
      flex-direction: column;
      overflow: hidden;

      .file-path {
        font-size: 12px;
        color: #909399;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        cursor: default;
      }
    }

    .text-muted {
      color: #909399;
    }
  }
}
</style>