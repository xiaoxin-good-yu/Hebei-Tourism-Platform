<template>
  <div class="personal-info-container">
    <div class="container-wrapper">
      <!-- Left Sidebar -->
      <div class="sidebar">
        <el-card class="profile-card" :body-style="{ padding: '0px' }" shadow="hover">
          <div class="profile-header">
            <div class="avatar-container">
              <el-avatar :size="100" :src="userInfo.avatar" class="user-avatar">
                <template #default>
                  <img src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"/>
                </template>
              </el-avatar>
              <!-- Avatar Upload Overlay -->
              <el-upload
                class="avatar-upload-overlay"
                :show-file-list="false"
                :http-request="handleHttpRequest"
                :before-upload="beforeAvatarUpload"
              >
                <div class="overlay-content">
                  <el-icon><Camera /></el-icon>
                  <span>更换头像</span>
                </div>
              </el-upload>
            </div>
            <h2 class="user-name">{{ userInfo.nickName || '用户' }}</h2>
            <div class="user-points">
              <el-icon class="points-icon"><Wallet /></el-icon> 
              <span>积分: {{ userInfo.points }}</span>
            </div>
          </div>
          
          <div class="menu-divider"></div>

          <div class="menu-list">
            <div 
              class="menu-item" 
              :class="{ active: activeTab === 'basicInfo' }"
              @click="activeTab = 'basicInfo'"
            >
              <div class="menu-item-content">
                <el-icon><User /></el-icon> <span>个人资料</span>
              </div>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
            </div>
            <div 
              class="menu-item" 
              :class="{ active: activeTab === 'passwordSettings' }"
              @click="activeTab = 'passwordSettings'"
            >
              <div class="menu-item-content">
                <el-icon><Lock /></el-icon> <span>账号安全</span>
              </div>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
            </div>
            <div 
              class="menu-item" 
              :class="{ active: activeTab === 'collections' }"
              @click="activeTab = 'collections'"
            >
              <div class="menu-item-content">
                <el-icon><Star /></el-icon> <span>我的收藏</span>
              </div>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
            </div>
            <div 
              class="menu-item" 
              :class="{ active: activeTab === 'privileges' }"
              @click="activeTab = 'privileges'"
            >
              <div class="menu-item-content">
                <el-icon><Present /></el-icon> <span>我的权益</span>
              </div>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>
      </div>

      <!-- Right Content -->
      <div class="main-content">
        <el-card class="content-card" shadow="hover">
          <template #header>
            <div class="content-header">
              <span class="content-title">
                {{ activeTab === 'basicInfo' ? '个人资料' : activeTab === 'passwordSettings' ? '账号安全' : activeTab === 'collections' ? '我的收藏' : '我的权益' }}
              </span>
              <span class="content-subtitle" v-if="activeTab === 'basicInfo'">管理您的个人基本信息</span>
              <span class="content-subtitle" v-if="activeTab === 'passwordSettings'">修改登录密码，保障账号安全</span>
              <span class="content-subtitle" v-if="activeTab === 'collections'">查看您收藏的景点和酒店</span>
              <span class="content-subtitle" v-if="activeTab === 'privileges'">查看您在积分商城兑换的商品和权益</span>
            </div>
          </template>
          
          <div class="content-body">
            <!-- Basic Info -->
            <div v-if="activeTab === 'basicInfo'" class="tab-content fade-in">
              <el-form :model="userInfo" label-position="top" class="info-form" ref="formRef" :rules="rules">
                <el-form-item label="昵称" prop="nickName">
                  <el-input v-model="userInfo.nickName" placeholder="请输入您的昵称" size="large">
                    <template #prefix>
                      <el-icon class="input-icon"><User /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="手机号" prop="userMobile">
                  <el-input v-model="userInfo.userMobile" placeholder="请输入手机号" size="large">
                    <template #prefix>
                      <el-icon class="input-icon"><Iphone /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="积分">
                  <el-input v-model="userInfo.points" disabled size="large">
                    <template #prefix>
                      <el-icon class="input-icon"><Coin /></el-icon>
                    </template>
                    <template #suffix>
                      <el-tooltip content="积分可通过消费获得" placement="top">
                        <el-icon><InfoFilled /></el-icon>
                      </el-tooltip>
                    </template>
                  </el-input>
                </el-form-item>
                <div class="form-actions">
                  <el-button type="primary" size="large" @click="saveBasicInfo" class="save-btn" round>保存修改</el-button>
                </div>
              </el-form>
            </div>

            <!-- Password Settings -->
            <div v-if="activeTab === 'passwordSettings'" class="tab-content fade-in">
              <el-form :model="passwordForm" label-position="top" class="password-form" ref="passwordFormRef" :rules="passwordRules">
                <el-form-item label="旧密码" prop="oldPassword">
                  <el-input type="password" v-model="passwordForm.oldPassword" show-password placeholder="请输入当前密码" size="large">
                    <template #prefix>
                      <el-icon class="input-icon"><Key /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input type="password" v-model="passwordForm.newPassword" show-password placeholder="请输入新密码 (6-20位字母数字)" size="large">
                    <template #prefix>
                      <el-icon class="input-icon"><Lock /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input type="password" v-model="passwordForm.confirmPassword" show-password placeholder="请再次输入新密码" size="large">
                    <template #prefix>
                      <el-icon class="input-icon"><Check /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                <div class="form-actions">
                  <el-button type="primary" size="large" @click="changeThePassword" class="save-btn" round>修改密码</el-button>
                </div>
              </el-form>
            </div>

            <!-- Collections -->
            <div v-if="activeTab === 'collections'" class="tab-content full-width">
              <el-tabs v-model="collectionType" class="collection-tabs" @tab-change="handleCollectionTypeChange">
                <el-tab-pane label="景点收藏" name="view">
                  <div v-loading="loading" class="collection-list-container">
                    <el-empty v-if="viewList.length === 0" description="您还没有收藏任何景点" :image-size="120" />
                    <div v-else class="collection-grid">
                      <div v-for="item in viewList" :key="item.id" class="collection-card" @click="router.push(`/scenic/${item.id}`)">
                        <div class="card-image-wrapper">
                          <el-image :src="item.url" fit="cover" loading="lazy" class="card-image">
                            <template #error>
                              <div class="image-slot">
                                <el-icon><Picture /></el-icon>
                              </div>
                            </template>
                          </el-image>
                          <div class="rating-badge" v-if="item.rating">
                            <el-icon><StarFilled /></el-icon> {{ item.rating }}
                          </div>
                        </div>
                        <div class="card-details">
                          <h3 class="card-title" :title="item.name">{{ item.name }}</h3>
                          <div class="card-meta">
                            <div class="card-location" :title="item.cityName">
                              <el-icon><Location /></el-icon> {{ item.cityName }}
                            </div>
                            <div class="card-price">
                              <template v-if="item.cost && item.cost !== 'null'">
                                <span class="currency">¥</span>
                                <span class="amount">{{ item.cost }}</span>
                                <span class="unit">起</span>
                              </template>
                              <template v-else>
                                <span class="amount">免费</span>
                              </template>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="pagination-wrapper" v-if="viewTotal > 0">
                      <el-pagination
                        background
                        layout="prev, pager, next"
                        v-model:current-page="viewPageNum"
                        :page-size="10"
                        :total="viewTotal"
                        @current-change="fetchViewCollection"
                      />
                    </div>
                  </div>
                </el-tab-pane>
                <el-tab-pane label="酒店收藏" name="hotel">
                  <div v-loading="loading" class="collection-list-container">
                    <el-empty v-if="hotelList.length === 0" description="您还没有收藏任何酒店" :image-size="120" />
                    <div v-else class="collection-grid">
                      <div v-for="item in hotelList" :key="item.hotelId" class="collection-card" @click="router.push(`/hotel/${item.hotelId}`)">
                        <div class="card-image-wrapper">
                          <el-image :src="item.imageUrl" fit="cover" loading="lazy" class="card-image">
                            <template #error>
                              <div class="image-slot">
                                <el-icon><Picture /></el-icon>
                              </div>
                            </template>
                          </el-image>
                          <div class="rating-badge" v-if="item.rating">
                            <el-icon><StarFilled /></el-icon> {{ item.rating }}
                          </div>
                        </div>
                        <div class="card-details">
                          <h3 class="card-title" :title="item.hotelName">{{ item.hotelName }}</h3>
                          <div class="card-meta">
                            <div class="card-location" :title="item.cityName">
                              <el-icon><Location /></el-icon> {{ item.cityName }}
                            </div>
                            <div class="card-price">
                              <span class="currency">¥</span>
                              <span class="amount">{{ item.cost || '价格待定' }}</span>
                              <span class="unit" v-if="item.cost">起</span>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="pagination-wrapper" v-if="hotelTotal > 0">
                      <el-pagination
                        background
                        layout="prev, pager, next"
                        v-model:current-page="hotelPageNum"
                        :page-size="10"
                        :total="hotelTotal"
                        @current-change="fetchHotelCollection"
                      />
                    </div>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </div>

            <!-- Privileges -->
            <div v-if="activeTab === 'privileges'" class="tab-content full-width">
              <div v-loading="loading" class="collection-list-container">
                <el-empty v-if="privilegeList.length === 0" description="您还没有兑换任何权益" :image-size="120" />
                <div v-else class="collection-grid">
                  <div v-for="item in privilegeList" :key="item.id" class="collection-card" @click="router.push(`/points/goods/${item.goodsId}`)">
                    <div class="card-image-wrapper">
                      <el-image :src="item.image" fit="cover" loading="lazy" class="card-image">
                        <template #error>
                          <div class="image-slot">
                            <el-icon><Picture /></el-icon>
                          </div>
                        </template>
                      </el-image>
                      <div class="status-badge" :class="getStatusClass(item.status)">
                        {{ getStatusText(item.status) }}
                      </div>
                    </div>
                    <div class="card-details">
                      <h3 class="card-title" :title="item.name">{{ item.name }}</h3>
                      <div class="card-meta">
                        <div class="card-time" :title="item.createTime">
                          <el-icon><Clock /></el-icon> {{ formatDate(item.createTime) }}
                        </div>
                        <div class="card-price">
                          <span class="amount">{{ item.points }}</span>
                          <span class="unit">积分</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElUpload, ElAvatar, ElInput, ElButton, ElForm, ElFormItem, ElCard, ElTabs, ElTabPane, ElTooltip, ElIcon, ElEmpty, ElPagination, ElImage, ElDivider, type TabPaneName } from 'element-plus';
