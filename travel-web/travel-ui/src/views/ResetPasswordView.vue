<script setup>
import { reactive, ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { resetPassword as userResetPassword } from '@/api/user.ts';
import { useRouter } from 'vue-router';
import { Lock, Iphone, Key } from '@element-plus/icons-vue';
import LoginMascots from '@/components/LoginMascots.vue';

const router = useRouter();
const resetPasswordFormRef = ref();

const resetPasswordForm = reactive({
  phoneNumber: '',
  newPassword: '',
  confirmNewPassword: '',
  captcha: '',
});

const focusTarget = ref('none');
const resetStatus = ref('idle');

const handleFocus = (target) => {
  focusTarget.value = target;
  resetStatus.value = 'idle';
};

const handleBlur = () => {
  focusTarget.value = 'none';
};

const captchaText = ref('');

const generateCaptcha = () => {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
  let result = '';
  for (let i = 0; i < 4; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  captchaText.value = result;
};

const refreshCaptcha = () => {
  generateCaptcha();
};

const validatePhoneNumber = (rule, value, callback) => {
  const phoneRegex = /^1\d{10}$/;
  if (!value) {
    callback(new Error('请输入手机号'));
  } else if (!phoneRegex.test(value)) {
    callback(new Error('手机号格式不正确，需为11位数字且以1开头'));
  } else {
    callback();
  }
};

const validateNewPassword = (rule, value, callback) => {
  const passwordRegex = /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/;
  if (!value) {
    callback(new Error('请输入新密码'));
  } else if (!passwordRegex.test(value)) {
    callback(new Error('密码必须是6-20位字母和数字的组合'));
  } else {
    callback();
  }
};

const validateConfirmNewPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请确认新密码'));
  } else if (value !== resetPasswordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'));
  } else {
    callback();
  }
};

const validateCaptcha = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入验证码'));
  } else if (value.toLowerCase() !== captchaText.value.toLowerCase()) {
    callback(new Error('验证码不正确'));
  } else {
    callback();
  }
};

const rules = {
  phoneNumber: [{ validator: validatePhoneNumber, trigger: 'blur' }],
  newPassword: [{ validator: validateNewPassword, trigger: 'blur' }],
  confirmNewPassword: [{ validator: validateConfirmNewPassword, trigger: 'blur' }],
  captcha: [{ validator: validateCaptcha, trigger: 'blur' }],
};

const loading = ref(false);

const resetPassword = async () => {
  if (!resetPasswordFormRef.value) return;
  
  await resetPasswordFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      resetStatus.value = 'validating';
      try {
        const response = await userResetPassword(resetPasswordForm.phoneNumber, resetPasswordForm.newPassword);
        if (response.code === 200) {
          resetStatus.value = 'success';
          ElMessage.success('密码重置成功');
          setTimeout(() => {
            router.push('/login');
          }, 1000);
        } else {
          resetStatus.value = 'error';
          ElMessage.error(response.msg || '密码重置失败');
          refreshCaptcha(); // Refresh captcha on failure
        }
      } catch (error) {
        resetStatus.value = 'error';
        if (error.response) {
          ElMessage.error(error.response.data.msg || '密码重置失败');
        } else {
          ElMessage.error('网络错误或请求失败');
        }
        refreshCaptcha();
      } finally {
        loading.value = false;
      }
    } else {
      resetStatus.value = 'error';
    }
  });
};

onMounted(() => {
  generateCaptcha();
});
</script>

