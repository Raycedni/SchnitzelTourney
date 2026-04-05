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
    class="st-gradient text-st-black px-2.5 py-0.5 rounded-full text-xs font-bold shadow-sm"
  >
    {{ $t('admin.records.placement.first') }}
  </span>
  <span
    v-else-if="placement === 2"
    class="bg-gray-400 text-st-black px-2.5 py-0.5 rounded-full text-xs font-bold"
  >
    {{ $t('admin.records.placement.second') }}
  </span>
  <span
    v-else-if="placement === 3"
    class="bg-amber-600 text-white px-2.5 py-0.5 rounded-full text-xs font-bold"
  >
    {{ $t('admin.records.placement.third') }}
  </span>
  <span
    v-else
    class="bg-st-surface text-st-text-dim border border-st-border px-2.5 py-0.5 rounded-full text-xs font-bold"
  >
    {{ $t('admin.records.placement.nth', { n: placement }) }}
  </span>
</template>
