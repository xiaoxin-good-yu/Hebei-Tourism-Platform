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

export interface GoodsVO {
  id: number;
  name: string;
  image: string;
  points: number;
  price: number;
  type: number;
  tag?: string;
  stock: number;
  exchangeCount: number;
  description?: string;
}

export const getGoodsQuery = async (type: number): Promise<ApiResponse<GoodsVO[]>> => {
  try {
    const response = await instance.get<ApiResponse<GoodsVO[]>>('/point/goods/query', {
      params: { type }
    });
    return response as unknown as ApiResponse<GoodsVO[]>;
  } catch (error) {
    throw error;
  }
};

export const getGoodsDetail = async (id: number): Promise<ApiResponse<GoodsVO>> => {
  try {
    const response = await instance.get<ApiResponse<GoodsVO>>(`/point/goods/detail/${id}`);
    return response as unknown as ApiResponse<GoodsVO>;
  } catch (error) {
    throw error;
  }
};

export const exchangeGoods = async (id: number, points: number): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/point/goods/exchange', null, {
      params: { id, points }
    });
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export interface GoodsRankVO {
  name: string;
  image: string;
  exchangeCount: number;
}

export const getGoodsExchangeRank = async (): Promise<ApiResponse<GoodsRankVO[]>> => {
  try {
    const response = await instance.get<ApiResponse<GoodsRankVO[]>>('/point/goods/rank');
    return response as unknown as ApiResponse<GoodsRankVO[]>;
  } catch (error) {
    throw error;
  }
};

export const lottery = async (points: number): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/point/goods/lottery', null, {
      params: { points }
    });
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export const lotteryReward = async (type: number): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/point/goods/lottery/reward', null, {
      params: { type }
    });
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export interface ExchangeRecordVO {
  id: number;
  goodsId: number;
  name: string;
  image: string;
  points: number;
  status: number;
  createTime: string;
}

export const getExchangeRecords = async (): Promise<ApiResponse<ExchangeRecordVO[]>> => {
  try {
    const response = await instance.get<ApiResponse<ExchangeRecordVO[]>>('/point/exchange/records');
    return response as unknown as ApiResponse<ExchangeRecordVO[]>;
  } catch (error) {
    throw error;
  }
};
