import request, { type ApiResponse } from './request'

export interface LikeDTO {
  liked: boolean
  commentId: string
}

// 评论数据结构
export interface CommentVO {
  nickName: string
  avatar: string
  userId: string
  commentId: string
  content: string
  images: string[] // List<String>
  createTime: string // LocalDateTime string
  likeCount: number
  replyCount: number
  rating: number
  isLiked?: boolean // 前端辅助字段：是否已点赞
}

// 回复数据结构
export interface ReplyVO {
  nickName: string
  avatar: string
  userId: string
  commentId: string
  content: string
  createTime: string
  likeCount: number
  replyToUserId: string
  replyUserName?: string // 新增字段：回复的人的昵称
  replyToNickName: string // Assuming backend provides this or we fetch it
  isLiked?: boolean // 前端辅助字段：是否已点赞
}

export interface PageDTO<T> {
  total: number
  pages: number
  list: T[]
}

// 发布评论参数
export interface CommentDTO {
  targetId: string
  rating: number
  content: string
  imageUrl: string[]
}

// 发布回复参数
export interface ReplyDTO {
  targetId: string
  content: string
  replyToUserId: string
  pid: string
  rootId: string
}

// 获取评论列表
export function getCommentList(targetId: string, pageNum: number = 1) {
  return request.get<ApiResponse<PageDTO<CommentVO>>>(`/remark/list`, {
    params: { targetId, pageNum }
  }) as unknown as Promise<ApiResponse<PageDTO<CommentVO>>>
}

// 获取二级评论列表
export function getReplyList(targetId: string, rootId: string, pageNum: number = 1) {
  return request.get<ApiResponse<PageDTO<ReplyVO>>>(`/remark/list/second`, {
    params: { targetId, rootId, pageNum }
  }) as unknown as Promise<ApiResponse<PageDTO<ReplyVO>>>
}

// 发布评论
export function publishComment(data: CommentDTO) {
  return request.post<ApiResponse<void>>(`/remark/publish`, data) as unknown as Promise<ApiResponse<void>>
}

// 发布回复
export function publishReply(data: ReplyDTO) {
  return request.post<ApiResponse<void>>(`/remark/reply`, data) as unknown as Promise<ApiResponse<void>>
}

// 点赞/取消点赞
export function likeComment(data: LikeDTO) {
  return request.post<ApiResponse<void>>(`/remark/like`, data) as unknown as Promise<ApiResponse<void>>
}

// 批量检查点赞状态
export function checkLikes(commentIdList: string[]) {
  // 注意：后端接收 List<Long>，axios params 序列化数组需要处理
  // 简单处理：使用 qs 或自行拼接，这里假设 axios 默认行为能匹配 Spring Boot @RequestParam List
  // 如果后端接收的是 commentIdList=1,2,3 这种格式，可以直接传
  return request.get<ApiResponse<string[]>>(`/remark/like/check`, {
    params: { commentIdList: commentIdList.join(',') }
  }) as unknown as Promise<ApiResponse<string[]>>
}
