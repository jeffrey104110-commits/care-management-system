<template>
  <div class="login-container">
    <div class="login-card">
      <h2>慈濟長照管理系統</h2>
      <p class="subtitle">Care Management System</p>
      <div class="form-group">
        <label>帳號：</label>
        <input v-model="username" type="text" placeholder="請輸入帳號" />
      </div>
      <div class="form-group">
        <label>密碼：</label>
        <input v-model="password" type="password" placeholder="請輸入密碼" />
      </div>
      <button class="btn-login" @click="handleLogin" :disabled="isLoading">
        {{ isLoading ? '登入中...' : '確認登入' }}
      </button>
      <div v-if="message" class="alert alert-error">{{ message }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter() // 取得路由小幫手
const username = ref('')
const password = ref('')
const isLoading = ref(false)
const message = ref('')

const handleLogin = async () => {
  if (!username.value || !password.value) { message.value = '請填寫帳號與密碼！'; return }
  isLoading.value = true; message.value = ''
  try {
    const response = await axios.post('http://localhost:8080/api/auth/login', {
      username: username.value,
      password: password.value
    })

    // 儲存完整的使用者狀態
    localStorage.setItem('user', JSON.stringify({
      id: response.data.id || 2, // 模擬或使用真實 ID
      realName: response.data.realName,
      role: response.data.role
    }))

    // 🎯 核心分流：依照後端回傳的 role 跳轉到不同門牌號碼！
    if (response.data.role === 'ADMIN') {
      router.push('/admin/beds') // 管理員去床位與審批後台
    } else if (response.data.role === 'FAMILY') {
      router.push('/family/dashboard') // 家屬去線上服務平台
    } else {
      message.value = '未知的使用者權限角色！'
    }

  } catch (error) {
    message.value = error.response?.status === 401 ? '帳號或密碼錯誤！' : '連線後端失敗！'
  } finally { isLoading.value = false }
}


</script>

<style scoped>
.login-container { display: flex; justify-content: center; align-items: center; min-height: 100vh; background-color: #f4f6f9; width: 100vw;}
.login-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); width: 100%; max-width: 400px; text-align: center; }
h2 { color: #2c3e50; margin-bottom: 5px; }
.subtitle { color: #95a5a6; font-size: 14px; margin-bottom: 30px; }
.form-group { text-align: left; margin-bottom: 20px; }
label { display: block; margin-bottom: 8px; color: #34495e; font-weight: bold; }
input { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; font-size: 15px; background: white; color: #333 !important; }
.btn-login { width: 100%; padding: 14px; background-color: #27ae60; color: white; border: none; border-radius: 6px; font-size: 16px; cursor: pointer; font-weight: bold; }
.alert-error { background-color: #fdedec; color: #e74c3c; padding: 12px; border-radius: 6px; margin-top: 15px; font-weight: bold; text-align: center; }
</style>

