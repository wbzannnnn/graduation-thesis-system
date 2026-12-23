import type { BaseEntity } from './base'

// 项目实体类型（继承基础实体，和后端Project实体匹配）
export interface Project extends BaseEntity {
  title: string // 项目标题
  teacherId: string // 教师ID（和UserBaseInfo的id对应）
  teacherName?: string // 教师姓名（可选，后端联表查询返回）
  major: string // 专业
  college: string // 学院
  currentStudents: number // 当前选择人数
  maxStudents: number // 最大可选择人数
  status: 'PENDING' | 'APPROVED' | 'REJECTED' // 审核状态
  difficulty: 'EASY' | 'MEDIUM' | 'HARD' // 难度
  description?: string // 项目描述
  fileUrl?: string // 附件URL（关联文件上传）
}

// 项目查询参数（扩展分页参数）
export interface PageQuery {
  page?: number
  size?: number
  keyword?: string
}
export interface PageResult<T> {
  projects: T[]
  total: number
}

export interface ProjectQuery extends PageQuery {
  status?: string // 按状态筛选
  major?: string // 按专业筛选
  teacherId?: string // 按教师ID筛选
}
