import instance, { type ApiResponse } from './request';

export interface HotelSearchParams {
  adCode: string;
  pageNum: number;
  currentLocation: string; // lat,lng
  startHousingTime?: string;
  endHousingTime?: string;
  peopleNum?: number;
  name?: string;
  minPrice?: number;
  maxPrice?: number;
  characteristic?: number;
  typeCodeList?: string | string[]; // Allow string array for list param
  brandList?: number | number[]; // Allow number array for list param
  sortType?: number;
}

export interface HotelVO {
  id: number;
  hotelId: string;
  hotelName: string;
  location: string;
  cityName: string;
  adName: string;
  address: string;
  brand: number;
  characteristic: number;
  opentimeToday: string;
  opentimeWeek: string;
  typecode: string;
  rating: string;
  cost: number;
  imageUrl: string;
  description: string;
  minPrice?: number;
  createTime: string;
  updateTime: string;
  tags?: string[];
  isCollected?: boolean;
  isLiked?: boolean;
  // Extra fields from VO if any
}

export interface RoomVO {
  id: number;
  name: string;
  price: number;
  imageUrl: string;
  tags: string[];
  area: string;
  bed: string;
  stock: number; // Added stock field
}

export interface HotelDetailVO extends HotelVO {
  phone: string;
  rooms: RoomVO[];
  commentList: any[];
  weather: string;
  temperature: string;
  windPower: string;
  humidity: string;
  images: string[]; // For carousel
  minPrice?: number;
}

export interface HotelPageResult {
  list: HotelVO[];
  total: number;
  pages: number;
  pageNum: number;
  pageSize: number;
}

export const fetchHotelList = async (params: HotelSearchParams): Promise<ApiResponse<HotelPageResult>> => {
  try {
    const response = await instance.get<ApiResponse<HotelPageResult>>('/hotel/list', { 
      params: params,
      paramsSerializer: function(p) {
        let result = '';
        for (const key in p) {
          if (p[key] === undefined || p[key] === null) continue;
          if (p[key] === '' && (key === 'typeCodeList' || key === 'brandList')) continue;
          if (Array.isArray(p[key])) {
            if (p[key].length > 0) {
              p[key].forEach((val: any) => {
                result += `${encodeURIComponent(key)}=${encodeURIComponent(val)}&`;
              });
            }
          } else {
            result += `${encodeURIComponent(key)}=${encodeURIComponent(p[key])}&`;
          }
        }
        return result.slice(0, -1);
      }
    });
    
    // Data Adapter: Map backend HotelListVO to frontend HotelVO
    // Since interceptor returns response.data, 'response' here IS the ApiResponse object
    const res = response as unknown as ApiResponse<any>;
    
    if (res.code === 200 && res.data && res.data.list) {
       console.log('Raw backend list:', res.data.list);
       res.data.list = res.data.list.map((item: any) => {
           const id = item.hotelId || item.id;
           return {
               ...item,
               // Ensure ID exists
               id: id, 
               hotelId: id,
               hotelName: item.hotelName || item.name || '未知酒店',
               // Map price
               cost: item.minPrice || item.cost || 0,
               // Map tags/characteristic
               tags: item.characteristic ? [item.characteristic] : (item.tags || []),
               // Map location names
               cityName: item.cityName || item.city || '未知城市',
               adName: item.adName || item.district || '未知区域',
               address: item.address || '暂无地址',
               imageUrl: item.imageUrl || '',
               // Map type/brand
               typecode: item.typeCode || item.characteristic || '舒适型',
               // Ensure rating is a string for display
               rating: String(item.rating || '4.5')
           } as HotelVO;
       });
    }

    return res as unknown as ApiResponse<HotelPageResult>;
  } catch (error) {
    throw error;
  }
};

