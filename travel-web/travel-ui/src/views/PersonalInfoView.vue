<template>
  <div class="personal-info-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <el-tabs v-model="activeTab" class="demo-tabs">
            <el-tab-pane label="基本信息" name="basicInfo"></el-tab-pane>
            <el-tab-pane label="密码设置" name="passwordSettings"></el-tab-pane>
          </el-tabs>
        </div>
      </template>
      <div class="card-content">
        <div v-if="activeTab === 'basicInfo'">
          <el-form :model="userInfo" label-width="80px" class="info-form" ref="formRef" :rules="rules">
            <el-form-item label="头像" class="avatar-form-item">
              <el-upload
                class="avatar-uploader"
                :show-file-list="false"
                :http-request="handleHttpRequest"
                :before-upload="beforeAvatarUpload"
              >
                <div class="avatar-wrapper">
                  <el-avatar :size="100" :src="userInfo.avatar" class="avatar"></el-avatar>
                  <span class="upload-text">更改头像</span>
                </div>
              </el-upload>
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="userInfo.userName" disabled></el-input>
            </el-form-item>
            <el-form-item label="昵称" prop="nickName">
              <el-input v-model="userInfo.nickName"></el-input>
            </el-form-item>
            <el-form-item label="手机号" prop="userMobile">
              <el-input v-model="userInfo.userMobile"></el-input>
            </el-form-item>
            <el-form-item label="积分">
              <el-input v-model="userInfo.points" disabled></el-input>
              <el-tooltip content="积分说明" placement="right">
                <el-icon><InfoFilled /></el-icon>
              </el-tooltip>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveBasicInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>
        <div v-if="activeTab === 'passwordSettings'">
          <el-form :model="passwordForm" label-width="80px" class="password-form" ref="passwordFormRef" :rules="passwordRules">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input type="password" v-model="passwordForm.oldPassword" show-password></el-input>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input type="password" v-model="passwordForm.newPassword" show-password></el-input>
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input type="password" v-model="passwordForm.confirmPassword" show-password></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changeThePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElUpload, ElAvatar, ElInput, ElButton, ElForm, ElFormItem, ElCard, ElTabs, ElTabPane, ElTooltip, ElIcon } from 'element-plus';
import { InfoFilled } from '@element-plus/icons-vue';
import { getUserInfo, updateUserInfo, changePassword, uploadAvatar } from '@/api/user';

const activeTab = ref('basicInfo');
const formRef = ref<InstanceType<typeof ElForm>>();
const passwordFormRef = ref<InstanceType<typeof ElForm>>();

const userInfo = reactive({
  userName: '',
  nickName: '',
  userMobile: '',
  avatar: '',
  points: 0,
});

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

const fetchUserInfo = async () => {
  try {
    const response = await getUserInfo();
    if (response.code === 200) {
      Object.assign(userInfo, response.data);
      if (userInfo.avatar === null) {
        userInfo.avatar = '';
      }
    } else {
      ElMessage.error(response.msg);
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败');
  }
};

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
          localStorage.removeItem('token');
          localStorage.setItem('token', response.data);
          fetchUserInfo(); // 重新获取用户信息以更新显示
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

onMounted(() => {
  fetchUserInfo();
});
</script>

<style scoped>
.personal-info-container {
  display: flex;
  justify-content: center;
  align-items: flex-start; /* 保持顶部对齐，而不是垂直居中 */
  padding: 20px;
  background-color: #f5f5f5;
  min-height: calc(100vh - 60px); /* 减去header的高度 */
}

.box-card {
  width: 100%;
  max-width: 800px;
  margin: 0 auto; /* 水平居中 */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-form, .password-form {
  max-width: 400px;
  margin: 20px auto;
}

.avatar-form-item :deep(.el-form-item__label) {
  padding-top: 40px; /* 增加顶部内边距，使标签向下移动 */
  height: 100px; /* 与头像高度保持一致 */
  display: flex;
  align-items: flex-start; /* 从顶部开始对齐 */
  line-height: normal; /* 重置行高 */
}

.avatar-form-item :deep(.el-form-item__content) {
  display: flex;
  align-items: center;
  height: 100px;
  margin-left: 12px; /* 与 Element Plus 默认表单间距保持一致 */
}

.avatar-uploader {
  cursor: pointer;
  height: 100px; /* 确保上传区域的高度与头像一致 */
}

.avatar-wrapper {
  display: flex;
  align-items: center; /* 垂直居中对齐头像和文字 */
  gap: 10px; /* 头像和文字之间留点间距 */
}

.avatar {
  margin-bottom: 0; /* 移除之前的 margin-bottom */
  vertical-align: middle; /* 垂直对齐 */
}

.upload-text {
  color: #409eff;
  font-size: 14px;
  margin-left: 10px; /* 确保“更改头像”文字与头像之间有适当的间距 */
  line-height: 100px; /* 使文本垂直居中，与头像高度保持一致 */
}

.el-tooltip__trigger {
  margin-left: 5px;
}
</style>