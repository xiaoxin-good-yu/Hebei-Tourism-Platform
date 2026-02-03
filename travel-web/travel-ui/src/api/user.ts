import instance, { type ApiResponse } from './request';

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

export interface CityInfo {
  city: string;
  adcode: string;
}

export const getUserCity = async (): Promise<CityInfo> => {
  const response = await instance.get<CityInfo>('/ip/city');
  return response.data;
};
