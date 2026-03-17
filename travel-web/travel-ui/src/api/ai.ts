import request, { type ApiResponse } from './request'

export const chat = (message: string, conversationId: string) => {
  return request.post<ApiResponse<string>>('/ai/chat', null, { params: { message, conversationId } }) as unknown as Promise<ApiResponse<string>>
}

export const imageRecognition = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<ApiResponse<string>>('/ai/image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  }) as unknown as Promise<ApiResponse<string>>
}
