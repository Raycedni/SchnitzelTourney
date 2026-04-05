<script setup lang="ts">
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

defineProps<{
  placement: number
}>()
</script>

<template>
  <span
    v-if="placement === 1"
    class="bg-yellow-400 text-yellow-900 px-2 py-0.5 rounded-full text-xs font-bold"
  >
    {{ $t('admin.records.placement.first') }}
  </span>
  <span
    v-else-if="placement === 2"
    class="bg-gray-300 text-gray-800 px-2 py-0.5 rounded-full text-xs font-bold"
  >
    {{ $t('admin.records.placement.second') }}
  </span>
  <span
    v-else-if="placement === 3"
    class="bg-amber-600 text-white px-2 py-0.5 rounded-full text-xs font-bold"
  >
    {{ $t('admin.records.placement.third') }}
  </span>
  <span
    v-else
    class="bg-gray-100 text-gray-600 px-2 py-0.5 rounded-full text-xs font-bold"
  >
    {{ $t('admin.records.placement.nth', { n: placement }) }}
  </span>
</template>
