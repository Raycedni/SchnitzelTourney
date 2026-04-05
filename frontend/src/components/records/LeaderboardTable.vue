<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import type { LeaderboardEntry } from '@/api/records'

const { t } = useI18n()

defineProps<{
  entries: LeaderboardEntry[]
}>()

const emit = defineEmits<{
  'select-user': [userId: number]
}>()

function formatWinRate(rate: number | null): string {
  if (rate == null || isNaN(rate)) return '-'
  return `${Math.round(rate)}%`
}
</script>

<template>
  <DataTable
    :value="entries"
    sortField="totalWins"
    :sortOrder="-1"
    stripedRows
    class="w-full"
  >
    <Column :header="'#'" style="width: 60px">
      <template #body="{ index }">
        <span class="text-2xl font-bold text-st-gold">{{ index + 1 }}</span>
      </template>
    </Column>
    <Column :header="$t('admin.records.user')">
      <template #body="{ data }">
        <div
          class="flex items-center gap-2 cursor-pointer hover:underline"
          @click="emit('select-user', data.userId)"
        >
          <img
            v-if="data.userPictureUrl"
            :src="data.userPictureUrl"
            :alt="data.userName"
            class="w-8 h-8 rounded-full object-cover"
          />
          <div v-else class="w-8 h-8 rounded-full bg-st-surface flex items-center justify-center text-st-text-dim text-xs">
            --
          </div>
          <span class="font-medium text-st-text">{{ data.userName }}</span>
        </div>
      </template>
    </Column>
    <Column
      field="tournamentsPlayed"
      :header="$t('admin.records.tournamentsPlayed')"
      sortable
    />
    <Column
      field="totalWins"
      :header="$t('admin.records.wins')"
      sortable
    />
    <Column
      field="totalLosses"
      :header="$t('admin.records.losses')"
      sortable
    />
    <Column
      field="winRate"
      :header="$t('admin.records.winRate')"
      sortable
    >
      <template #body="{ data }">
        {{ formatWinRate(data.winRate) }}
      </template>
    </Column>
  </DataTable>
</template>
