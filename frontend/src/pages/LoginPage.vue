<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useToast } from 'primevue/usetoast'

const router = useRouter()
const toast = useToast()

const username = ref('')
const password = ref('')

async function handleLogin() {
  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value }),
    })
    if (response.ok) {
      toast.add({ severity: 'success', summary: 'OK', life: 3000 })
      router.push('/admin/users')
    } else {
      toast.add({ severity: 'error', summary: 'Login failed', life: 3000 })
    }
  } catch {
    toast.add({ severity: 'error', summary: 'Login failed', life: 3000 })
  }
}
</script>

<template>
  <div class="flex items-center justify-center min-h-screen bg-gray-100">
    <div class="max-w-md w-full mx-auto mt-20 p-8 bg-white rounded-lg shadow">
      <h1 class="text-2xl font-bold mb-6 text-center">{{ $t('auth.login') }}</h1>

      <form @submit.prevent="handleLogin" class="space-y-4">
        <div>
          <label for="username" class="block text-sm font-medium text-gray-700 mb-1">
            {{ $t('auth.username') }}
          </label>
          <input
            id="username"
            v-model="username"
            type="text"
            class="w-full border border-gray-300 rounded px-3 py-2"
          />
        </div>

        <div>
          <label for="password" class="block text-sm font-medium text-gray-700 mb-1">
            {{ $t('auth.password') }}
          </label>
          <input
            id="password"
            v-model="password"
            type="password"
            class="w-full border border-gray-300 rounded px-3 py-2"
          />
        </div>

        <button
          type="submit"
          class="w-full bg-blue-600 text-white py-2 rounded hover:bg-blue-700 transition-colors"
        >
          {{ $t('auth.login') }}
        </button>
      </form>

      <div class="mt-4 text-center">
        <RouterLink to="/admin/users" class="text-sm text-blue-600 hover:underline">
          {{ $t('auth.skipToAdmin') }}
        </RouterLink>
      </div>
    </div>
  </div>
</template>
