<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import { login } from '@/api/auth'

const { t } = useI18n()
const router = useRouter()
const toast = useToast()

const username = ref('')
const password = ref('')
const loading = ref(false)

async function onSubmit() {
  loading.value = true
  try {
    const result = await login(username.value, password.value)
    toast.add({ severity: 'success', summary: t('auth.login'), detail: result.message, life: 3000 })
    router.push('/admin/users')
  } catch (e) {
    toast.add({ severity: 'error', summary: t('auth.login'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-st-black">
    <div class="max-w-md w-full p-8 bg-st-card rounded-2xl border border-st-border shadow-2xl">
      <h1 class="text-2xl font-bold text-center mb-2 st-gradient-text">{{ $t('app.title') }}</h1>
      <h2 class="text-lg text-center mb-8 text-st-text-muted">{{ $t('auth.login') }}</h2>
      <form @submit.prevent="onSubmit" class="space-y-4">
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('auth.username') }}</label>
          <InputText v-model="username" class="w-full" />
        </div>
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('auth.password') }}</label>
          <Password v-model="password" :feedback="false" toggleMask class="w-full" />
        </div>
        <Button type="submit" :label="$t('auth.login')" :loading="loading" class="w-full" />
      </form>
      <div class="mt-4 text-center">
        <router-link to="/admin/users" class="text-st-gold hover:text-st-orange transition-colors">
          {{ $t('auth.skipToAdmin') }}
        </router-link>
      </div>
    </div>
  </div>
</template>
