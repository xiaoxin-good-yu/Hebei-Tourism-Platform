import request from './request'

export const getGuideList = (data: any) => {
  return request({
    url: '/guide/public/list',
    method: 'post',
    data
  }) as Promise<any>
}

export const getGuideDetail = (id: string | number) => {
  return request({
    url: `/guide/detail/${id}`,
    method: 'get'
  }) as Promise<any>
}
