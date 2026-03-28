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

// ================= AI Knowledge Base API =================
export const refreshKnowledgeBase = () => {
  return request({
    url: '/travel/admin/ai/refresh',
    method: 'post'
  })
}

export const uploadKnowledgeFile = (data: FormData) => {
  return request({
    url: '/travel/admin/rag/upload',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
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

export const queryViewList = (data: any) => {
  return request({
    url: '/travel/admin/view/list',
    method: 'post',
    data
  })
}

export const getViewDetail = (id: number) => {
  return request({
    url: `/travel/admin/view/detail/${id}`,
    method: 'post'
  })
}

export const updateView = (data: any) => {
  return request({
    url: '/travel/admin/view/update',
    method: 'post',
    data
  })
}

export const addView = (data: any) => {
  return request({
    url: '/travel/admin/view/add',
    method: 'post',
    data
  })
}

export const deleteView = (id: number) => {
  return request({
    url: `/travel/admin/view/delete/${id}`,
    method: 'post'
  })
}

export const queryHotelList = (data: any) => {
  return request({
    url: '/travel/admin/hotel/list',
    method: 'post',
    data
  })
}

export const getHotelDetail = (id: number) => {
  return request({
    url: `/travel/admin/hotel/detail/${id}`,
    method: 'post'
  })
}

export const updateHotel = (data: any) => {
  return request({
    url: '/travel/admin/hotel/update',
    method: 'post',
    data
  })
}

export const addHotel = (data: any) => {
  return request({
    url: '/travel/admin/hotel/add',
    method: 'post',
    data
  })
}

export const deleteHotel = (id: number) => {
  return request({
    url: `/travel/admin/hotel/delete/${id}`,
    method: 'post'
  })
}

export const queryRestaurantList = (data: any) => {
  return request({
    url: '/travel/admin/restaurant/list',
    method: 'post',
    data
  })
}

export const getRestaurantDetail = (id: number) => {
  return request({
    url: `/travel/admin/restaurant/detail/${id}`,
    method: 'post'
  })
}

export const updateRestaurant = (data: any) => {
  return request({
    url: '/travel/admin/restaurant/update',
    method: 'post',
    data
  })
}

export const addRestaurant = (data: any) => {
  return request({
    url: '/travel/admin/restaurant/add',
    method: 'post',
    data
  })
}

export const deleteRestaurant = (id: number) => {
  return request({
    url: `/travel/admin/restaurant/delete/${id}`,
    method: 'post'
  })
}

export const uploadFile = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/travel/admin/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
