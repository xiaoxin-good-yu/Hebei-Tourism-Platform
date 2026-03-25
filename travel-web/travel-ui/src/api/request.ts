import axios from 'axios';

const API_BASE_URL = '/api/travel';

const instance = axios.create({
  baseURL: API_BASE_URL,
  timeout: 60000,
});

instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    // 对于OPTIONS请求，不发送Authorization头部，因为预检请求不需要认证信息
    if (token && config.method !== 'options' && token !== 'undefined' && token !== 'null') {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

instance.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    // 处理 401 未授权和 400 无效token的情况
    if (error.response && (error.response.status === 401 || (error.response.status === 400 && error.response.data?.msg === '无效的token'))) {
      localStorage.removeItem('token');
      // 可以选择跳转到登录页，或者只是清除token让HeaderBar变为未登录状态
      const redirect = encodeURIComponent(window.location.pathname + window.location.search);
      window.location.href = `/login?redirect=${redirect}`; 
    }
    return Promise.reject(error);
  }
);

export interface ApiResponse<T = any> {
  code: number;
  msg: string;
  data?: T;
  requestId?: string;
}

export default instance;
