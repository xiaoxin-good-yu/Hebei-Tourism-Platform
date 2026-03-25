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

export interface ViewHotVO {
  viewId: string;
  viewName: string;
  cost: number;
  imageUrl: string;
}

export const getHotViewList = async (): Promise<ApiResponse<ViewHotVO[]>> => {
  try {
    const response = await instance.get<ApiResponse<ViewHotVO[]>>('/view/hot');
    return response as unknown as ApiResponse<ViewHotVO[]>;
  } catch (error) {
    throw error;
  }
};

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
    return response as unknown as ApiResponse<ViewDetailVO>;
  } catch (error) {
    throw error;
  }
};

export interface ViewCollectDTO {
  viewId: string;
  isCollect: boolean;
}

export const collectView = async (data: ViewCollectDTO): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/view/collect', data);
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export const checkCollection = async (viewIdList: string[]): Promise<ApiResponse<string[]>> => {
  try {
    const response = await instance.get<ApiResponse<string[]>>('/view/collect/check', {
      params: {
        ViewIdList: viewIdList.join(',')
      }
    });
    return response as unknown as ApiResponse<string[]>;
  } catch (error) {
    throw error;
  }
};

export interface ViewLikeDTO {
  viewId: string;
  isLike: boolean;
}

export const likeView = async (data: ViewLikeDTO): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/view/like', data);
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

export const checkLike = async (viewId: string): Promise<ApiResponse<boolean>> => {
  try {
    const response = await instance.get<ApiResponse<boolean>>('/view/like/check', {
      params: {
        ViewId: viewId
      }
    });
    return response as unknown as ApiResponse<boolean>;
  } catch (error) {
    throw error;
  }
};

export const getViewList = async (
  name: string, 
  pageNum: number, 
  currentLocation?: string,
  category?: number,
  distanceType?: number,
  sortType?: number
): Promise<ApiResponse<PageDTO<ViewListVO>>> => {
  try {
    const response = await instance.get<ApiResponse<PageDTO<ViewListVO>>>('/view/list', {
      params: {
        name,
        pageNum,
        currentLocation,
        category,
        distanceType,
        sortType
      }
    });
    return response as unknown as ApiResponse<PageDTO<ViewListVO>>;
  } catch (error) {
    throw error;
  }
};

export const getCollectionList = async (pageNum: number): Promise<ApiResponse<PageDTO<ViewListVO>>> => {
  try {
    const response = await instance.get<ApiResponse<PageDTO<ViewListVO>>>('/view/collect/list', {
      params: { pageNum }
    });
    return response as unknown as ApiResponse<PageDTO<ViewListVO>>;
  } catch (error) {
    throw error;
  }
};

export const reportView = async (viewId: string): Promise<ApiResponse<void>> => {
  try {
    const response = await instance.post<ApiResponse<void>>('/view/report', null, {
      params: { viewId }
    });
    return response as unknown as ApiResponse<void>;
  } catch (error) {
    throw error;
  }
};

