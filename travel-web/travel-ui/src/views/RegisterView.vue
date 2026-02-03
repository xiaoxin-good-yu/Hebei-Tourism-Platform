<script setup>
import { reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { register as userRegister } from '@/api/user.ts';
import { useRouter } from 'vue-router';
import { Lock, Iphone } from '@element-plus/icons-vue';

const router = useRouter();
const registerFormRef = ref();

const registerForm = reactive({
  phoneNumber: '',
  password: '',
  confirmPassword: '',
});

const validatePhoneNumber = (rule, value, callback) => {
  const phoneRegex = /^1[0-9]{10}$/;
  if (!value) {
    callback(new Error('请输入手机号'));
  } else if (!phoneRegex.test(value)) {
    callback(new Error('手机号格式不正确，需为11位数字且以1开头'));
  } else {
    callback();
  }
};

const validatePassword = (rule, value, callback) => {
  const passwordRegex = /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/;
  if (!value) {
    callback(new Error('请输入密码'));
  } else if (!passwordRegex.test(value)) {
    callback(new Error('密码必须是6-20位字母和数字的组合'));
  } else {
    callback();
  }
};

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请确认密码'));
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'));
  } else {
    callback();
  }
};

const rules = {
  phoneNumber: [{ validator: validatePhoneNumber, trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }],
};

const loading = ref(false);

const register = async () => {
  if (!registerFormRef.value) return;
  
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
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
  <div class="register-container">
    <div class="register-overlay">
      <el-card class="register-card">
        <div class="register-header">
          <h2>用户注册</h2>
          <p>加入我们，开启精彩旅程</p>
        </div>
        
        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="rules"
          class="register-form"
          size="large"
        >
          <el-form-item prop="phoneNumber">
            <el-input 
              v-model="registerForm.phoneNumber" 
              placeholder="请输入手机号" 
              :prefix-icon="Iphone"
            >
              <template #prepend>+86</template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="registerForm.password" 
              type="password" 
              placeholder="请设置密码 (6-20位字母和数字)" 
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input 
              v-model="registerForm.confirmPassword" 
              type="password" 
              placeholder="请确认密码" 
              :prefix-icon="Lock"
              show-password
              @keyup.enter="register"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              class="register-button" 
              :loading="loading" 
              @click="register" 
              round
            >
              立即注册
            </el-button>
          </el-form-item>
          
          <div class="login-prompt">
            已有账号？
            <router-link to="/login" class="login-link">立即登录</router-link>
          </div>
          
          <div class="agreement-text">
            注册即视为同意
            <a href="#">用户服务协议</a> 和 <a href="#">隐私政策</a>
          </div>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.register-container {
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

.register-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(2px);
}

.register-overlay {
  z-index: 1;
  width: 100%;
  display: flex;
  justify-content: center;
  padding: 20px;
}

.register-card {
  width: 420px;
  max-width: 95%;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: none;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
  margin-top: 10px;
}

.register-header h2 {
  font-size: 28px;
  color: #303133;
  font-weight: 600;
  margin-bottom: 8px;
}

.register-header p {
  color: #909399;
  font-size: 14px;
}

.register-form {
  padding: 0 10px;
}

.register-button {
  width: 100%;
  font-size: 16px;
  padding: 22px 0;
  font-weight: bold;
  letter-spacing: 1px;
  background: linear-gradient(90deg, #ff8c00, #ff5e00);
  border: none;
  transition: transform 0.2s, box-shadow 0.2s;
  margin-top: 10px;
}

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 94, 0, 0.3);
  background: linear-gradient(90deg, #ff9d2e, #ff701a);
}

.register-button:active {
  transform: translateY(0);
}

.login-prompt {
  text-align: center;
  margin-top: 10px;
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