<script setup>
import { reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { login as userLogin } from '@/api/user.ts';
import { useRouter } from 'vue-router';
import { User, Lock, Iphone } from '@element-plus/icons-vue';

const router = useRouter();
const loginFormRef = ref();

const loginForm = reactive({
  phoneNumber: '',
  password: '',
});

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
      try {
        const response = await userLogin(loginForm.phoneNumber, loginForm.password);
        if (response.code === 200) {
          ElMessage.success('登录成功');
          if (response.data && typeof response.data === 'string') {
            localStorage.setItem('token', response.data);
          }
          router.replace('/');
        } else {
          ElMessage.error(response.msg || '登录失败');
        }
      } catch (error) {
        if (error.response) {
          ElMessage.error(error.response.data.msg || '登录失败');
        } else {
          ElMessage.error('网络错误或请求失败');
        }
      } finally {
        loading.value = false;
      }
    }
  });
};
</script>

<template>
  <div class="login-container">
    <div class="login-overlay">
      <el-card class="login-card">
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
        >
          <el-form-item prop="phoneNumber">
            <el-input 
              v-model="loginForm.phoneNumber" 
              placeholder="请输入手机号" 
              :prefix-icon="Iphone"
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
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw;
  background-image: url('../assets/images/login.jpg');
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}

/* Add a dark overlay to ensure text readability if needed, though we use a card */
.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3); /* Slight dimming of background */
  backdrop-filter: blur(2px);
}

.login-overlay {
  z-index: 1;
  width: 100%;
  display: flex;
  justify-content: center;
  padding: 20px;
}

.login-card {
  width: 420px;
  max-width: 95%;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.95); /* Slight transparency */
  backdrop-filter: blur(10px);
  border: none;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
  margin-top: 10px;
}

.login-header h2 {
  font-size: 28px;
  color: #303133;
  font-weight: 600;
  margin-bottom: 8px;
}

.login-header p {
  color: #909399;
  font-size: 14px;
}

.login-form {
  padding: 0 10px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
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
  font-size: 16px;
  padding: 22px 0;
  font-weight: bold;
  letter-spacing: 1px;
  background: linear-gradient(90deg, #ff8c00, #ff5e00);
  border: none;
  transition: transform 0.2s, box-shadow 0.2s;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 94, 0, 0.3);
  background: linear-gradient(90deg, #ff9d2e, #ff701a);
}

.login-button:active {
  transform: translateY(0);
}

.register-prompt {
  text-align: center;
  margin-top: 10px;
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
  margin-top: 30px;
  text-align: center;
  font-size: 12px;
  color: #909399;
}

.agreement-text a {
  color: #409eff;
  text-decoration: none;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  border-radius: 8px;
  padding: 8px 15px;
}

:deep(.el-input__wrapper:hover), :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #ff8c00 inset;
}
</style>