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
