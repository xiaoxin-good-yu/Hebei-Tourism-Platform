<template>
  <div class="reset-password-container">
    <div class="reset-password-box">
      <div class="reset-password-header">
        <h2>重置密码</h2>
      </div>
      <div class="reset-password-form">
        <div class="form-group">
          <span class="country-code">+86</span>
          <input type="text" placeholder="请输入手机号" v-model="resetPasswordForm.phoneNumber" @blur="validatePhoneNumber" />
        </div>
        <div v-if="errors.phoneNumber" class="error-message">{{ errors.phoneNumber }}</div>
        <div class="form-group">
          <input type="password" placeholder="请设置新密码" v-model="resetPasswordForm.newPassword" @blur="validateNewPassword" />
        </div>
        <div v-if="errors.newPassword" class="error-message">{{ errors.newPassword }}</div>
        <div class="form-group">
          <input type="password" placeholder="请确认新密码" v-model="resetPasswordForm.confirmNewPassword" @blur="validateConfirmNewPassword" />
        </div>
        <div v-if="errors.confirmNewPassword" class="error-message">{{ errors.confirmNewPassword }}</div>
        <div class="form-group captcha-group">
          <input type="text" placeholder="请输入验证码" v-model="resetPasswordForm.captcha" @blur="validateCaptcha" />
          <div class="captcha" @click="refreshCaptcha">{{ captchaText }}</div>
        </div>
        <div v-if="errors.captcha" class="error-message">{{ errors.captcha }}</div>
        <button class="reset-password-button" @click="resetPassword">确认重置</button>
        <div class="login-link">
          想起密码了？<router-link to="/login">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { resetPassword as userResetPassword } from '@/api/user.ts';
import { useRouter } from 'vue-router';

const router = useRouter();

const resetPasswordForm = reactive({
  phoneNumber: '',
  newPassword: '',
  confirmNewPassword: '',
  captcha: '',
});

const errors = reactive({
  phoneNumber: '',
  newPassword: '',
  confirmNewPassword: '',
  captcha: '',
});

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

const validatePhoneNumber = () => {
  const phoneRegex = /^(?:\+86)?\d{11}$/;
  if (!resetPasswordForm.phoneNumber) {
    errors.phoneNumber = '手机号不能为空';
  } else if (!phoneRegex.test(resetPasswordForm.phoneNumber)) {
    errors.phoneNumber = '手机号格式不正确，必须是11位数字，或以+86开头后跟11位数字';
  } else {
    errors.phoneNumber = '';
  }
};

const validateNewPassword = () => {
  const passwordRegex = /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/;
  if (!resetPasswordForm.newPassword) {
    errors.newPassword = '新密码不能为空';
  } else if (!passwordRegex.test(resetPasswordForm.newPassword)) {
    errors.newPassword = '密码必须是6-20位字母和数字的组合';
  } else {
    errors.newPassword = '';
  }
};

const validateConfirmNewPassword = () => {
  if (!resetPasswordForm.confirmNewPassword) {
    errors.confirmNewPassword = '请确认新密码';
  } else if (resetPasswordForm.confirmNewPassword !== resetPasswordForm.newPassword) {
    errors.confirmNewPassword = '两次输入的密码不一致';
  } else {
    errors.confirmNewPassword = '';
  }
};

const validateCaptcha = () => {
  if (!resetPasswordForm.captcha) {
    errors.captcha = '验证码不能为空';
  } else if (resetPasswordForm.captcha.toLowerCase() !== captchaText.value.toLowerCase()) {
    errors.captcha = '验证码不正确';
  } else {
    errors.captcha = '';
  }
};

const resetPassword = async () => {
  validatePhoneNumber();
  validateNewPassword();
  validateConfirmNewPassword();
  validateCaptcha();

  if (!errors.phoneNumber && !errors.newPassword && !errors.confirmNewPassword && !errors.captcha) {
    try {
      const response = await userResetPassword(resetPasswordForm.phoneNumber, resetPasswordForm.newPassword);
      if (response.code === 200) {
        ElMessage.success('密码重置成功');
        router.push('/login');
      } else {
        ElMessage.error(response.msg || '密码重置失败');
      }
    } catch (error) {
      if (error.response) {
        ElMessage.error(error.response.data.msg || '密码重置失败');
      } else if (error.request) {
        ElMessage.error('服务器无响应');
      } else {
        ElMessage.error('网络错误或请求失败');
      }
    }
  }
};

onMounted(() => {
  generateCaptcha();
});
</script>

<style scoped>
.reset-password-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5;
  background-image: url('../assets/images/login.jpg');
  background-size: cover;
  background-position: center;
}

.reset-password-box {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  width: 400px;
  text-align: center;
}

.reset-password-header h2 {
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

.captcha-group {
  display: flex;
  align-items: center;
}

.captcha {
  width: 100px;
  height: 40px;
  line-height: 40px;
  background-color: #eee;
  color: #333;
  font-size: 20px;
  font-weight: bold;
  text-align: center;
  cursor: pointer;
  user-select: none;
  border-left: 1px solid #ddd;
}

.reset-password-button {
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

.reset-password-button:hover {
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

@media (max-width: 768px) {
  .reset-password-box {
    width: 90%;
    padding: 20px;
  }

  .reset-password-header h2 {
    font-size: 24px;
  }

  .form-group input,
  .country-code,
  .reset-password-button,
  .captcha {
    font-size: 14px;
  }

  .login-link {
    font-size: 12px;
  }
}
.error-message {
  color: red;
  font-size: 12px;
  margin-top: -15px;
  margin-bottom: 10px;
  text-align: left;
}
</style>