import { InfoFilled, Picture, StarFilled, Location, User, Lock, Star, Wallet, Camera, ArrowRight, Present, Clock, Iphone, Coin, Key, Check } from '@element-plus/icons-vue';
import { getUserInfo, updateUserInfo, changePassword, uploadAvatar } from '@/api/user';
import { getCollectionList as getViewCollection, type ViewListVO } from '@/api/view';
import { getCollectionList as getHotelCollection, type HotelVO } from '@/api/hotel';
import { getExchangeRecords, type ExchangeRecordVO } from '@/api/point';

import { useUserStore } from '@/stores/user';

const router = useRouter();
const activeTab = ref('basicInfo');
const collectionType = ref('view');
const formRef = ref<InstanceType<typeof ElForm>>();
const passwordFormRef = ref<InstanceType<typeof ElForm>>();
const userStore = useUserStore();
const loading = ref(false);

// Collection Data
const viewList = ref<ViewListVO[]>([]);
const viewTotal = ref(0);
const viewPageNum = ref(1);

const hotelList = ref<HotelVO[]>([]);
const hotelTotal = ref(0);
const hotelPageNum = ref(1);

const privilegeList = ref<ExchangeRecordVO[]>([]);

const userInfo = reactive({
  userName: '',
  nickName: '',
  userMobile: '',
  avatar: '',
  points: 0,
});

