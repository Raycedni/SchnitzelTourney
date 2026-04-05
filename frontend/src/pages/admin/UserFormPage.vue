<script setup lang="ts">
import { useRoute } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()
const isEdit = computed(() => !!route.params['id'])
</script>

<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">
      {{ isEdit ? $t('admin.users.edit') : $t('admin.users.createNew') }}
    </h1>
    <!-- Plan 04 will implement full user form here -->
    <p class="text-gray-500">{{ $t('admin.users.formPlaceholder') }}</p>
  </div>
</template>
