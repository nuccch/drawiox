import { http } from '@/utils/request'

interface LoginParams {
  userName: string
  password: string
}

interface RegisterParams {
  userName: string
  nickName: string
  email: string
  password: string
}

interface UserInfo {
  id: number
  userId: number
  userName: string
  nickName: string
  email: string
  roles: string[]
  avatar?: string
}

interface LoginResponse {
  token: string
  nickName: string
  userName: string
}

export const authApi = {
  // 用户登录 - GET请求，参数通过URL传递
  login(params: LoginParams) {
    return http.get<LoginResponse>('/login', {
      params: params
    })
  },

  // 用户注册 - POST请求
  register(params: RegisterParams) {
    return http.post('/user/register', params)
  },

  // 用户登出 - GET请求
  logout() {
    return http.get('/logout')
  },

  // 获取用户信息
  getUserInfo() {
    return http.get<UserInfo>('/user/info')
  },

  // 更新用户信息
  updateUserInfo(params: Partial<UserInfo>) {
    return http.post('/user/update', params)
  },

  // 修改密码
  changePassword(params: { oldPassword: string; newPassword: string }) {
    return http.post('/user/change-password', params)
  }
}