export const getHotelDetail = async (hotelId: string, startDate?: string, endDate?: string): Promise<ApiResponse<HotelDetailVO>> => {
  try {
    const params: any = { hotelId };
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;
    const response = await instance.get<ApiResponse<HotelDetailVO>>('/hotel/detail', {
      params
    });
    
    const res = response as unknown as ApiResponse<any>;

    if (res.code === 200 && res.data) {
        const data = res.data;
        
        // 1. Data Adapter for Rooms
        // Check if 'roomList' exists (backend might return 'roomList' instead of 'rooms')
        if (data.roomList && data.roomList.length > 0) {
            data.rooms = data.roomList.map((room: any) => ({
                id: room.id || Math.random(), // Ensure ID
                name: room.roomName || room.name || '未知房型',
                price: room.price || 0, // Backend might return null price
                imageUrl: room.imageUrl || 'https://images.unsplash.com/photo-1611892440504-42a792e24d32?q=80&w=800&auto=format&fit=crop', // Fallback image
                tags: room.isWindow === '是' ? ['有窗', room.bedType] : [room.bedType],
                area: room.area || '',
                bed: room.bedType || '',
                stock: room.stock !== null && room.stock !== undefined ? room.stock : 99 // Default to 99 if null
            }));
        }

        // 2. Data Adapter for Images
        // 优先使用后端返回的 images
        if (!data.images || data.images.length === 0) {
            // 如果 images 数组为空，尝试使用单张 imageUrl
            if (data.imageUrl) {
                 data.images = [data.imageUrl];
            } else {
                 // Default images if nothing exists
                 data.images = [
                    'https://images.unsplash.com/photo-1566073771259-6a8506099945?q=80&w=1200&auto=format&fit=crop',
                    'https://images.unsplash.com/photo-1582719508461-905c673771fd?q=80&w=1200&auto=format&fit=crop'
                 ];
            }
        }

        // 3. Ensure other fields
        const finalDetail: HotelDetailVO = {
            id: data.id || '',
            hotelId: data.hotelId || data.id || hotelId,
            hotelName: data.hotelName || data.name || '未知酒店',
            location: data.location || '',
            address: data.address || '',
            rating: String(data.rating || '4.5'),
            characteristic: data.characteristic || '',
            imageUrl: data.imageUrl || '',
            images: data.images || (data.imageUrl ? data.imageUrl.split(',') : []),
            description: data.description || '暂无详细介绍',
            minPrice: data.minPrice || 0,
            roomList: data.roomList || [],
            // Provide mappings for frontend specific fields
            cost: data.minPrice || data.cost || 0,
            rooms: data.rooms || [],
            typecode: data.typecode || data.characteristic || '舒适型',
            phone: data.phone || '400-123-4567' // Mock phone if not in backend
        } as unknown as HotelDetailVO;

        return { ...res, data: finalDetail } as ApiResponse<HotelDetailVO>;
    }

    return res as unknown as ApiResponse<HotelDetailVO>;
  } catch (error) {
    // Basic Error Handling
    console.error('Fetch hotel detail failed', error);
    throw error;
  }
};

export interface HotelCollectDTO {
  hotelId: string;
  isCollect: boolean;
}

export interface HotelLikeDTO {
  hotelId: string;
  isLike: boolean;
}

export const collectHotel = async (data: HotelCollectDTO): Promise<ApiResponse<void>> => {
  const response = await instance.post('/hotel/collect', data);
  return response as unknown as ApiResponse<void>;
};

export const checkCollection = async (hotelIdList: string[]): Promise<ApiResponse<string[]>> => {
  const response = await instance.get('/hotel/collect/check', {
    params: { HotelIdList: hotelIdList.join(',') }
  });
  return response as unknown as ApiResponse<string[]>;
};

export const likeHotel = async (data: HotelLikeDTO): Promise<ApiResponse<void>> => {
  const response = await instance.post('/hotel/like', data);
  return response as unknown as ApiResponse<void>;
};

export const checkLike = async (hotelId: string): Promise<ApiResponse<boolean>> => {
  const response = await instance.get('/hotel/like/check', {
    params: { HotelId: hotelId }
  });
  return response as unknown as ApiResponse<boolean>;
};

export interface HotelHotVO {
  hotelId: string;
  hotelName: string;
  cost: number;
  imageUrl: string;
}

export const getHotHotelList = async (): Promise<ApiResponse<HotelHotVO[]>> => {
  try {
    const response = await instance.get<ApiResponse<HotelHotVO[]>>('/hotel/hot');
    return response as unknown as ApiResponse<HotelHotVO[]>;
  } catch (error) {
    throw error;
  }
};

export const getCollectionList = async (pageNum: number): Promise<ApiResponse<HotelPageResult>> => {
  try {
    const response = await instance.get<ApiResponse<HotelPageResult>>('/hotel/collect/list', {
      params: { pageNum }
    });
    
    const res = response as unknown as ApiResponse<any>;

    // Data Adapter: Map backend HotelListVO to frontend HotelVO
    if (res.code === 200 && res.data && res.data.list) {
       res.data.list = res.data.list.map((item: any) => {
           const id = item.hotelId || item.id;
           return {
               ...item,
               id: id, 
               hotelId: id,
               hotelName: item.hotelName || item.name || '未知酒店',
               cost: item.minPrice || item.cost || 0,
               tags: item.characteristic ? [item.characteristic] : (item.tags || []),
               cityName: item.cityName || item.city || '未知城市',
               adName: item.adName || item.district || '未知区域',
               address: item.address || '暂无地址',
               imageUrl: item.imageUrl || '',
               typecode: item.typeCode || item.characteristic || '舒适型',
               rating: String(item.rating || '4.5')
           } as HotelVO;
       });
    }

    return res as unknown as ApiResponse<HotelPageResult>;
  } catch (error) {
    throw error;
  }
};
