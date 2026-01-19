<script setup>
import { ref, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { login as userLogin } from '@/api/user.ts';
import { useRouter } from 'vue-router';

const router = useRouter();

const loginForm = reactive({
  phoneNumber: '',
  password: '',
});

const errors = reactive({
  phoneNumber: '',
  password: '',
});

const validatePhoneNumber = () => {
  const phoneRegex = /^(?:\+86)?\d{11}$/;
  if (!loginForm.phoneNumber) {
    errors.phoneNumber = '手机号不能为空';
  } else if (!phoneRegex.test(loginForm.phoneNumber)) {
    errors.phoneNumber = '手机号格式不正确，必须是11位数字，或以+86开头后跟11位数字';
  } else {
    errors.phoneNumber = '';
  }
};

const validatePassword = () => {
  const passwordRegex = /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/;
  if (!loginForm.password) {
    errors.password = '密码不能为空';
  } else if (!passwordRegex.test(loginForm.password)) {
    errors.password = '密码必须是6-20位字母和数字的组合';
  } else {
    errors.password = '';
  }
};

const login = async () => {
  validatePhoneNumber();
  validatePassword();

  if (!errors.phoneNumber && !errors.password) {
    try {
      const response = await userLogin(loginForm.phoneNumber, loginForm.password);
      if (response.code === 200) {
        ElMessage.success('登录成功');
        console.log('Received token:', response.data); // 打印从后端接收到的token
        if (response.data && typeof response.data === 'string') {
          localStorage.setItem('token', response.data); // 存储token
        } else {
          ElMessage.error('登录成功，但未获取到有效的token');
        }
        router.replace('/');
      } else {
        ElMessage.error(response.msg || '登录失败');
      }
    } catch (error) {
      if (error.response) {
        ElMessage.error(error.response.data.msg || '登录失败');
      } else if (error.request) {
        ElMessage.error('服务器无响应');
      } else {
        ElMessage.error('网络错误或请求失败');
      }
    }
  }
};
</script>

<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>用户登录</h2>
      </div>
      <div class="login-form">
        <div class="form-group">
          <span class="country-code">+86</span>
          <input type="text" placeholder="请输入手机号" v-model="loginForm.phoneNumber" @blur="validatePhoneNumber" />
        </div>
        <div v-if="errors.phoneNumber" class="error-message">{{ errors.phoneNumber }}</div>
        <div class="form-group">
          <input type="password" placeholder="请输入密码" v-model="loginForm.password" @blur="validatePassword" />
        </div>
        <div v-if="errors.password" class="error-message">{{ errors.password }}</div>
        <div class="forgot-password">
          <router-link to="/reset-password">忘记密码?</router-link>
        </div>
        <button class="login-button" @click="login">立即登录</button>
        <div class="register-link">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
        <div class="agreement">
          登录或完成注册即视为同意《<a href="#">用户服务协议</a>》和《<a href="#">隐私政策</a>》
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5;
  background-image: url('../assets/images/login.jpg');
  background-size: cover;
  background-position: center;
}

.login-box {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  width: 400px;
  text-align: center;
}

.login-header h2 {
  font-size: 28px;
  color: #333;
  margin-bottom: 30px;
}

.form-group {
  display: flex;
  margin-bottom: 20px;
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.country-code {
  background-color: #eee;
  padding: 10px 15px;
  border-right: 1px solid #ddd;
  color: #555;
  font-size: 16px;
  display: flex;
  align-items: center;
}

.form-group input {
  flex-grow: 1;
  border: none;
  padding: 10px 15px;
  font-size: 16px;
  outline: none;
}

.forgot-password {
  text-align: right;
  margin-bottom: 20px;
}

.forgot-password a {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
}

.login-button {
  width: 100%;
  padding: 12px;
  background-color: #ff8c00;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 18px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.login-button:hover {
  background-color: #e07b00;
}

.register-link {
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.register-link a {
  color: #409eff;
  text-decoration: none;
}

.agreement {
  margin-top: 30px;
  font-size: 12px;
  color: #999;
}

.agreement a {
  color: #409eff;
  text-decoration: none;
}

.error-message {
  color: red;
  font-size: 12px;
  margin-top: -15px;
  margin-bottom: 10px;
  text-align: left;
}

@media (max-width: 768px) {
  .login-box {
    width: 90%;
    padding: 20px;
  }

  .login-header h2 {
    font-size: 24px;
  }

  .form-group input,
  .country-code,
  .login-button {
    font-size: 14px;
  }

  .forgot-password,
  .register-link,
  .agreement {
    font-size: 12px;
  }
}
</style>