const fetchViewCollection = async () => {
  loading.value = true;
  try {
    const res = await getViewCollection(viewPageNum.value);
    if (res.code === 200 && res.data) {
      viewList.value = res.data.list;
      viewTotal.value = res.data.total;
    }
  } catch (e) {
    console.error(e);
    ElMessage.error('获取收藏景点失败');
  } finally {
    loading.value = false;
  }
};

const fetchHotelCollection = async () => {
  loading.value = true;
  try {
    const res = await getHotelCollection(hotelPageNum.value);
    if (res.code === 200 && res.data) {
      hotelList.value = res.data.list;
      hotelTotal.value = res.data.total;
    }
  } catch (e) {
    console.error(e);
    ElMessage.error('获取收藏酒店失败');
  } finally {
    loading.value = false;
  }
};

const fetchPrivileges = async () => {
  loading.value = true;
  try {
    const res = await getExchangeRecords();
    if (res.code === 200 && res.data) {
      privilegeList.value = res.data;
    }
  } catch (e) {
    console.error(e);
    ElMessage.error('获取权益数据失败');
  } finally {
    loading.value = false;
  }
};

const handleCollectionTypeChange = (tab: TabPaneName) => {
  const tabName = tab as string;
  if (tabName === 'view') {
    if (viewList.value.length === 0) fetchViewCollection();
  } else if (tabName === 'hotel') {
    if (hotelList.value.length === 0) fetchHotelCollection();
  }
};

