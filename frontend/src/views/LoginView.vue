<template>
  <div class="login-wrapper">
    <el-card class="login-card">
      <template #header>
        <div class="login-header">
          <el-icon :size="36" color="#409eff"><School /></el-icon>
          <h2>CampusEats 校园外卖</h2>
          <p>微服务外卖平台</p>
        </div>
      </template>

      <el-tabs v-model="tab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="form" label-width="0" @submit.prevent="doLogin">
            <el-form-item><el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" /></el-form-item>
            <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password /></el-form-item>
            <el-form-item><el-button type="primary" size="large" style="width:100%" @click="doLogin" :loading="loading">登 录</el-button></el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form :model="regForm" label-width="0" @submit.prevent="doRegister">
            <el-form-item><el-input v-model="regForm.username" placeholder="用户名/学号" prefix-icon="User" size="large" /></el-form-item>
            <el-form-item><el-input v-model="regForm.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password /></el-form-item>
            <el-form-item><el-input v-model="regForm.nickname" placeholder="昵称" prefix-icon="UserFilled" size="large" /></el-form-item>
            <el-form-item><el-input v-model="regForm.phone" placeholder="手机号" prefix-icon="Phone" size="large" /></el-form-item>
            <el-form-item>
              <el-select v-model="regForm.role" placeholder="选择角色" size="large" style="width:100%">
                <el-option label="学生" value="STUDENT" />
                <el-option label="商家" value="MERCHANT" />
                <el-option label="骑手" value="RIDER" />
              </el-select>
            </el-form-item>
            <el-form-item><el-button type="success" size="large" style="width:100%" @click="doRegister" :loading="loading">注 册</el-button></el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="tips">
        <el-alert title="测试账号" type="info" :closable="false" show-icon>
          <p>学生: testuser / 123456</p>
        </el-alert>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api'

const router = useRouter()
const tab = ref('login')
const loading = ref(false)

const form = reactive({ username: 'testuser', password: '123456' })
const regForm = reactive({ username: '', password: '', nickname: '', phone: '', role: 'STUDENT' })

const rolePage = (role) => {
  if (role === 'MERCHANT') return '/merchant'
  if (role === 'RIDER') return '/rider'
  return '/student'
}

const doLogin = async () => {
  if (!form.username || !form.password) return ElMessage.warning('请输入用户名和密码')
  loading.value = true
  try {
    const res = await login({ username: form.username, password: form.password })
    if (res.data.code === 200) {
      const user = res.data.data
      localStorage.setItem('user', JSON.stringify(user))
      ElMessage.success('登录成功')
      router.push(rolePage(user.role))
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (_) { ElMessage.error('登录失败') }
  finally { loading.value = false }
}

const doRegister = async () => {
  if (!regForm.username || !regForm.password) return ElMessage.warning('请填写必填项')
  loading.value = true
  try {
    const res = await register(regForm)
    if (res.data.code === 200) {
      ElMessage.success('注册成功，请登录')
      tab.value = 'login'
      form.username = regForm.username
      regForm.username = ''; regForm.password = ''; regForm.nickname = ''; regForm.phone = ''
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (_) { ElMessage.error('注册失败') }
  finally { loading.value = false }
}
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 420px;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0,0,0,.3);
}
.login-header {
  text-align: center;
}
.login-header h2 {
  margin: 8px 0 4px;
  font-size: 24px;
  color: #303133;
}
.login-header p {
  color: #909399;
  font-size: 13px;
}
.tips {
  margin-top: 12px;
}
.tips p {
  margin: 2px 0;
  font-size: 13px;
}
</style>
