import request from '../utils/request'

export const login = (data: any) => {
  return request({
    url: '/travel/admin/login',
    method: 'post',
    data
  })
}

export const getUserInfo = () => {
  return request({
    url: '/travel/admin/info',
    method: 'get'
  })
}

export const getTotalUser = () => {
  return request({
    url: '/travel/admin/total/user',
    method: 'get'
  })
}

export const getTotalViewCount = () => {
  return request({
    url: '/travel/admin/total/viewCount',
    method: 'get'
  })
}

export const getTotalHotelCount = () => {
  return request({
    url: '/travel/admin/total/hotelCount',
    method: 'get'
  })
}

export const getTotalReviewRemark = () => {
  return request({
    url: '/travel/admin/total/reviewRemark',
    method: 'get'
  })
}

export const getUserGrowthTrend = () => {
  return request({
    url: '/travel/admin/user/growthTrend',
    method: 'get'
  })
}

export const getHotViewProportion = () => {
  return request({
    url: '/travel/admin/hotView/proportion',
    method: 'get'
  })
}

export const getHotViewTop = () => {
  return request({
    url: '/travel/admin/hotView/top',
    method: 'get'
  })
}

export const getHotHotelTop = () => {
  return request({
    url: '/travel/admin/hotHotel/top',
    method: 'get'
  })
}

export const queryUserRemark = (data: any) => {
  return request({
    url: '/travel/admin/remark/query',
    method: 'post',
    data
  })
}

export const approveUserRemark = (id: number) => {
  return request({
    url: `/travel/admin/remark/approve/${id}`,
    method: 'post'
  })
}

export const refuseUserRemark = (id: number) => {
  return request({
    url: `/travel/admin/remark/refuse/${id}`,
    method: 'post'
  })
}

export const queryGoodsList = (data: any) => {
  return request({
    url: '/travel/admin/goods/query',
    method: 'post',
    data
  })
}

export const updateGoodsStatus = (id: number, status: number) => {
  return request({
    url: `/travel/admin/goods/update/status/${id}`,
    method: 'post',
    params: { status }
  })
}

export const updateGoods = (data: any) => {
  return request({
    url: '/travel/admin/goods/update',
    method: 'post',
    data
  })
}

export const getGoodsDetail = (id: number) => {
  return request({
    url: `/travel/admin/goods/detail/${id}`,
    method: 'post'
  })
}

export const addGoods = (data: any) => {
  return request({
    url: '/travel/admin/goods/add',
    method: 'post',
    data
  })
}

export const deleteGoods = (id: number) => {
  return request({
    url: `/travel/admin/goods/delete/${id}`,
    method: 'post'
  })
}