watch(activeTab, (val) => {
  if (val === 'collections') {
    if (collectionType.value === 'view' && viewList.value.length === 0) {
      fetchViewCollection();
    } else if (collectionType.value === 'hotel' && hotelList.value.length === 0) {
      fetchHotelCollection();
    }
  } else if (val === 'privileges') {
    if (privilegeList.value.length === 0) {
      fetchPrivileges();
    }
  }
});

const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待发货',
    1: '已发货',
    2: '已完成',
    3: '已取消'
  };
  return statusMap[status] || '未知状态';
};

const getStatusClass = (status: number) => {
  const classMap: Record<number, string> = {
    0: 'status-pending',
    1: 'status-shipped',
    2: 'status-completed',
    3: 'status-cancelled'
  };
  return classMap[status] || '';
};

const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
};

onMounted(async () => {
  // Try to use data from store first
  if (userStore.userInfo) {
    Object.assign(userInfo, userStore.userInfo);
  }
  
  // Fetch latest info from server
  try {
    const res = await getUserInfo();
    if (res.code === 200) {
      Object.assign(userInfo, res.data);
      // Update store
      userStore.setUserInfo(res.data);
    }
  } catch (error) {
    console.error('Failed to refresh user info', error);
  }
});

// ... (rest of the script)

// const tempAvatarUrl = ref(''); // 移除临时头像URL变量

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
});

const validateNewPassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请输入新密码'));
  } else if (!/^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/.test(value)) {
    callback(new Error('密码必须是6-20位字母和数字的组合'));
  } else {
    callback();
  }
};

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'));
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致!'));
  } else {
    callback();
  }
};

const passwordRules = reactive({
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, validator: validateNewPassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
});

const rules = reactive({
  nickName: [
    { required: true, message: '昵称不能为空', trigger: 'blur' },
    { min: 1, max: 16, message: '昵称长度为1到16个字符', trigger: 'blur' },
    { pattern: /^[\u4e00-\u9fa5a-zA-Z0-9]{1,16}$/, message: '昵称只能包含汉字、字母、数字', trigger: 'blur' }
  ],
  userMobile: [
    { required: true, message: '手机号不能为空', trigger: 'blur' },
    { len: 11, message: '手机号必须是11位数字', trigger: 'blur' },
    { pattern: /^1[0-9]{10}$/, message: '手机号必须以1开头，且为11位数字', trigger: 'blur' }
  ]
});

const handleAvatarSuccess = (response: any) => {
  if (response.code === 200) {
    userInfo.avatar = response.data; // 直接将上传成功的URL赋值给userInfo.avatar
    // // console.lot'mpAtarUrUrll updated:',tempArUrlrU.l.valuevalue)移除相关//日志
    ElMessage.success('头像上传成功');
  } else {
    ElMessage.error(response.msg);
  }
};

const handleHttpRequest = async (options: any) => {
  try {
    const response = await uploadAvatar(options.file);
    console.log('uploadAvatar response:', response);
    handleAvatarSuccess(response);
  } catch (error) {
    ElMessage.error('头像上传失败');
  }
};

