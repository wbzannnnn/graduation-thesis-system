// 基础实体类型
export interface BaseEntity {
  id: string
  createTime: string
  updateTime?: string
}

// 用户基础信息
export interface UserBaseInfo {
  id: string
  name: string
  role: 'student' | 'teacher' | 'admin'
  college: string
  email?: string
  phone?: string
}

// 文件上传响应
export interface UploadResponse {
  url: string
  name: string
  size: number
}
