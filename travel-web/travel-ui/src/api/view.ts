import instance, { type ApiResponse } from './request';

export interface ViewListVO {
  id: string;
  name: string;
  location: string; // "116.397728,39.90923"
  cityName: string;
  adName: string;
  openTimeToday: string;
  openTimeWeek: string;
  rating: string;
  cost: string;
  title: string;
  url: string;
  distance: number;
}

export interface PageDTO<T> {
  total: number;
  pages: number;
  list: T[];
}

export interface Comment {
  nickName: string;
  avatar: string;
  imageUrl: string;
  content: string;
  commentTime: number;
  likeCount: number;
}

export interface ViewDetailVO {
  id: string | number;
  name: string;
  location: string;
  address: string;
  phone: string;
  cost: number;
  openTimeWeek: string;
  url: string;
  description: string;
  weather: string;
  temperature: string;
  windPower: string;
  humidity: string;
  commentList: Comment[];
}

export const getViewDetail = async (viewId: string): Promise<ApiResponse<ViewDetailVO>> => {
  try {
    const response = await instance.get<ApiResponse<ViewDetailVO>>('/view/detail', {
      params: {
        viewId
      }
    });
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const getViewList = async (
  name: string, 
  pageNum: number, 
  currentLocation?: string,
  type?: number,
  distanceType?: number,
  sortType?: number
): Promise<ApiResponse<PageDTO<ViewListVO>>> => {
  try {
    const response = await instance.get<ApiResponse<PageDTO<ViewListVO>>>('/view/list', {
      params: {
        name,
        pageNum,
        currentLocation,
        type,
        distanceType,
        sortType
      }
    });
    return response.data;
  } catch (error) {
    throw error;
  }
};
