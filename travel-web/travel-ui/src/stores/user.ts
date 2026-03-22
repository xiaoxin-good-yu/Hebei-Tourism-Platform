import { defineStore } from 'pinia';
import { ref } from 'vue';
import { login as userLogin, getUserInfo } from '@/api/user';

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '');
  const userInfo = ref<any>(null);

  const setToken = (newToken: string) => {
    token.value = newToken;
    localStorage.setItem('token', newToken);
  };

  const setUserInfo = (info: any) => {
    userInfo.value = info;
  };

  const login = async (mobile: string, pass: string) => {
    try {
      const res = await userLogin(mobile, pass);
      if (res.code === 200 && typeof res.data === 'string') {
        setToken(res.data);
        // After login, fetch user info immediately
        await fetchUserInfo();
        return { success: true, msg: '登录成功' };
      }
      return { success: false, msg: res.msg || '登录失败' };
    } catch (error: any) {
      return { success: false, msg: error.response?.data?.msg || error.message || '网络错误或请求失败' };
    }
  };

  const fetchUserInfo = async () => {
    try {
      const res = await getUserInfo();
      if (res.code === 200) {
        setUserInfo(res.data);
      }
    } catch (error) {
      console.error('Failed to fetch user info', error);
    }
  };

  const logout = () => {
    token.value = '';
    userInfo.value = null;
    localStorage.removeItem('token');
  };

  return {
    token,
    userInfo,
    setToken,
    setUserInfo,
    login,
    fetchUserInfo,
    logout
  };
});
