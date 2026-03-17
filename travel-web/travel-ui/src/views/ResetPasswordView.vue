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
    <!-- Decorative background elements -->
    <div class="bg-decoration-1"></div>
    <div class="bg-decoration-2"></div>
    
    <!-- Floating Clouds -->
    <div class="bg-cloud cloud-1"></div>
    <div class="bg-cloud cloud-2"></div>
    <div class="bg-cloud cloud-3"></div>
    
    <!-- Floating Birds -->
    <div class="bg-bird bird-1">
      <div class="wing-left"></div>
      <div class="bird-body"></div>
      <div class="wing-right"></div>
    </div>
    <div class="bg-bird bird-2">
      <div class="wing-left"></div>
      <div class="bird-body"></div>
      <div class="wing-right"></div>
    </div>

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
  /* Soft gradient background matching the cartoon sky */
  background: linear-gradient(135deg, #e0f7fa 0%, #87CEEB 100%);
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

/* Add some floating shapes for background interest */
.reset-container::before {
  content: '';
  position: absolute;
  top: -10%;
  right: -5%;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.4) 0%, rgba(255, 255, 255, 0) 70%);
  border-radius: 50%;
  z-index: 0;
  animation: float-circle 20s infinite ease-in-out;
}

.reset-container::after {
  content: '';
  position: absolute;
  bottom: -10%;
  left: -10%;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.3) 0%, rgba(255, 255, 255, 0) 70%);
  border-radius: 50%;
  z-index: 0;
  animation: float-circle-reverse 25s infinite ease-in-out;
}

/* Add more decorative elements */
.reset-container .bg-decoration-1 {
  position: absolute;
  top: 15%;
  left: 8%;
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.4);
  border-radius: 50%;
  z-index: 0;
  animation: float-small 8s infinite ease-in-out;
  box-shadow: 0 0 20px rgba(255, 255, 255, 0.2);
}

.reset-container .bg-decoration-2 {
  position: absolute;
  bottom: 15%;
  right: 10%;
  width: 100px;
  height: 100px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  z-index: 0;
  animation: float-small 12s infinite ease-in-out reverse;
  box-shadow: 0 0 30px rgba(255, 255, 255, 0.1);
}

/* Floating Clouds */
.bg-cloud {
  position: absolute;
  background: #fff;
  border-radius: 50px;
  opacity: 0.6;
  z-index: 0;
  filter: blur(2px);
}

.bg-cloud::before, .bg-cloud::after {
  content: '';
  position: absolute;
  background: #fff;
  border-radius: 50%;
}

.cloud-1 {
  width: 120px;
  height: 40px;
  top: 10%;
  left: 20%;
  animation: float-horizontal 25s infinite ease-in-out;
}
.cloud-1::before { width: 50px; height: 50px; top: -25px; left: 15px; }
.cloud-1::after { width: 40px; height: 40px; top: -15px; left: 50px; }

.cloud-2 {
  width: 160px;
  height: 50px;
  top: 30%;
  right: 15%;
  opacity: 0.4;
  animation: float-horizontal 35s infinite ease-in-out reverse;
}
.cloud-2::before { width: 70px; height: 70px; top: -35px; left: 20px; }
.cloud-2::after { width: 60px; height: 60px; top: -25px; left: 70px; }

.cloud-3 {
  width: 100px;
  height: 35px;
  bottom: 20%;
  left: 25%;
  opacity: 0.3;
  animation: float-horizontal 40s infinite ease-in-out;
}
.cloud-3::before { width: 40px; height: 40px; top: -20px; left: 15px; }
.cloud-3::after { width: 35px; height: 35px; top: -15px; left: 50px; }

/* Floating Birds */
.bg-bird {
  position: absolute;
  z-index: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.bird-body {
  width: 14px;
  height: 6px;
  background: #fff;
  border-radius: 50%;
  position: relative;
}

.wing-left, .wing-right {
  width: 12px;
  height: 6px;
  background: #fff;
  border-radius: 50% 50% 0 0;
  position: absolute;
  top: -4px;
}

.wing-left {
  left: -8px;
  transform-origin: right bottom;
  animation: flap-left 0.8s infinite ease-in-out alternate;
}

.wing-right {
  right: -8px;
  transform-origin: left bottom;
  animation: flap-right 0.8s infinite ease-in-out alternate;
}

.bird-1 {
  top: 15%;
  right: 25%;
  transform: scale(1.2) rotate(-15deg);
  opacity: 0.8;
  animation: fly-across 20s linear infinite;
}

.bird-2 {
  top: 20%;
  right: 20%;
  transform: scale(0.9) rotate(-10deg);
  opacity: 0.7;
  animation: fly-across 25s linear infinite;
  animation-delay: 2s;
}

@keyframes flap-left {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(-40deg); }
}

