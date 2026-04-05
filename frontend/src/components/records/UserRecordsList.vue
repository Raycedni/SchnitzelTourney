<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import PlacementBadge from '@/components/records/PlacementBadge.vue'
import type { TournamentRecordResponse } from '@/api/records'

const { t } = useI18n()

defineProps<{
  records: TournamentRecordResponse[]
}>()

function formatDate(dateStr: string): string {
  try {
    return new Date(dateStr).toLocaleDateString()
  } catch {
    return dateStr
  }
}
</script>

<template>
  <div v-if="records.length === 0" class="text-center text-gray-500 py-8">
    {{ $t('admin.records.noRecords') }}
  </div>
  <div v-else class="space-y-3">
    <div
      v-for="record in records"
      :key="record.id"
      class="flex items-center justify-between p-4 bg-white rounded-lg border border-gray-200 shadow-sm"
    >
      <div class="flex items-center gap-4">
        <PlacementBadge :placement="record.placement" />
        <div>
          <div class="font-medium">{{ record.tournamentName }}</div>
          <div class="text-sm text-gray-500">{{ formatDate(record.createdAt) }}</div>
        </div>
      </div>
      <div class="text-sm font-medium text-gray-700">
        W: {{ record.wins }} - L: {{ record.losses }}
      </div>
    </div>
  </div>
</template>
