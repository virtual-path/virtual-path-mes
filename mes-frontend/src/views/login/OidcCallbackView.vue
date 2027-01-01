<template>
  <div class="oidc-callback">
    <el-card shadow="never" class="oidc-card">
      <el-icon size="36"><Loading v-if="processing" /></el-icon>
      <h2>{{ processing ? $t('正在完成单点登录...') : $t('单点登录失败') }}</h2>
      <p v-if="!processing" class="oidc-error">{{ errorMessage }}</p>
      <el-button v-if="!processing" type="primary" @click="router.replace('/login')">{{ $t('返回登录页') }}</el-button>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { removeToken, setToken } from '@/utils/auth'
import { usePermissionStore } from '@/stores/permission'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const { t } = useI18n()
const processing = ref(true)
const errorMessage = ref('')

const parseHash = () => {
  const hash = window.location.hash.replace(/^#/, '')
  const params = new URLSearchParams(hash)
  return {
    token: params.get('token') || '',
    error: params.get('error') || '',
  }
}

onMounted(async () => {
  const { token, error } = parseHash()
  // Remove sensitive params from the address bar/history immediately.
  window.history.replaceState(null, '', window.location.pathname)
  if (error) {
    processing.value = false
    errorMessage.value = decodeURIComponent(error)
    return
  }
  if (!token) {
    processing.value = false
    errorMessage.value = t('未收到登录凭证，请重新登录')
    return
  }
  const userStore = useUserStore()
  const permissionStore = usePermissionStore()
  setToken(token, true)
  try {
    userStore.token = token
    const profile = await userStore.getUserInfo()
    if (!profile) {
      throw new Error('')
    }
    ElMessage.success(t('登录成功'))
    router.replace('/dashboard')
  } catch (e: any) {
    removeToken()
    userStore.token = ''
    userStore.userInfo = null
    userStore.roles = []
    permissionStore.reset()
    processing.value = false
    errorMessage.value = e?.message || (e instanceof Error ? e.message : '') || t('单点登录失败')
  }
})
</script>

<style scoped>
.oidc-callback { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: var(--bg-app); padding: 24px; }
.oidc-card { width: 420px; text-align: center; padding: 24px; background: var(--bg-card); border-color: var(--border-color); }
.oidc-card h2 { color: var(--text-primary); margin: 14px 0 8px; font-size: 20px; }
.oidc-error { color: var(--danger); font-size: 13px; margin-bottom: 16px; word-break: break-word; }
</style>
