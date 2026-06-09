<template>
  <div class="file-manager">
    <div class="toolbar">
      <el-button type="primary" @click="showCreateDialog">
        <el-icon><FolderAdd /></el-icon>
        新建目录
      </el-button>
      <el-button type="primary" @click="createNewDrawing">
        <el-icon><Edit /></el-icon>
        新建绘图
      </el-button>
      <el-button @click="refreshFiles">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索文件"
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

    <!-- 面包屑导航 -->
    <el-breadcrumb class="breadcrumb" separator="/">
      <el-breadcrumb-item>
        <a @click="navigateToRoot">根目录</a>
      </el-breadcrumb-item>
      <el-breadcrumb-item
        v-for="(item, index) in breadcrumbItems"
        :key="index"
      >
        <a @click="navigateToDir(item)">{{ item.name }}</a>
      </el-breadcrumb-item>
    </el-breadcrumb>

    <!-- 文件列表 -->
    <el-table
      :data="fileList"
      v-loading="loading"
      style="margin-top: 20px"
    >
      <el-table-column prop="name" label="文件名" min-width="200" class-name="file-name-col">
        <template #default="{ row }">
          <div class="file-name-cell">
            <span class="file-icon-wrap">
              <el-icon :size="20" :color="row.isDir === 1 ? '#67c23a' : '#409eff'">
                <component :is="row.isDir === 1 ? Folder : Document" />
              </el-icon>
              <span v-if="row.isDir !== 1 && row.shared === 1" class="shared-badge" title="已共享">
                <el-icon :size="10"><Share /></el-icon>
              </span>
            </span>
            <span class="file-name-text" @click.stop="handleRowClick(row)">{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="是否共享" width="120">
        <template #default="{ row }">
          <el-switch
            v-if="row.isDir != 1"
            :model-value="row.shared == 1"
            @change="(val) => handleShareChange(row, val)"
            @click.stop
          />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column prop="modifyTime" label="更新时间" width="180" />
      <el-table-column label="操作" width="280" fixed="right" class-name="actions-col">
        <template #default="{ row }">
          <el-button
            v-if="row.isDir !== 1"
            type="primary"
            text
            @click.stop="openFile(row)"
          >
            编辑
          </el-button>
          <el-button
            type="primary"
            text
            @click.stop="showRenameDialog(row)"
          >
            重命名
          </el-button>
          <el-button
            type="warning"
            text
            @click.stop="showMoveDialog(row)"
          >
            移动
          </el-button>
          <el-button
            type="danger"
            text
            @click.stop="deleteFile(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      :current-page="pagination.page"
      :page-size="pagination.pageSize"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px; justify-content: flex-end"
      @size-change="handleSizeChange"
      @current-change="handlePageChange"
    />

    <!-- 新建目录对话框 -->
    <el-dialog
      v-model="createDialogVisible"
      title="新建目录"
      width="400px"
    >
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="目录名称">
          <el-input v-model="createForm.name" placeholder="请输入目录名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateDir">确定</el-button>
      </template>
    </el-dialog>

    <!-- 重命名对话框 -->
    <el-dialog
      v-model="renameDialogVisible"
      title="重命名"
      width="400px"
    >
      <el-form :model="renameForm" label-width="80px">
        <el-form-item label="新名称">
          <el-input v-model="renameForm.name" placeholder="请输入新名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRename">确定</el-button>
      </template>
    </el-dialog>
    <!-- 移动文件对话框 -->
    <el-dialog
      v-model="moveDialogVisible"
      title="移动到..."
      width="500px"
    >
      <div class="move-dialog-content">
        <div class="move-tip">将"{{ moveForm.name }}"移动到：</div>
        <div style="max-height: 300px; overflow-y: auto; margin-top: 12px">
          <el-tree
            :data="dirTreeData"
            :props="{ children: 'children', label: 'title' }"
            node-key="key"
            highlight-current
            @node-click="handleTreeSelect"
          />
        </div>
        <div v-if="!hasDirTreeData" style="color: #909399; text-align: center; padding: 20px 0;">
          暂无可用的目录
        </div>
      </div>
      <template #footer>
        <el-button @click="moveDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="moveSelectedDirId === undefined" @click="handleMove">确定</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  FolderAdd,
  Edit,
  Refresh,
  Search,
  Folder,
  Document,
  Share
} from '@element-plus/icons-vue'
import { fileApi } from '@/api/modules/file'

const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(false)
const searchKeyword = ref('')
const fileList = ref<any[]>([])
const breadcrumbItems = ref<any[]>([])
const currentDirId = ref<number | string>(0)

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const createDialogVisible = ref(false)
const renameDialogVisible = ref(false)
const moveDialogVisible = ref(false)