<template>
  <div class="reset-container">
    <div class="reset-wrapper">
      <div class="mascot-side">
        <LoginMascots :focus-target="focusTarget" :status="resetStatus" />
      </div>
      
      <div class="form-side">
        <div class="reset-header">
          <h2>重置密码</h2>
          <p>找回您的账号访问权限</p>
        </div>
        
        <el-form
          ref="resetPasswordFormRef"
          :model="resetPasswordForm"
          :rules="rules"
          class="reset-form"
          size="large"
        >
          <el-form-item prop="phoneNumber">
            <el-input 
              v-model="resetPasswordForm.phoneNumber" 
              placeholder="请输入手机号" 
              :prefix-icon="Iphone"
              @focus="handleFocus('username')"
              @blur="handleBlur"
            >
              <template #prepend>+86</template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="newPassword">
            <el-input 
              v-model="resetPasswordForm.newPassword" 
              type="password" 
              placeholder="请设置新密码 (6-20位字母和数字)" 
              :prefix-icon="Lock"
              show-password
              @focus="handleFocus('password')"
              @blur="handleBlur"
            />
          </el-form-item>
          
          <el-form-item prop="confirmNewPassword">
            <el-input 
              v-model="resetPasswordForm.confirmNewPassword" 
              type="password" 
              placeholder="请确认新密码" 
              :prefix-icon="Lock"
              show-password
              @focus="handleFocus('password')"
              @blur="handleBlur"
            />
          </el-form-item>
          
          <el-form-item prop="captcha">
            <div class="captcha-wrapper">
              <el-input 
                v-model="resetPasswordForm.captcha" 
                placeholder="验证码" 
                :prefix-icon="Key"
                class="captcha-input"
                @focus="handleFocus('username')"
                @blur="handleBlur"
                @keyup.enter="resetPassword"
              />
              <div class="captcha-box" @click="refreshCaptcha" title="点击刷新">
                {{ captchaText }}
              </div>
            </div>
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              class="reset-button" 
              :loading="loading" 
              @click="resetPassword" 
              round
            >
              确认重置
            </el-button>
          </el-form-item>
          
          <div class="login-prompt">
            想起密码了？
            <router-link to="/login" class="login-link">立即登录</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.reset-container {
  height: 100vh;
  width: 100vw;
  /* Tree background */
  background-image: url('../assets/images/tree.jpg');
  background-size: cover;
  background-position: center bottom;
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}

.reset-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.1);
  z-index: 0;
}

.reset-wrapper {
  position: relative;
  z-index: 10;
  display: flex;
  width: 900px;
  height: 550px;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
}

.mascot-side {
  flex: 1;
  background: #f0f4f8;
  position: relative;
  overflow: hidden;
}

.form-side {
  flex: 1;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: rgba(255, 255, 255, 0.95);
}

.reset-header {
  text-align: center;
  margin-bottom: 30px;
}

.reset-header h2 {
  font-size: 32px;
  color: #303133;
  font-weight: 700;
  margin-bottom: 10px;
}

.reset-header p {
  color: #909399;
  font-size: 16px;
}

.reset-form {
  padding: 0 20px;
}

.captcha-wrapper {
  display: flex;
  width: 100%;
  gap: 10px;
}

.captcha-input {
  flex: 1;
}

.captcha-box {
  width: 100px;
  height: 48px; /* Match input height (large size is ~40px + padding) */
  background-color: #f2f6fc;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
  letter-spacing: 3px;
  cursor: pointer;
  user-select: none;
  transition: all 0.3s;
}

.captcha-box:hover {
  background-color: #e6eefb;
  border-color: #c6e2ff;
}

.reset-button {
  width: 100%;
  font-size: 18px;
  padding: 24px 0;
  font-weight: bold;
  letter-spacing: 2px;
  background: linear-gradient(90deg, #ff8c00, #ff5e00);
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 94, 0, 0.2);
  margin-top: 10px;
}

.reset-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 94, 0, 0.3);
  background: linear-gradient(90deg, #ff9d2e, #ff701a);
}

.reset-button:active {
  transform: translateY(0);
}

.login-prompt {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}

.login-link {
  color: #ff8c00;
  font-weight: 600;
  text-decoration: none;
  margin-left: 5px;
}

.login-link:hover {
  text-decoration: underline;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  border-radius: 8px;
  padding: 10px 15px;
  background-color: #f5f7fa;
  transition: all 0.3s;
}

:deep(.el-input__wrapper.is-focus) {
  background-color: #fff;
  box-shadow: 0 0 0 1px #ff8c00 inset !important;
}

:deep(.el-input__inner) {
  height: 28px;
}

@media (max-width: 950px) {
  .reset-wrapper {
    width: 450px;
    height: auto;
    min-height: 550px;
  }
  
  .mascot-side {
    display: none;
  }
}
</style>