@keyframes flap-right {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(40deg); }
}

@keyframes fly-across {
  0% { transform: translate(100px, 50px) rotate(-15deg); opacity: 0; }
  10% { opacity: 0.8; }
  90% { opacity: 0.8; }
  100% { transform: translate(-800px, -200px) rotate(-15deg); opacity: 0; }
}

@keyframes float-horizontal {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(40px); }
}

@keyframes float-circle {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-30px, 30px); }
}

@keyframes float-circle-reverse {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(30px, -30px); }
}

@keyframes float-small {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

.reset-wrapper {
  position: relative;
  z-index: 10;
  display: flex;
  width: 900px;
  height: 550px;
  background: #fff;
  border-radius: 24px; /* Increased border radius */
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(135, 206, 235, 0.3); /* Softer, colored shadow */
  transition: transform 0.3s ease;
}

.mascot-side {
  flex: 1.2; /* Give slightly more space to illustration */
  background: #87CEEB; /* Match the sky color directly */
  position: relative;
  overflow: hidden;
}

.form-side {
  flex: 1;
  padding: 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #fff;
}

.reset-header {
  text-align: center;
  margin-bottom: 35px;
}

.reset-header h2 {
  font-size: 28px;
  color: #303133;
  font-weight: 600;
  margin-bottom: 8px;
  letter-spacing: 1px;
}

.reset-header p {
  color: #909399;
  font-size: 14px;
  letter-spacing: 1px;
}

.reset-form {
  padding: 0 10px;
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
  height: 48px; /* Match input height */
  background-color: #f9fafe;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #ff9f43; /* Match theme color */
  letter-spacing: 3px;
  cursor: pointer;
  user-select: none;
  transition: all 0.3s;
}

.captcha-box:hover {
  background-color: #fff;
  border-color: #ff9f43;
  box-shadow: 0 0 0 4px rgba(255, 159, 67, 0.1);
}

.reset-button {
  width: 100%;
  font-size: 16px;
  padding: 22px 0;
  font-weight: 600;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #ff9f43, #ff6b6b); /* Softer orange/red gradient */
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(255, 107, 107, 0.3);
  border-radius: 12px;
  margin-top: 10px;
}

.reset-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 25px rgba(255, 107, 107, 0.4);
  background: linear-gradient(135deg, #ffaf5e, #ff7e7e);
}

.reset-button:active {
  transform: translateY(0);
}

.login-prompt {
  text-align: center;
  margin-top: 25px;
  font-size: 14px;
  color: #606266;
}

.login-link {
  color: #ff6b6b;
  font-weight: 600;
  text-decoration: none;
  margin-left: 5px;
  position: relative;
}

.login-link::after {
  content: '';
  position: absolute;
  width: 0;
  height: 2px;
  bottom: -2px;
  left: 0;
  background-color: #ff6b6b;
  transition: width 0.3s;
}

.login-link:hover::after {
  width: 100%;
}

:deep(.el-input__wrapper) {
  box-shadow: none !important;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  padding: 12px 15px;
  background-color: #f9fafe;
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover) {
  border-color: #c0c4cc;
  background-color: #fff;
}

:deep(.el-input__wrapper.is-focus) {
  background-color: #fff;
  border-color: #ff9f43 !important;
  box-shadow: 0 0 0 4px rgba(255, 159, 67, 0.1) !important;
}

:deep(.el-input__inner) {
  height: 24px;
  color: #606266;
}

:deep(.el-input-group__prepend) {
  background-color: transparent;
  box-shadow: none;
  padding: 0 15px 0 0;
  color: #606266;
  font-weight: 500;
  border-right: 1px solid #e4e7ed;
  margin-right: 10px;
}

@media (max-width: 950px) {
  .reset-wrapper {
    width: 90%;
    max-width: 450px;
    height: auto;
    min-height: 500px;
    flex-direction: column;
  }
  
  .mascot-side {
    display: none;
  }
  
  .form-side {
    padding: 40px 30px;
  }
}
</style>