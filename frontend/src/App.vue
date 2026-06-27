<template>
  <el-container>
    <el-header v-if="user" class="app-header">
      <div class="logo" @click="goHome">
        <el-icon :size="28"><School /></el-icon>
        <span>CampusEats 校园外卖</span>
      </div>
      <el-menu :default-active="route" mode="horizontal" router class="nav-menu" :ellipsis="false">
        <el-menu-item v-if="userRole === 'STUDENT'" index="/student">
          <el-icon><User /></el-icon> 学生端
        </el-menu-item>
        <el-menu-item v-if="userRole === 'MERCHANT'" index="/merchant">
          <el-icon><Shop /></el-icon> 商家端
        </el-menu-item>
        <el-menu-item v-if="userRole === 'RIDER'" index="/rider">
          <el-icon><Bicycle /></el-icon> 骑手端
        </el-menu-item>
        <el-menu-item index="/messages">
          <el-icon><Bell /></el-icon> 消息
        </el-menu-item>
      </el-menu>
      <div class="user-area" v-if="userData">
        <el-tag>{{ roleLabel }}</el-tag>
        <span class="nickname">{{ userData.nickname || userData.username }}</span>
        <el-button type="danger" text @click="logout" style="color:#fff">退出</el-button>
      </div>
    </el-header>
    <el-main>
      <router-view @login-success="onLoginSuccess" />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const routeObj = useRoute()
const route = computed(() => routeObj.path)
const router = useRouter()

const user = ref(localStorage.getItem('user'))
const userData = computed(() => {
  try { return JSON.parse(user.value) } catch { return null }
})
const userRole = computed(() => userData.value?.role || '')

const roleLabel = computed(() => {
  if (userRole.value === 'STUDENT') return '学生'
  if (userRole.value === 'MERCHANT') return '商家'
  if (userRole.value === 'RIDER') return '骑手'
  return ''
})

const goHome = () => {
  if (userRole.value === 'MERCHANT') router.push('/merchant')
  else if (userRole.value === 'RIDER') router.push('/rider')
  else router.push('/student')
}

const logout = () => {
  localStorage.removeItem('user')
  user.value = null
  router.push('/login')
}

const onLoginSuccess = () => {
  user.value = localStorage.getItem('user')
}

// 监听路由变化，同步登录状态
router.afterEach(() => {
  user.value = localStorage.getItem('user')
})
</script>

<style>
.app-header {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #409eff, #337ecc);
  padding: 0 20px;
  height: 60px !important;
  box-shadow: 0 2px 8px rgba(0,0,0,.1);
  position: sticky;
  top: 0;
  z-index: 1000;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
  margin-right: 30px;
}
.nav-menu {
  background: transparent !important;
  border-bottom: none !important;
  flex: 1;
}
.nav-menu .el-menu-item {
  color: rgba(255,255,255,.85) !important;
  border-bottom: 2px solid transparent !important;
  font-size: 15px;
}
.nav-menu .el-menu-item:hover,
.nav-menu .el-menu-item.is-active {
  color: #fff !important;
  border-bottom-color: #fff !important;
  background: rgba(255,255,255,.1) !important;
}
.user-area {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
}
.nickname { font-size: 14px; opacity: 0.9; }
.el-main {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  width: 100%;
}
</style>
