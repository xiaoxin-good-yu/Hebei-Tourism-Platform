import request, { type ApiResponse } from './request';

export interface FoodItem {
  id: number;
  name: string;
  description: string;
  image: string;
}

export interface RestaurantItem {
  id: string | number;
  name: string;
  address: string;
  rating: number;
  pricePerPerson: number;
  cuisine: string;
  area: string;
  distance: number;
  isTop: boolean;
  image: string;
}

export interface PageDTO<T> {
  total: number;
  list: T[];
}

export interface RestaurantQueryParams {
  name?: string;
  adCode: string;
  pageNum: number;
  currentLocation: string;
  type?: number;
}

export interface RestaurantHotVO {
  restaurantId: string;
  restaurantName: string;
  cost: number;
  imageUrl: string;
}

export const getRestaurantHotList = async (): Promise<ApiResponse<RestaurantHotVO[]>> => {
  const res = await request.get<any, ApiResponse<RestaurantHotVO[]>>('/food/hot');
  return res;
};

// Mock Data for Hebei Featured Food
const MOCK_FEATURED_FOODS: FoodItem[] = [
  {
    id: 1,
    name: '驴肉火烧',
    description: '外酥里嫩，肉香浓郁，河间与保定著名小吃，被誉为“中国汉堡”。',
    image: 'https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 2,
    name: '牛肉罩饼',
    description: '保定特色名吃，饼松肉嫩，色泽红润，香气扑鼻，越嚼越香。',
    image: 'https://images.unsplash.com/photo-1606509653066-6c84bc2262cc?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 3,
    name: '金毛狮子鱼',
    description: '石家庄传统名菜，色泽金黄，鱼丝蓬松形似狮子，酸甜适口。',
    image: 'https://images.unsplash.com/photo-1512058564366-18510be2db19?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 4,
    name: '棋子烧饼',
    description: '唐山特产，状如小鼓，个似棋子，肉馅鲜香，酥脆适口不腻。',
    image: 'https://images.unsplash.com/photo-1559183533-42437e221371?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 5,
    name: '沧州火锅鸡',
    description: '起源于沧州，以麻辣鲜香著称，肉质鲜嫩，回味无穷。',
    image: 'https://images.unsplash.com/photo-1555126634-323283e090fa?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 6,
    name: '金凤扒鸡',
    description: '石家庄历史名产，炸得匀，煮得久，味道醇厚，脱骨利口。',
    image: 'https://images.unsplash.com/photo-1606756790138-7c488320e54f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 7,
    name: '张家口莜面',
    description: '塞北三宝之一，制作工艺独特，口感劲道，营养丰富。',
    image: 'https://images.unsplash.com/photo-1626804475297-411dbe3b4f9d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  },
  {
    id: 8,
    name: '唐山蜂蜜麻糖',
    description: '层层叠叠，薄如蝉翼，松软酥脆，香甜适口，唐山传统风味。',
    image: 'https://images.unsplash.com/photo-1579372786152-76716d934da4?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
  }
];

export const getFeaturedFoodList = async (): Promise<ApiResponse<FoodItem[]>> => {
  // Simulate API delay
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve({
        code: 200,
        msg: 'success',
        data: MOCK_FEATURED_FOODS
      });
    }, 500);
  });
};

export interface RestaurantPackageVO {
  id: number;
  name: string;
  price: number;
  originalPrice: number;
  description: string;
  salesCount: number;
}

export interface RestaurantDetailVO {
  restaurantId: string;
  name: string;
  cityName: string;
  adName: string;
  address: string;
  openTimeToday: string;
  openTimeWeek: string;
  tel: string;
  rating: string;
  cost: number;
  imageUrl: string;
  images: string[];
  typeCode: string;
  type: string;
  tag: string;
  location: string;
  hasPackage: boolean;
  packages: RestaurantPackageVO[];
}

export const getRestaurantDetail = async (restaurantId: string): Promise<ApiResponse<RestaurantDetailVO>> => {
  const res = await request.get<any, ApiResponse<RestaurantDetailVO>>('/food/detail', { params: { restaurantId } });
  return res;
};

export const getRestaurantList = async (params: RestaurantQueryParams): Promise<ApiResponse<PageDTO<RestaurantItem>>> => {
  const res = await request.get<any, ApiResponse<any>>('/food/list', { params });
  if (res.code === 200 && res.data && res.data.list) {
    res.data.list = res.data.list.map((item: any) => ({
      id: item.restaurantId,
      name: item.name,
      address: item.address,
      rating: parseFloat(item.rating) || 0,
      pricePerPerson: item.cost,
      cuisine: item.tag || '暂无分类',
      area: item.adName,
      distance: item.distance ? (item.distance / 1000).toFixed(1) : 0,
      isTop: false,
      image: item.imageUrl || 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80'
    }));
  }
  return res;
};
