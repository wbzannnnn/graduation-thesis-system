export interface CreateTopicRequest {
  title: string
  description: string
  requirements?: string
  maxStudents: number
  tags?: string[]
}

export interface UpdateTopicRequest extends Partial<CreateTopicRequest> {
  id: string
}

export interface ApplicationReviewRequest {
  applicationId: string
  status: 'approved' | 'rejected'
  feedback?: string
}
