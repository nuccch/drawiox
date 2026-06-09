import type { Router } from 'vue-router'
import { useAuthStore } from '@/stores/modules/auth'
import { ElMessage } from 'element-plus'

export function setupRouterGuards(router: Router) {
  // 全局前置守卫
  router.beforeEach((to, _from, next) => {
    const authStore = useAuthStore()

    // 检查是否需要认证
    if (to.meta.requiresAuth !== false) {
      if (!authStore.isLoggedIn) {
        ElMessage.warning('请先登录')
        next({
          path: '/login',
          query: { redirect: to.fullPath }
        })
        return
      }

      // 检查角色权限
      if (to.meta.roles && Array.isArray(to.meta.roles)) {
        const userRoles = authStore.user?.roles || []
        const hasPermission = to.meta.roles.some((role: string) =>
          userRoles.includes(role)
        )

        if (!hasPermission) {
          ElMessage.error('您没有权限访问此页面')
          next('/403')
          return
        }
      }
    }

    // 如果已登录且访问登录页，重定向到首页
    if (to.path === '/login' && authStore.isLoggedIn) {
      next('/dashboard')
      return
    }

    next()
  })

  // 全局后置钩子
  router.afterEach((to) => {
    // 可以在这里添加页面访问统计等逻辑
    console.log(`导航到: ${to.path}`)
  })

  // 全局错误处理
  router.onError((error) => {
    console.error('路由错误:', error)
    ElMessage.error('页面加载失败，请重试')
  })
}