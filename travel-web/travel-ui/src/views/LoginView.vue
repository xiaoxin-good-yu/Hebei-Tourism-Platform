<script setup>
import { reactive, ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user';
import { User, Lock, Iphone } from '@element-plus/icons-vue';
import LoginMascots from '@/components/LoginMascots.vue';

const router = useRouter();
const userStore = useUserStore();
const loginFormRef = ref();

const loginForm = reactive({
  phoneNumber: '',
  password: '',
});

const focusTarget = ref('none');
const loginStatus = ref('idle');

const handleFocus = (target) => {
  focusTarget.value = target;
  loginStatus.value = 'idle'; // Reset status on focus
};

const handleBlur = () => {
  focusTarget.value = 'none';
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

const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入密码'));
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6位'));
  } else {
    callback();
  }
};

const rules = {
  phoneNumber: [{ validator: validatePhoneNumber, trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }],
};

const loading = ref(false);

const login = async () => {
  if (!loginFormRef.value) return;
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      loginStatus.value = 'validating';
      try {
        const success = await userStore.login(loginForm.phoneNumber, loginForm.password);
        if (success) {
          loginStatus.value = 'success';
          ElMessage.success('登录成功');
          // Delay redirect slightly to show happy animation
          setTimeout(() => {
            router.replace('/');
          }, 1000);
        } else {
          loginStatus.value = 'error';
          ElMessage.error('登录失败');
        }
      } catch (error) {
        loginStatus.value = 'error';
        if (error.response) {
          ElMessage.error(error.response.data.msg || '登录失败');
        } else {
          ElMessage.error('网络错误或请求失败');
        }
      } finally {
        loading.value = false;
      }
    } else {
       loginStatus.value = 'error';
    }
  });
};
</script>

<template>
  <div class="login-container">
    <div class="login-wrapper">
      <div class="mascot-side">
        <LoginMascots :focus-target="focusTarget" :status="loginStatus" />
      </div>
      
      <div class="form-side">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>开启您的美好旅程</p>
        </div>
        
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          size="large"
          @submit.prevent
        >
          <el-form-item prop="phoneNumber">
            <el-input 
              v-model="loginForm.phoneNumber" 
              placeholder="请输入手机号" 
              :prefix-icon="Iphone"
              @focus="handleFocus('username')"
              @blur="handleBlur"
            >
              <template #prepend>+86</template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="loginForm.password" 
              type="password" 
              placeholder="请输入密码" 
              :prefix-icon="Lock"
              show-password
              @focus="handleFocus('password')"
              @blur="handleBlur"
              @keyup.enter="login"
            />
          </el-form-item>
          
          <div class="form-actions">
            <router-link to="/reset-password" class="forgot-pwd">忘记密码?</router-link>
          </div>
          
          <el-form-item>
            <el-button 
              type="primary" 
              class="login-button" 
              native-type="button"
              :loading="loading" 
              @click="login" 
              round
            >
              立即登录
            </el-button>
          </el-form-item>
          
          <div class="register-prompt">
            还没有账号？
            <router-link to="/register" class="register-link">立即注册</router-link>
          </div>
          
          <div class="agreement-text">
            登录即代表同意
            <a href="#">用户协议</a> 和 <a href="#">隐私政策</a>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw;
  /* Tree background */
  background-image: url('../assets/images/tree.jpg');
  background-size: cover;
  background-position: center bottom; /* Align to bottom to show grass */
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  /* Removed blur to keep image clear, light overlay for consistency */
  background: rgba(0, 0, 0, 0.1); 
  z-index: 0;
}

.login-wrapper {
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

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  font-size: 32px;
  color: #303133;
  font-weight: 700;
  margin-bottom: 10px;
}

.login-header p {
  color: #909399;
  font-size: 16px;
}

.login-form {
  padding: 0 20px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 25px;
}

.forgot-pwd {
  color: #409eff;
  font-size: 14px;
  text-decoration: none;
}

.forgot-pwd:hover {
  text-decoration: underline;
}

.login-button {
  width: 100%;
  font-size: 18px;
  padding: 24px 0;
  font-weight: bold;
  letter-spacing: 2px;
  background: linear-gradient(90deg, #ff8c00, #ff5e00);
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 94, 0, 0.2);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 94, 0, 0.3);
  background: linear-gradient(90deg, #ff9d2e, #ff701a);
}

.login-button:active {
  transform: translateY(0);
}

.register-prompt {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}

.register-link {
  color: #ff8c00;
  font-weight: 600;
  text-decoration: none;
  margin-left: 5px;
}

.register-link:hover {
  text-decoration: underline;
}

.agreement-text {
  margin-top: auto;
  text-align: center;
  font-size: 12px;
  color: #909399;
  padding-top: 20px;
}

.agreement-text a {
  color: #409eff;
  text-decoration: none;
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
  .login-wrapper {
    width: 450px;
    height: auto;
    min-height: 550px;
  }
  
  .mascot-side {
    display: none;
  }
}
</style>