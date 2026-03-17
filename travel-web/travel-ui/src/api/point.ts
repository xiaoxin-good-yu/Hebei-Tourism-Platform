import instance, { type ApiResponse } from './request';

/**
 * 用户签到
 */
export const sign = async (): Promise<ApiResponse> => {
  try {
    const response = await instance.post<ApiResponse>('/point/sign');
    return response as unknown as ApiResponse;
  } catch (error) {
    throw error;
  }
};

/**
 * 查询用户是否签到
 */
export const isSign = async (): Promise<ApiResponse<boolean>> => {
  try {
    const response = await instance.get<ApiResponse<boolean>>('/point/isSign');
    return response as unknown as ApiResponse<boolean>;
  } catch (error) {
    throw error;
  }
};

/**
 * 查询用户签到天数
 */
export const getSignDays = async (): Promise<ApiResponse<number>> => {
  try {
    const response = await instance.get<ApiResponse<number>>('/point/check/days');
    return response as unknown as ApiResponse<number>;
  } catch (error) {
    throw error;
  }
};

export const checkHotView = async (): Promise<ApiResponse<number>> => {
  try {
    const response = await instance.get<ApiResponse<number>>('/point/check/hotView');
    return response as unknown as ApiResponse<number>;
  } catch (error) {
    throw error;
  }
};

export const claimHotViewReward = async (): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/point/claim/hotView');
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export const claimSignReward = async (): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/point/claim/sign');
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export const checkSignReward = async (): Promise<ApiResponse<boolean>> => {
  try {
    const response = await instance.get<ApiResponse<boolean>>('/point/check/claim/sign');
    return response as unknown as ApiResponse<boolean>;
  } catch (error) {
    throw error;
  }
};

export const claimUserInfoReward = async (): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/point/claim/userInfo');
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export const checkUserInfoReward = async (): Promise<ApiResponse<boolean>> => {
  try {
    const response = await instance.get<ApiResponse<boolean>>('/point/check/claim/userInfo');
    return response as unknown as ApiResponse<boolean>;
  } catch (error) {
    throw error;
  }
};

export const checkHotViewReward = async (): Promise<ApiResponse<boolean>> => {
  try {
    const response = await instance.get<ApiResponse<boolean>>('/point/check/claim/hotView');
    return response as unknown as ApiResponse<boolean>;
  } catch (error) {
    throw error;
  }
};
