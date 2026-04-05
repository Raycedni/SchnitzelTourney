<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold">{{ $t('admin.users.title') }}</h1>
      <button
        class="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 transition-colors"
        @click="router.push('/admin/users/new')"
      >
        {{ $t('admin.users.createNew') }}
      </button>
    </div>
    <!-- Plan 04 will implement full CRUD DataTable here -->
    <p class="text-gray-500">{{ $t('admin.users.placeholder') }}</p>
  </div>
</template>