const beforeAvatarUpload = (file: any) => {
  const isImage = file.type.startsWith('image/');
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isImage) {
    ElMessage.error('上传头像图片只能是图片格式!');
  }
  if (!isLt2M) {
    ElMessage.error('上传头像图片大小不能超过 2MB!');
  }
  return isImage && isLt2M;
};

const saveBasicInfo = async () => {
  if (!formRef.value) return;
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 如果有临时头像URL，则更新userInfo.avatar  // 移除此逻辑，因为avatar已在上传成功时更新
        // if (tempAvatarUrl.value) {
        //   userInfo.avatar = tempAvatarUrl.value;
        // }
        const response = await updateUserInfo({
          nickName: userInfo.nickName,
          userMobile: userInfo.userMobile,
          avatar: userInfo.avatar === null ? '' : userInfo.avatar, // 直接使用userInfo.avatar
        });
        if (response.code === 200) {
          ElMessage.success('个人信息保存成功');
        } else {
          ElMessage.error(response.msg);
        }
      } catch (error) {
        ElMessage.error('保存个人信息失败');
      }
    } else {
      ElMessage.error('请检查输入信息');
    }
  });
};

const changeThePassword = async () => {
  if (!passwordFormRef.value) return;
  passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await changePassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword,
        });
        if (response.code === 200) {
          ElMessage.success('密码修改成功');
          // 清空密码表单
          passwordForm.oldPassword = '';
          passwordForm.newPassword = '';
          passwordForm.confirmPassword = '';
        } else {
          ElMessage.error(response.msg);
        }
      } catch (error) {
        ElMessage.error('修改密码失败');
      }
    } else {
      ElMessage.error('请检查输入信息');
    }
  });
};
</script>

<style scoped>
.personal-info-container {
  min-height: calc(100vh - 60px);
  background-color: #f5f7fa;
  padding: 40px 20px;
  display: flex;
  justify-content: center;
}

.container-wrapper {
  display: flex;
  width: 100%;
  max-width: 1200px;
  gap: 30px;
  align-items: flex-start;
}

/* Sidebar Styles */
.sidebar {
  width: 320px;
  flex-shrink: 0;
  position: sticky;
  top: 20px;
  transition: all 0.3s ease;
}

.profile-card {
  border-radius: 16px;
  overflow: hidden;
  border: none;
  background: #fff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.profile-card:hover {
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
}

.profile-header {
  padding: 50px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  background: linear-gradient(135deg, #e0f2fe 0%, #ffffff 100%);
  position: relative;
}

.avatar-container {
  position: relative;
  margin-bottom: 20px;
  cursor: pointer;
  z-index: 1;
}

.user-avatar {
  border: 4px solid #fff;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.25);
  transition: transform 0.3s ease;
  background-color: #fff;
}

.avatar-container:hover .user-avatar {
  transform: scale(1.05);
}

.avatar-upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  overflow: hidden;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-container:hover .avatar-upload-overlay {
  opacity: 1;
}

.overlay-content {
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #fff;
  font-size: 12px;
  backdrop-filter: blur(2px);
}

.overlay-content .el-icon {
  font-size: 24px;
  margin-bottom: 6px;
}

.user-name {
  margin: 0 0 16px;
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: 0.5px;
}

.user-points {
  display: inline-flex;
  align-items: center;
  background: linear-gradient(90deg, #ff9a9e 0%, #fad0c4 99%, #fad0c4 100%);
  color: #fff;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 15px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(255, 154, 158, 0.4);
  transition: transform 0.3s;
}

.user-points:hover {
  transform: translateY(-2px);
}

.points-icon {
  margin-right: 8px;
  font-size: 18px;
}

.menu-divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, #f0f2f5, transparent);
  margin: 0 24px;
}

.menu-list {
  padding: 24px;
}

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  margin-bottom: 12px;
  border-radius: 12px;
  cursor: pointer;
  color: #606266;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 500;
  border-left: 4px solid transparent;
}

.menu-item:hover {
  background-color: #f5f7fa;
  color: #409eff;
  transform: translateX(6px);
}

