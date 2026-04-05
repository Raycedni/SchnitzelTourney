<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import LeaderboardTable from '@/components/records/LeaderboardTable.vue'
import UserRecordsList from '@/components/records/UserRecordsList.vue'
import {
  getLeaderboard,
  getUserRecords,
  type LeaderboardEntry,
  type TournamentRecordResponse,
} from '@/api/records'

const { t } = useI18n()
const toast = useToast()

const leaderboard = ref<LeaderboardEntry[]>([])
const selectedUserId = ref<number | null>(null)
const userRecords = ref<TournamentRecordResponse[]>([])
const loading = ref(false)

const selectedUserName = computed(() => {
  if (!selectedUserId.value) return ''
  const entry = leaderboard.value.find((e) => e.userId === selectedUserId.value)
  return entry?.userName ?? ''
})

async function onSelectUser(userId: number) {
  selectedUserId.value = userId
  try {
    userRecords.value = await getUserRecords(userId)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

onMounted(async () => {
  loading.value = true
  try {
    leaderboard.value = await getLeaderboard()
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-bold text-st-text">{{ $t('admin.records.title') }}</h1>

    <!-- Leaderboard section -->
    <div>
      <h2 class="text-xl font-bold mb-3 text-st-text">{{ $t('admin.records.leaderboard') }}</h2>
      <LeaderboardTable :entries="leaderboard" @select-user="onSelectUser" />
    </div>

    <!-- User records detail (shown when user selected) -->
    <div v-if="selectedUserId">
      <h2 class="text-xl font-bold mb-3 text-st-text">{{ selectedUserName }}</h2>
      <UserRecordsList :records="userRecords" />
    </div>
  </div>
</template>
