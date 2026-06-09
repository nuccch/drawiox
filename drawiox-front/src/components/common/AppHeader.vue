<template>
  <div class="app-header">
    <div class="header-left">
      <div class="logo">
        <img src="/images/logo.svg" alt="DrawioX" />
        <span class="logo-text">DrawioX</span>
      </div>
    </div>

    <div class="header-right">
      <span class="welcome-text">{{ welcomeText }}</span>

      <el-dropdown @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="32" :src="userAvatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <span class="user-name">{{ userName }}</span>
          <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>
              个人资料
            </el-dropdown-item>
            <el-dropdown-item command="settings">
              <el-icon><Setting /></el-icon>
              系统设置
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, ArrowDown, Setting, SwitchButton } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/modules/auth'

const router = useRouter()
const authStore = useAuthStore()

const userName = computed(() => authStore.user?.nickName || authStore.user?.userName || '用户')
const userAvatar = computed(() => authStore.user?.avatar || '')

// 根据时间生成欢迎语
const welcomeText = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨还在加班！注意身体！'
  if (hour < 9) return '早安！'
  if (hour < 12) return '上午好！'
  if (hour < 14) return '中午好！'
  if (hour < 17) return '下午好！'
  if (hour < 19) return '傍晚好！'
  if (hour < 22) return '晚上好！'
  return '亲，该休息了！'
})

const handleCommand = async (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const result = await authStore.logout()
        if (result.success) {
          ElMessage.success('退出登录成功')
          router.push('/login')
        } else {
          ElMessage.error('退出登录失败')
        }
      } catch (error) {
        // 用户取消操作
      }
      break
  }
}
</script>

<style scoped lang="scss">
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  width: fit-content;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;

  img {
    width: 40px;
    height: 40px;
    border-radius: 5px;
  }

  .logo-text {
    font-size: 18px;
    font-weight: bold;
    color: #333;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
  width: fit-content;
}

.welcome-text {
  font-size: 14px;
  color: #666;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;

  &:hover {
    background-color: rgba(0, 0, 0, 0.05);
  }

  .user-name {
    font-size: 14px;
    color: #333;
  }

  .dropdown-icon {
    font-size: 12px;
    color: #999;
  }
}
</style>