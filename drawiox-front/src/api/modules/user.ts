import { http } from '@/utils/request'

interface SysUser {
  userId: number
  userName: string
  nickName: string
  email: string
  status: number
  createTime: string
  modifyTime: string
}

interface UserListResponse {
  records: SysUser[]
  total: number
  size: number
  current: number
}

export const userApi = {
  // 获取用户列表（管理员权限）
  list(params: {
    page?: number
    size?: number
    userName?: string
    status?: number
  }) {
    return http.post<UserListResponse>('/user/list', params)
  },

  // 禁用用户
  disable(userId: string) {
    return http.post(`/user/disable/${userId}`)
  },

  // 启用用户
  enable(userId: string) {
    return http.post(`/user/enable/${userId}`)
  },

  // 获取用户信息
  getUserById(userId: string) {
    return http.get<SysUser>('/user/get', {
      params: { userId }
    })
  },

  // 更新个人资料
  updateProfile(data: { nickName: string; email: string }) {
    return http.post('/user/updateProfile', data)
  }
}