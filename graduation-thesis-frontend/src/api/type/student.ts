import type { BaseEntity } from './common'

export interface Topic extends BaseEntity {
  title: string
  description: string
  requirements?: string
  teacherId: string
  teacherName: string
  college: string
  status: 'pending' | 'approved' | 'rejected'
  maxStudents: number
  currentApplications: number
  tags?: string[]
}

export interface Application extends BaseEntity {
  studentId: string
  studentName: string
  topicId: string
  topicTitle: string
  teacherId: string
  teacherName: string
  status: 'pending' | 'approved' | 'rejected'
  feedback?: string
}

export interface TopicQueryParams {
  keyword?: string
  college?: string
  status?: string
  teacherId?: string
  page?: number
  size?: number
}
