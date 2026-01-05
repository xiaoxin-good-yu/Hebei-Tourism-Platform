<script setup>
import { ref, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { register as userRegister } from '@/api/user.ts';
import { useRouter } from 'vue-router';

const router = useRouter();

const registerForm = reactive({
  phoneNumber: '',
  password: '',
  confirmPassword: '',
});

const errors = reactive({
  phoneNumber: '',
  password: '',
  confirmPassword: '',
});

const validatePhoneNumber = () => {
  const phoneRegex = /^1[0-9]{10}$/;
  if (!registerForm.phoneNumber) {
    errors.phoneNumber = '手机号不能为空';
  } else if (!phoneRegex.test(registerForm.phoneNumber)) {
    errors.phoneNumber = '手机号格式不正确，必须是11位数字且以1开头';
  } else {
    errors.phoneNumber = '';
  }
};

const validatePassword = () => {
  const passwordRegex = /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/;
  if (!registerForm.password) {
    errors.password = '密码不能为空';
  } else if (!passwordRegex.test(registerForm.password)) {
    errors.password = '密码必须是6-20位字母和数字的组合';
  } else {
    errors.password = '';
  }
};

const validateConfirmPassword = () => {
  if (!registerForm.confirmPassword) {
    errors.confirmPassword = '请确认密码';
  } else if (registerForm.confirmPassword !== registerForm.password) {
    errors.confirmPassword = '两次输入的密码不一致';
  } else {
    errors.confirmPassword = '';
  }
};

const register = async () => {
  validatePhoneNumber();
  validatePassword();
  validateConfirmPassword();

  if (!errors.phoneNumber && !errors.password && !errors.confirmPassword) {
    try {
      const response = await userRegister(registerForm.phoneNumber, registerForm.password);
      if (response.code === 200) {
        ElMessage.success('注册成功');
        router.push('/login');
      } else {
        ElMessage.error(response.msg || '注册失败');
      }
    } catch (error) {
      if (error.response) {
        ElMessage.error(error.response.data.msg || '注册失败');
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
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <h2>用户注册</h2>
      </div>
      <div class="register-form">
        <div class="form-group">
          <span class="country-code">+86</span>
          <input type="text" placeholder="请输入手机号" v-model="registerForm.phoneNumber" @blur="validatePhoneNumber" />
        </div>
        <div v-if="errors.phoneNumber" class="error-message">{{ errors.phoneNumber }}</div>
        <div class="form-group">
          <input type="password" placeholder="请设置密码" v-model="registerForm.password" @blur="validatePassword" />
        </div>
        <div v-if="errors.password" class="error-message">{{ errors.password }}</div>
        <div class="form-group">
          <input type="password" placeholder="请确认密码" v-model="registerForm.confirmPassword" @blur="validateConfirmPassword" />
        </div>
        <div v-if="errors.confirmPassword" class="error-message">{{ errors.confirmPassword }}</div>
        <button class="register-button" @click="register">立即注册</button>
        <div class="login-link">
          已有账号？<router-link to="/login">立即登录</router-link>
        </div>
        <div class="agreement">
          注册即视为同意《<a href="#">用户服务协议</a>》和《<a href="#">隐私政策</a>》
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5;
  background-image: url('../assets/images/login.jpg');
  background-size: cover;
  background-position: center;
}

.register-box {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  width: 400px;
  text-align: center;
}

.register-header h2 {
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

.register-button {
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

.register-button:hover {
  background-color: #e07b00;
}

.login-link {
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.login-link a {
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
  .register-box {
    width: 90%;
    padding: 20px;
  }

  .register-header h2 {
    font-size: 24px;
  }

  .form-group input,
  .country-code,
  .register-button {
    font-size: 14px;
  }

  .login-link,
  .agreement {
    font-size: 12px;
  }
}
</style>