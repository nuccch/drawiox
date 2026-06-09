import { http } from '@/utils/request'

interface DrawFile {
  drawId: string
  name: string
  fileAddr?: string
  content?: string
  base64?: string
  fileSize: number
  userId: number
  parentDirId: string | number
  isDir: number
  isDelete: number
  shared: number
  watchTotal: number
  submitNickName?: string
  createTime: string
  modifyTime: string
}

interface FileListResponse {
  records: DrawFile[]
  total: number
  size: number
  current: number
}

export const fileApi = {
  // 创建文档ID
  createId() {
    return http.get<string>('/draw/createId')
  },

  // 获取文件信息
  get(drawId: string) {
    return http.get<DrawFile>('/draw/get', {
      params: { drawId }
    })
  },

  // 保存文件
  save(data: Partial<DrawFile>) {
    return http.post<string>('/draw/save', data)
  },

  // 更新文件信息（不更新文件内容）
  updateInfo(data: Partial<DrawFile>) {
    return http.post('/draw/update', data)
  },

  // 获取文件列表
  list(params: {
    page?: number
    size?: number
    fileName?: string
    parentId?: number
    parentDirId?: number
    name?: string
    isDelete?: number
    isDir?: number
    modifyTimeBegin?: string
    orderCol?: string
    orderType?: string
  }) {
    return http.post<FileListResponse>('/draw/list', params)
  },

  // 删除文件或目录
  delete(drawId: number, delFile: number = 1) {
    return http.delete(`/draw/del/${drawId}`, {
      params: { delFile }
    })
  },

  // 清空已删除的文件或目录
  clean(drawId: number) {
    return http.delete(`/draw/clean/${drawId}`)
  },

  // 恢复已删除的文件或目录
  restore(drawId: number) {
    return http.delete(`/draw/restore/${drawId}`)
  },

  // 批量删除文件（物理删除）
  deleteFiles(ids: number[]) {
    return http.delete('/draw/delFiles', {
      data: ids
    })
  },

  // 更新共享状态
  updateShared(params: { drawId: number; shared: number }) {
    return http.post('/draw/updateShared', params)
  },

  // 移动文件到指定目录
  move(params: { drawId: string | number; targetDirId: string | number }) {
    return http.post('/draw/move', params)
  },

  // 获取目录树
  getDirTree() {
    return http.get<Array<{ id: number; name: string; children?: any[] }>>('/draw/dirTree')
  },

  // 获取共享文件列表
  getSharedList(params: {
    page?: number
    size?: number
  }) {
    return http.post<FileListResponse>('/draw/getSharedList', params)
  }
}