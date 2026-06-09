import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: {
      title: '用户登录',
      requiresAuth: false,
      hideInMenu: true
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: {
      title: '用户注册',
      requiresAuth: false,
      hideInMenu: true
    }
  },
  // 独立的全屏绘图编辑器页面
  {
    path: '/draw/:id?',
    name: 'DrawEditor',
    component: () => import('@/views/draw/DrawEditorFullscreen.vue'),
    meta: {
      title: '绘图编辑',
      requiresAuth: true,
      hideInMenu: true,
      fullscreen: true
    }
  },
  {
    path: '/',
    component: () => import('@/layouts/DefaultLayout.vue'),
    redirect: '/dashboard',
    meta: {
      requiresAuth: true
    },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: {
          title: '控制台',
          icon: 'Odometer',
          requiresAuth: true
        }
      },
      {
        path: 'files',
        name: 'FileManager',
        component: () => import('@/views/file/FileManager.vue'),
        meta: {
          title: '我的文件',
          icon: 'Folder',
          requiresAuth: true
        }
      },
      {
        path: 'shared',
        name: 'SharedFiles',
        component: () => import('@/views/file/SharedFiles.vue'),
        meta: {
          title: '共享文件',
          icon: 'Share',
          requiresAuth: true
        }
      },
      {
        path: 'recent',
        name: 'RecentFiles',
        component: () => import('@/views/file/RecentFiles.vue'),
        meta: {
          title: '最近文件',
          icon: 'Clock',
          requiresAuth: true
        }
      },
      {
        path: 'trash',
        name: 'TrashFiles',
        component: () => import('@/views/file/TrashFiles.vue'),
        meta: {
          title: '回收站',
          icon: 'Delete',
          requiresAuth: true
        }
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: () => import('@/views/user/UserManagement.vue'),
        meta: {
          title: '用户管理',
          icon: 'User',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/UserProfile.vue'),
        meta: {
          title: '个人资料',
          icon: 'UserFilled',
          requiresAuth: true,
          hideInMenu: true
        }
      },
      {
        path: 'settings',
        name: 'UserSettings',
        component: () => import('@/views/user/UserSettings.vue'),
        meta: {
          title: '系统设置',
          icon: 'Setting',
          requiresAuth: true,
          hideInMenu: true
        }
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: {
      title: '页面不存在',
      requiresAuth: false,
      hideInMenu: true
    }
  },
  {
    path: '/500',
    name: 'ServerError',
    component: () => import('@/views/error/500.vue'),
    meta: {
      title: '服务器错误',
      requiresAuth: false,
      hideInMenu: true
    }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(_to, _from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 动态标题
router.beforeEach((to, _from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - DrawioX` : 'DrawioX'
  next()
})

export default router