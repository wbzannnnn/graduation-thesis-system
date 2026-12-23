import type { BaseEntity, UserBaseInfo } from './common'

export interface User extends UserBaseInfo, BaseEntity {
  studentId?: string
  teacherId?: string
  status: 'active' | 'inactive'
}

export interface UserQueryParams {
  keyword?: string
  role?: string
  college?: string
  status?: string
  page?: number
  size?: number
}

export interface CreateUserRequest {
  username: string
  password: string
  name: string
  role: string
  college: string
  studentId?: string
  teacherId?: string
  email?: string
  phone?: string
}

export interface TopicReviewRequest {
  topicId: string
  status: 'approved' | 'rejected'
  feedback?: string
}

export interface SimilarTopic {
  topicId: string
  title: string
  similarity: number
  teacherName: string
  status: string
}
