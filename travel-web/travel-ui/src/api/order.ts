import request from './request'

// 订单创建参数
export interface OrderCreateDTO {
  type: number // 1-景点 2-酒店
  targetId: string
  targetName: string
  contactName: string
  contactPhone: string
  useStartTime: string // YYYY-MM-DD HH:mm:ss
  useEndTime: string // YYYY-MM-DD HH:mm:ss
  items: OrderItemDTO[]
}

export interface OrderItemDTO {
  skuId: string | number
  skuName: string
  price: number
  visitorName: string
  visitorIdCard: string
}

// 创建订单
export function createOrder(data: OrderCreateDTO) {
  return request({
    url: '/order/create',
    method: 'post',
    data
  })
}

// 发起支付
// payType: 1-微信 2-支付宝
export function payOrder(orderId: string | number, payType: number) {
  return request({
    url: `/pay/${orderId}`,
    method: 'get',
    params: { payType }
  })
}

// 查询订单状态（用于轮询）
export function getOrderStatus(orderId: string | number) {
  return request({
    url: `/order/${orderId}/status`,
    method: 'get'
  })
}
