import axios from 'axios';

const API_BASE_URL = '/api/travel';

const instance = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
});

instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    // 对于OPTIONS请求，不发送Authorization头部，因为预检请求不需要认证信息
    if (token && config.method !== 'options' && token !== 'undefined') { // 增加了 token !== 'undefined' 的判断
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);


interface ApiResponse {
  code: number;
  msg: string;
  data?: any;
}

export const login = async (userMobile: string, password: string): Promise<ApiResponse> => {
  try {
    const response = await instance.post<ApiResponse>('/user/login', { userMobile, password });
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const register = async (userMobile: string, password: string): Promise<ApiResponse> => {
  try {
    const response = await instance.post<ApiResponse>('/user/register', { userMobile, password });
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const resetPassword = async (userMobile: string, password: string): Promise<ApiResponse> => {
  try {
    const response = await instance.post<ApiResponse>('/user/resetPassword', { userMobile, password });
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const getUserInfo = async (): Promise<ApiResponse> => {
  try {
    const response = await instance.get<ApiResponse>('/user/info');
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const updateUserInfo = async (userData: { nickName: string; userMobile: string; avatar: string}): Promise<ApiResponse> => {
  try {
    const response = await instance.post<ApiResponse>('/user/update', userData);
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const changePassword = async (passwordData: { oldPassword: string; newPassword: string }): Promise<ApiResponse> => {
  try {
    const response = await instance.post<ApiResponse>('/user/changePassword', passwordData);
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const uploadAvatar = async (file: File): Promise<ApiResponse> => {
  try {
    const formData = new FormData();
    formData.append('file', file);
    const response = await instance.post<ApiResponse>('/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const getUserCity = async (): Promise<string> => {
  const response = await instance.get<string>('/ip/city');
  return response.data;
};
