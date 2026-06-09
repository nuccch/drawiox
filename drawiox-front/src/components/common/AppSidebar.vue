<template>
  <el-menu
    :default-active="activeMenu"
    class="sidebar-menu"
    @select="handleSelect"
  >
    <el-menu-item
      v-for="item in menuItems"
      :key="item.path"
      :index="item.path"
    >
      <el-icon><component :is="item.icon" /></el-icon>
      <span>{{ item.title }}</span>
    </el-menu-item>
  </el-menu>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Odometer,
  Folder,
  Share,
  Clock,
  Delete,
  User
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/modules/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

interface MenuItem {
  path: string
  title: string
  icon: any
  roles?: string[]
}

const menuItems = computed<MenuItem[]>(() => {
  const items: MenuItem[] = [
    {
      path: '/dashboard',
      title: '控制台',
      icon: Odometer
    },
    {
      path: '/files',
      title: '我的文件',
      icon: Folder
    },
    {
      path: '/shared',
      title: '共享文件',
      icon: Share
    },
    {
      path: '/recent',
      title: '最近文件',
      icon: Clock
    },
    {
      path: '/trash',
      title: '回收站',
      icon: Delete
    }
  ]

  // 如果是管理员，添加用户管理菜单
  if (authStore.isAdmin) {
    items.push({
      path: '/users',
      title: '用户管理',
      icon: User,
      roles: ['admin']
    })
  }

  return items
})

const activeMenu = computed(() => route.path)

const handleSelect = (path: string) => {
  router.push(path)
}
</script>

<style scoped lang="scss">
.sidebar-menu {
  border-right: none;
  height: 100%;

  :deep(.el-menu-item) {
    height: 45px;
    line-height: 45px;
    font-size: 14px;

    &.is-active {
      background-color: #ecf5ff;
      color: #409eff;
      font-weight: bold;
    }

    &:hover {
      background-color: #f5f7fa;
    }
  }

  :deep(.el-icon) {
    margin-right: 8px;
    font-size: 16px;
  }
}
</style>