.menu-item.active {
  background: #ecf5ff;
  color: #409eff;
  border-left-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
}

.menu-item.active .arrow-icon {
  color: #409eff;
}

.menu-item-content {
  display: flex;
  align-items: center;
  gap: 14px;
}

.menu-item-content .el-icon {
  font-size: 20px;
}

.arrow-icon {
  font-size: 14px;
  color: #dcdfe6;
  transition: color 0.3s;
}

/* Main Content Styles */
.main-content {
  flex: 1;
  min-width: 0;
}

.content-card {
  min-height: 650px;
  border-radius: 16px;
  border: none;
  background: #fff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);
}

.content-header {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f2f5;
}

.content-title {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
  position: relative;
  padding-left: 20px;
  letter-spacing: 0.5px;
}

.content-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6px;
  height: 24px;
  background: linear-gradient(to bottom, #409eff, #79bbff);
  border-radius: 3px;
}

.content-subtitle {
  font-size: 14px;
  color: #909399;
  padding-left: 20px;
}

.content-body {
  padding: 40px 30px;
}

.tab-content {
  max-width: 640px;
  margin: 0 auto;
}

.tab-content.full-width {
  max-width: 100%;
}

.fade-in {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.info-form .el-form-item,
.password-form .el-form-item {
  margin-bottom: 28px;
}

.form-actions {
  margin-top: 60px;
  display: flex;
  justify-content: center;
}

.save-btn {
  width: 240px;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 24px;
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  border: none;
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.3);
  transition: all 0.3s;
}

.save-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 24px rgba(64, 158, 255, 0.4);
}

.input-icon {
  font-size: 18px;
  color: #909399;
}

/* Collection Grid Styles */
.collection-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #ebeef5;
}

.collection-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  height: 50px;
}

.collection-list-container {
  padding-top: 24px;
}

.collection-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 24px;
}

.collection-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #f0f2f5;
  position: relative;
}

.collection-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.1);
  border-color: transparent;
}

.card-image-wrapper {
  position: relative;
  height: 160px;
  width: 100%;
  overflow: hidden;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.collection-card:hover .card-image {
  transform: scale(1.1);
}

.rating-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: rgba(255, 255, 255, 0.95);
  color: #fa8c16;
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  backdrop-filter: blur(4px);
}

.status-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  backdrop-filter: blur(4px);
  text-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.status-pending { background-color: rgba(230, 162, 60, 0.9); }
.status-shipped { background-color: rgba(64, 158, 255, 0.9); }
.status-completed { background-color: rgba(103, 194, 58, 0.9); }
.status-cancelled { background-color: rgba(144, 147, 153, 0.9); }

.card-details {
  padding: 16px;
}

.card-title {
  margin: 0 0 10px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
  height: 44px; /* Fixed height for 2 lines */
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: normal;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.card-location, .card-time {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 13px;
  gap: 4px;
  max-width: 60%;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.card-price {
  color: #f56c6c;
  font-weight: 700;
  display: flex;
  align-items: baseline;
}

.card-price .currency {
  font-size: 13px;
  margin-right: 2px;
}

.card-price .amount {
  font-size: 18px;
}

.card-price .unit {
  font-size: 12px;
  color: #909399;
  margin-left: 2px;
  font-weight: normal;
}

.pagination-wrapper {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

/* Responsive adjustments */
@media (max-width: 992px) {
  .container-wrapper {
    flex-direction: column;
    align-items: stretch;
  }
  
  .sidebar {
    width: 100%;
    position: static;
  }
  
  .profile-header {
    flex-direction: row;
    text-align: left;
    gap: 24px;
    padding: 30px;
  }
  
  .avatar-container {
    margin-bottom: 0;
  }
  
  .user-name {
    margin-bottom: 8px;
  }
  
  .menu-list {
    display: flex;
    overflow-x: auto;
    padding: 10px;
    gap: 10px;
  }
  
  .menu-item {
    flex-shrink: 0;
    margin-bottom: 0;
    width: auto;
    border-left: none;
    border-bottom: 3px solid transparent;
  }
  
  .menu-item.active {
    border-left-color: transparent;
    border-bottom-color: #409eff;
  }
}
</style>