// 表单
const createForm = reactive({
  name: ''
})

const renameForm = reactive({
  id: 0,
  name: ''
})

const moveForm = reactive({
  drawId: 0,
  name: ''
})
const moveSelectedDirId = ref<string | undefined>(undefined)
const dirTreeData = ref<any[]>([])
const hasDirTreeData = ref(false)

// 加载文件列表
const loadFiles = async () => {
  loading.value = true
  try {
    const response = await fileApi.list({
      parentDirId: currentDirId.value,
      page: pagination.page,
      size: pagination.pageSize,
      name: searchKeyword.value || undefined,
      isDelete: 0
    })

    if (response && response.data && response.data.data) {
      fileList.value = response.data.data.records
      pagination.total = response.data.data.total
    }
  } catch (error) {
    console.error('加载文件列表失败:', error)
    ElMessage.error('加载文件列表失败')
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

// 导航到根目录
const navigateToRoot = () => {
  currentDirId.value = 0
  breadcrumbItems.value = []
  router.replace({ query: {} })
  loadFiles()
}

// 导航到目录
const navigateToDir = (dir: any) => {
  currentDirId.value = dir.drawId
  // 更新面包屑
  const index = breadcrumbItems.value.findIndex(item => item.drawId === dir.drawId)
  if (index !== -1) {
    breadcrumbItems.value = breadcrumbItems.value.slice(0, index + 1)
  } else {
    breadcrumbItems.value.push(dir)
  }
  router.replace({ query: { parentDirId: dir.drawId } })
  loadFiles()
}

// 点击行
const handleRowClick = (row: any) => {
  if (row.isDir === 1) {
    navigateToDir(row)
  } else {
    openFile(row)
  }
}

// 打开文件 - 在当前标签页中打开
const openFile = (file: any) => {
  router.push({ path: `/draw/${file.drawId}`, query: { parentDirId: currentDirId.value, source: 'files', page: pagination.page, pageSize: pagination.pageSize } })
}

// 新建绘图 - 在当前标签页中打开
const createNewDrawing = async () => {
  try {
    // 先创建文件ID
    const response = await fileApi.createId()
    if (response && response.data && response.data.data) {
      const fileId = response.data.data
      router.push({ path: `/draw/${fileId}`, query: { parentDirId: currentDirId.value, source: 'files', page: pagination.page, pageSize: pagination.pageSize } })
    }
  } catch (error) {
    console.error('创建绘图失败:', error)
    ElMessage.error('创建绘图失败')
  }
}

// 显示新建目录对话框
const showCreateDialog = () => {
  createForm.name = ''
  createDialogVisible.value = true
}

// 创建目录
const handleCreateDir = async () => {
  if (!createForm.name.trim()) {
    ElMessage.warning('请输入目录名称')
    return
  }

  loading.value = true
  try {
    await fileApi.save({
      name: createForm.name,
      isDir: 1,
      parentDirId: currentDirId.value,
      isDelete: 0,
      shared: 0
    })

    ElMessage.success('创建目录成功')
    createDialogVisible.value = false
    loadFiles()
  } catch (error) {
    console.error('创建目录失败:', error)
    ElMessage.error('创建目录失败')
  } finally {
    loading.value = false
  }
}

// 显示重命名对话框
const showRenameDialog = (file: any) => {
  renameForm.id = file.drawId
  renameForm.name = file.name
  renameDialogVisible.value = true
}

// 重命名
const handleRename = async () => {
  if (!renameForm.name.trim()) {
    ElMessage.warning('请输入新名称')
    return
  }

  loading.value = true
  try {
    await fileApi.updateInfo({
      drawId: renameForm.id,
      name: renameForm.name
    })

    ElMessage.success('重命名成功')
    renameDialogVisible.value = false
    loadFiles()
  } catch (error) {
    console.error('重命名失败:', error)
    ElMessage.error('重命名失败')
  } finally {
    loading.value = false
  }
}

// 显示移动对话框
const showMoveDialog = async (file: any) => {
  moveForm.drawId = file.drawId
  moveForm.name = file.name
  moveSelectedDirId.value = undefined
  hasDirTreeData.value = false
  moveDialogVisible.value = true

  try {
    const res = await fileApi.getDirTree()
    const raw = res?.data?.data
    if (raw && Array.isArray(raw)) {
      const filtered = filterSelfAndDescendants(raw, String(file.drawId))
      dirTreeData.value = filtered
      hasDirTreeData.value = filtered.length > 0
    } else {
      dirTreeData.value = []
      hasDirTreeData.value = false
    }
  } catch {
    dirTreeData.value = []
    hasDirTreeData.value = false
  }
}

// 从目录树中移除指定节点及其所有后代
const filterSelfAndDescendants = (nodes: any[], excludeKey: string): any[] => {
  return nodes.reduce<any[]>((acc, node) => {
    if (String(node.key) === excludeKey) return acc
    const filteredChildren = node.children ? filterSelfAndDescendants(node.children, excludeKey) : []
    acc.push({ ...node, children: filteredChildren })
    return acc
  }, [])
}

// 树节点选择
const handleTreeSelect = (node: any) => {
  moveSelectedDirId.value = node.key
}

// 执行移动
const handleMove = async () => {
  const targetDirId = moveSelectedDirId.value

  loading.value = true
  try {
    await fileApi.move({
      drawId: String(moveForm.drawId),
      targetDirId: targetDirId!
    })
    ElMessage.success('移动成功')
    moveDialogVisible.value = false
    loadFiles()
  } catch (error) {
    console.error('移动失败:', error)
    ElMessage.error('移动失败')
  } finally {
    loading.value = false
  }
}

// 删除文件
const deleteFile = async (file: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除${file.isDir === 1 ? '目录' : '文件'}"${file.name}"吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    loading.value = true
    await fileApi.delete(file.drawId)

    ElMessage.success('删除成功')
    loadFiles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  } finally {
    loading.value = false
  }
}

// 共享状态变更
const handleShareChange = async (file: any, value: string | number | boolean) => {
  const isShared = Boolean(value)
  loading.value = true
  try {
    await fileApi.updateShared({
      drawId: file.drawId,
      shared: isShared ? 1 : 0
    })

    file.shared = isShared ? 1 : 0
    ElMessage.success(isShared ? '已开启共享' : '已关闭共享')
  } catch (error) {
    console.error('更新共享状态失败:', error)
    ElMessage.error('操作失败')
  } finally {
    loading.value = false
  }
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

// Build breadcrumb by walking up the parent chain
const buildBreadcrumb = async (drawId: string) => {
  const chain: any[] = []
  let currentId: string | number = drawId
  const maxDepth = 10
  while (currentId && currentId !== '0' && currentId !== 0 && chain.length < maxDepth) {
    try {
      const res = await fileApi.get(String(currentId))
      const dir = res?.data?.data
      if (dir && dir.isDir === 1) {
        chain.unshift(dir)
        currentId = dir.parentDirId
      } else {
        break
      }
    } catch {
      break
    }
  }
  breadcrumbItems.value = chain
}

// 初始化
onMounted(async () => {
  // Restore directory from query param (e.g., returning from draw editor)
  const q = route.query.parentDirId
  const id = Array.isArray(q) ? q[0] : q
  if (id) {
    currentDirId.value = /^\d+$/.test(id as string) ? id as string : (Number(id) || 0)
    // Reconstruct breadcrumb from parent chain
    await buildBreadcrumb(String(id))
  }
  // Restore pagination from query param
  const p = route.query.page
  if (p) pagination.page = Number(p)
  const s = route.query.pageSize
  if (s) pagination.pageSize = Number(s)
  loadFiles()
})
</script>

<style scoped lang="scss">
.file-manager {
  :deep(.file-name-col .cell) {
    overflow: visible;
  }

  .toolbar {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 20px;
  }

  .breadcrumb {
    margin-bottom: 20px;

    :deep(.el-breadcrumb__item) {
      .el-breadcrumb__inner {
        color: #409eff;
        cursor: pointer;

        &:hover {
          text-decoration: none;
        }
      }
    }
  }

  :deep(.el-table__body-wrapper .el-table__cell.is-right) {
    white-space: nowrap;
  }

  .file-name-cell {
    display: flex;
    align-items: center;
    gap: 8px;

    .file-icon-wrap {
      position: relative;
      display: inline-flex;

      .shared-badge {
        position: absolute;
        top: -2px;
        right: -4px;
        display: flex;
        align-items: center;
        justify-content: center;
        width: 14px;
        height: 14px;
        border-radius: 50%;
        background: #67c23a;
        color: #fff;
      }
    }

    > span:not(.file-icon-wrap) {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .file-name-text {
    cursor: pointer;
    color: #409eff;
  }
}

:deep(.actions-col .cell) {
  display: flex;
  align-items: center;
  gap: 0;
  cursor: default;
}

:deep(.actions-col .el-button) {
  padding: 8px 6px;
}

:deep(.actions-col .el-button + .el-button) {
  margin-left: 0;
}
</style>