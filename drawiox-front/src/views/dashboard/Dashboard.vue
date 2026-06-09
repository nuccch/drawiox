<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :span="6" v-for="stat in statistics" :key="stat.title">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color }">
              <el-icon :size="24"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value" @click="router.push(stat.route)">{{ stat.value }}</div>
              <div class="stat-title">{{ stat.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 欢迎信息 -->
    <el-card class="welcome-card" style="margin-top: 20px">
      <div class="welcome-content">
        <h2>欢迎使用 DrawioX</h2>
        <p>DrawioX是基于Drawio的在线绘图工具，支持流程图、网络图、UML图等多种图表类型。</p>
        <div class="welcome-actions">
          <el-button type="primary" size="large" @click="createNewDrawing">
            <el-icon><Plus /></el-icon>
            新建绘图
          </el-button>
          <el-button size="large" @click="goToFiles">
            <el-icon><Folder /></el-icon>
            我的文件
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 最近文件 -->
    <el-card class="recent-files-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>最近文件</span>
          <el-button text @click="goToRecent">查看全部</el-button>
        </div>
      </template>
      <div v-if="recentFiles.length > 0" class="recent-files">
        <div
          v-for="file in recentFiles"
          :key="file.id"
          class="file-item"
          @click="openFile(file)"
        >
          <div class="file-icon">
            <el-icon :size="32"><Document /></el-icon>
            <span v-if="file.shared === 1" class="shared-badge" title="已共享">
              <el-icon :size="12"><Share /></el-icon>
            </span>
          </div>
          <div class="file-info">
            <div class="file-name">{{ file.name }}</div>
            <div class="file-time">{{ file.updateTime }}</div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无最近文件" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Folder,
  Document,
  Share,
  Clock,
  Plus
} from '@element-plus/icons-vue'
import { fileApi } from '@/api/modules/file'

const router = useRouter()

const statistics = ref([
  {
    title: '我的文件',
    value: '0',
    icon: Folder,
    color: '#409eff',
    route: '/files'
  },
  {
    title: '共享文件',
    value: '0',
    icon: Share,
    color: '#67c23a',
    route: '/shared'
  },
  {
    title: '最近修改',
    value: '0',
    icon: Clock,
    color: '#e6a23c',
    route: '/recent'
  },
  {
    title: '回收站',
    value: '0',
    icon: Document,
    color: '#f56c6c',
    route: '/trash'
  }
])

const recentFiles = ref<Array<{ id: string; name: string; updateTime: string; shared: number }>>([])

const loadStatistics = async () => {
  const sevenDaysAgo = new Date()
  sevenDaysAgo.setDate(sevenDaysAgo.getDate() - 7)
  const sevenDaysAgoStr = sevenDaysAgo.toISOString().replace('T', ' ').substring(0, 19)

  try {
    const [myFilesRes, sharedRes, recentModRes, trashRes, recentListRes] = await Promise.all([
      fileApi.list({ page: 1, size: 1, isDelete: 0, isDir: 0 }),
      fileApi.getSharedList({ page: 1, size: 1 }),
      fileApi.list({ page: 1, size: 1, isDelete: 0, isDir: 0, modifyTimeBegin: sevenDaysAgoStr }),
      fileApi.list({ page: 1, size: 1, isDelete: 1 }),
      fileApi.list({ page: 1, size: 8, isDelete: 0, isDir: 0, orderCol: 'modify_time', orderType: 'desc' })
    ])

    if (myFilesRes?.data?.data) {
      statistics.value[0].value = String(myFilesRes.data.data.total)
    }
    if (sharedRes?.data?.data) {
      statistics.value[1].value = String(sharedRes.data.data.total)
    }
    if (recentModRes?.data?.data) {
      statistics.value[2].value = String(recentModRes.data.data.total)
    }
    if (trashRes?.data?.data) {
      statistics.value[3].value = String(trashRes.data.data.total)
    }
    if (recentListRes?.data?.data) {
      recentFiles.value = recentListRes.data.data.records.map((item: any) => ({
        id: item.drawId,
        name: item.name,
        updateTime: item.modifyTime,
        shared: item.shared
      }))
    }
  } catch (error) {
    console.error('加载控制台数据失败:', error)
  }
}

onMounted(() => {
  loadStatistics()
})

const createNewDrawing = () => {
  router.push({ path: '/draw', query: { source: 'dashboard' } })
}

const goToFiles = () => {
  router.push('/files')
}

const goToRecent = () => {
  router.push('/recent')
}

const openFile = (file: any) => {
  router.push({ path: `/draw/${file.id}`, query: { source: 'dashboard' } })
}
</script>

<style scoped lang="scss">
.dashboard {
  padding: 20px;
}

.stat-card {
  :deep(.el-card__body) {
    padding: 20px;
  }
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
  cursor: pointer;

  &:hover {
    text-decoration: none;
    color: #409eff;
  }
}

.stat-title {
  font-size: 14px;
  color: #666;
}

.welcome-card {
  :deep(.el-card__body) {
    padding: 30px;
  }
}

.welcome-content {
  text-align: center;

  h2 {
    font-size: 24px;
    color: #333;
    margin-bottom: 10px;
  }

  p {
    font-size: 14px;
    color: #666;
    margin-bottom: 20px;
  }
}

.welcome-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.recent-files {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
}

.file-item {
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    border-color: #409eff;
    box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
  }
}

.file-icon {
  position: relative;
  display: flex;
  justify-content: center;
  margin-bottom: 10px;
  color: #409eff;

  .shared-badge {
    position: absolute;
    top: -4px;
    right: -4px;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 18px;
    height: 18px;
    border-radius: 50%;
    background: #67c23a;
    color: #fff;
  }
}

.file-info {
  text-align: center;
}

.file-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-time {
  font-size: 12px;
  color: #999;
}
</style>