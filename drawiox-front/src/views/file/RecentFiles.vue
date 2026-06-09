<template>
  <div class="recent-files">
    <div class="toolbar">
      <el-button @click="refreshFiles">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索最近文件"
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
            <span class="file-icon-wrap">
              <el-icon :size="20" color="#409eff">
                <Document />
              </el-icon>
              <span v-if="row.shared === 1" class="shared-badge" title="已共享">
                <el-icon :size="10"><Share /></el-icon>
              </span>
            </span>
            <div class="file-name-info">
              <span>{{ row.name }}</span>
              <span class="file-path" :title="getFilePath(row)">{{ getFilePath(row) }}</span>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="modifyTime" label="修改时间" width="180" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.isDir !== 1"
            type="primary"
            text
            @click="openFile(row)"
          >
            编辑
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty
      v-if="!loading && fileList.length === 0"
      description="暂无最近文件"
    />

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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Search,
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

// 路径缓存
const pathCache = ref<Record<string, string>>({})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载最近文件列表
const loadFiles = async () => {
  loading.value = true
  try {
    const response = await fileApi.list({
        page: pagination.page,
        size: pagination.pageSize,
        name: searchKeyword.value || undefined,
        isDelete: 0,
        isDir: 0,
        orderCol: 'modify_time',
        orderType: 'desc'
      })

      if (response && response.data && response.data.data) {
        fileList.value = response.data.data.records
        pagination.total = response.data.data.total
        await resolvePaths()
      }
  } catch (error) {
    console.error('加载最近文件失败:', error)
    ElMessage.error('加载最近文件失败')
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

// 打开文件
const openFile = (file: any) => {
  router.push({ path: `/draw/${file.drawId}`, query: { source: 'recent', page: pagination.page, pageSize: pagination.pageSize } })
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
  const p = route.query.page
  if (p) pagination.page = Number(p)
  const s = route.query.pageSize
  if (s) pagination.pageSize = Number(s)
  loadFiles()
})
</script>

<style scoped lang="scss">
.recent-files {
  padding: 20px;

  .toolbar {
    display: flex;
    align-items: center;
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
  }
}
</style>