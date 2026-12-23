import request from '@/utils/request'
import type { Project, ProjectQuery, PageResult, PageQuery } from './type/project'

// 补充：获取所有项目（无分页，适配你的ProjectList.vue）
export const getAllProjects = async (): Promise<Project[]> => {
  return await request({
    url: '/projects',
    method: 'get'
  })
}

// 你的原有代码：分页获取项目（保留，后续可用）
export const getProjectList = async (query: ProjectQuery): Promise<PageResult<Project>> => {
  return await request({
    url: '/projects/page', // 修正：后端分页接口是 /projects/page，不是 /projects
    method: 'get',
    params: {
      page: query.page || 1,
      size: query.size || 10,
      keyword: query.keyword,
      status: query.status,
      major: query.major,
      teacherId: query.teacherId
    }
  })
}

// 你的原有代码：热门项目（保留，后端实现后可用）
export const getPopularProjects = async (query: PageQuery): Promise<PageResult<Project>> => {
  return await request({
    url: '/projects/page',
    method: 'get',
    params: {
      status: 'APPROVED',
      page: query.page || 1,
      size: query.size || 10
    }
  })
}

// 你的原有代码：新增项目（保留）
export const createProject = async (project: Omit<Project, 'id' | 'createTime'>): Promise<Project> => {
  return await request({
    url: '/projects',
    method: 'post',
    data: project
  })
}
