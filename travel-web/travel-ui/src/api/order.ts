import request, { type ApiResponse } from './request'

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
  payType: number // 1-微信 2-支付宝
}

export interface OrderItemDTO {
  skuId: string | number
  skuName: string
  price: number
  visitorName: string
  visitorIdCard: string
}

export interface OrderVO {
  orderId: string
  type: number // 1-景点 2-酒店
  targetId: string
  targetName: string
  targetImage?: string // 附加字段
  imageUrl?: string // 后端返回的图片地址
  contactName: string
  contactPhone: string
  totalFee: number
  totalNum: number
  status: number // 0-待支付 1-已支付 2-已取消 3-已完成/已使用
  createTime: string
  useStartTime: string
  useEndTime: string
  items?: OrderItemDTO[]
}

export interface PageDTO<T> {
    total: number;
    pages: number;
    list: T[];
}

// 创建订单
export function createOrder(data: OrderCreateDTO) {
  return request({
    url: '/order/create',
    method: 'post',
    data
  }) as unknown as Promise<ApiResponse<string>>
}

// 发起支付
// payType: 1-微信 2-支付宝
export function payOrder(orderId: string | number, payType: number) {
  return request({
    url: `/pay/${orderId}`,
    method: 'get',
    params: { payType }
  }) as unknown as Promise<ApiResponse<string>>
}

// 查询订单状态（用于轮询）
export function getOrderStatus(orderId: string | number) {
  return request({
    url: `/order/${orderId}/status`,
    method: 'get'
  }) as unknown as Promise<ApiResponse<number>>
}

// 获取订单列表
export function getOrderList(params?: any) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  }) as unknown as Promise<ApiResponse<PageDTO<OrderVO>>>
}

// 取消订单
export function cancelOrder(orderId: string | number) {
  return request({
    url: '/order/cancel',
    method: 'post',
    params: { orderId }
  }) as unknown as Promise<ApiResponse<void>>
}

// 申请退款
export function refundOrder(orderId: string | number) {
  return request({
    url: '/order/refund',
    method: 'post',
    params: { orderId }
  }) as unknown as Promise<ApiResponse<void>>
}

// 删除订单
export function deleteOrder(orderId: string | number) {
  return request({
    url: `/order/delete/${orderId}`,
    method: 'delete'
  }) as unknown as Promise<ApiResponse<void>>
}

export interface OrderDetailVO {
  orderId: string
  type: number
  targetId: string
  targetName: string
  targetImage?: string
  imageUrl?: string // 后端返回的图片地址
  contactName: string
  contactPhone: string
  useStartTime: string
  useEndTime: string
  totalNum: number
  totalFee: number
  status: number
  createTime: string
  payType?: number
  tradeNo?: string
  payTime?: string
  orderItemVOList: OrderItemVO[]
}

export interface OrderItemVO {
  orderItemId: string
  skuName: string
  price: number
  visitorName: string
  visitorIdCard: string
}

// 获取订单详情
export function getOrderDetail(orderId: string | number) {
  return request({
    url: `/order/detail/${orderId}`,
    method: 'get'
  }) as unknown as Promise<ApiResponse<OrderDetailVO>>
}
