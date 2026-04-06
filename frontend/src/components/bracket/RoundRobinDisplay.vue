<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import type { BracketResponse, BracketMatchResponse, TournamentResponse, StandingsEntry } from '@/api/tournaments'

const props = defineProps<{
  bracket: BracketResponse
  tournament: TournamentResponse
  formatType?: string
}>()

const emit = defineEmits<{
  'select-match': [match: BracketMatchResponse]
}>()

const { t } = useI18n()

type TabView = 'standings' | 'matrix'
const activeTab = ref<TabView>('standings')

const standings = computed<StandingsEntry[]>(() => props.bracket.standings ?? [])

// Group matches by round
const matchesByRound = computed(() => {
  const map = new Map<number, BracketMatchResponse[]>()
  for (const match of props.bracket.matches) {
    const round = match.roundNumber
    if (!map.has(round)) map.set(round, [])
    map.get(round)!.push(match)
  }
  return Array.from(map.entries()).sort(([a], [b]) => a - b)
})

// Build participant list for matrix
const participants = computed(() => {
  const pMap = new Map<number, { id: number; name: string; pictureUrl: string | null }>()
  for (const match of props.bracket.matches) {
    if (match.participant1) {
      pMap.set(match.participant1.id, {
        id: match.participant1.id,
        name: match.participant1.userName,
        pictureUrl: match.participant1.userPictureUrl,
      })
    }
    if (match.participant2) {
      pMap.set(match.participant2.id, {
        id: match.participant2.id,
        name: match.participant2.userName,
        pictureUrl: match.participant2.userPictureUrl,
      })
    }
  }
  return Array.from(pMap.values())
})

// Matrix cell: result of row participant vs column participant
function getMatrixCell(rowId: number, colId: number): string {
  if (rowId === colId) return '-'
  const match = props.bracket.matches.find((m) => {
    const p1 = m.participant1?.id
    const p2 = m.participant2?.id
    return (p1 === rowId && p2 === colId) || (p1 === colId && p2 === rowId)
  })
  if (!match) return ''
  if (match.isDraw) return 'D'
  if (match.winner == null) return ''
  const isP1 = match.participant1?.id === rowId
  const s1 = isP1 ? match.participant1Score : match.participant2Score
  const s2 = isP1 ? match.participant2Score : match.participant1Score
  if (s1 != null && s2 != null) return `${s1}-${s2}`
  // No scores, just show W/L
  return match.winner.id === rowId ? 'W' : 'L'
}

function matrixCellClass(rowId: number, colId: number): string {
  if (rowId === colId) return 'bg-st-surface/50'
  const match = props.bracket.matches.find((m) => {
    const p1 = m.participant1?.id
    const p2 = m.participant2?.id
    return (p1 === rowId && p2 === colId) || (p1 === colId && p2 === rowId)
  })
  if (!match || match.winner == null) return ''
  if (match.isDraw) return 'text-st-gold'
  return match.winner.id === rowId ? 'text-green-400' : 'text-red-400'
}

function onMatchClick(match: BracketMatchResponse) {
  emit('select-match', match)
}
</script>

<template>
  <div class="space-y-6">
    <!-- Tab buttons -->
    <div class="flex gap-2">
      <button
        :class="[
          'px-4 py-2 rounded-lg font-medium text-sm transition-colors',
          activeTab === 'standings'
            ? 'bg-st-gold text-st-bg'
            : 'bg-st-surface text-st-text hover:bg-st-border'
        ]"
        @click="activeTab = 'standings'"
      >
        {{ t('format.standings') }}
      </button>
      <button
        :class="[
          'px-4 py-2 rounded-lg font-medium text-sm transition-colors',
          activeTab === 'matrix'
            ? 'bg-st-gold text-st-bg'
            : 'bg-st-surface text-st-text hover:bg-st-border'
        ]"
        @click="activeTab = 'matrix'"
      >
        {{ t('format.matchMatrix') }}
      </button>
    </div>

    <!-- Standings Table -->
    <div v-if="activeTab === 'standings'" class="overflow-x-auto">
      <table class="w-full border-collapse text-sm">
        <thead>
          <tr class="border-b border-st-border">
            <th class="text-left p-3 text-st-text-dim font-medium">#</th>
            <th class="text-left p-3 text-st-text-dim font-medium">{{ t('format.player') }}</th>
            <th class="text-center p-3 text-st-text-dim font-medium">W</th>
            <th class="text-center p-3 text-st-text-dim font-medium">L</th>
            <th class="text-center p-3 text-st-text-dim font-medium">D</th>
            <th class="text-center p-3 text-st-text-dim font-medium">{{ t('format.points') }}</th>
            <th class="text-center p-3 text-st-text-dim font-medium">+/-</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="entry in standings"
            :key="entry.participantId"
            class="border-b border-st-border/50 hover:bg-st-surface/50"
          >
            <td class="p-3 text-st-text font-bold">{{ entry.rank }}</td>
            <td class="p-3">
              <div class="flex items-center gap-2">
                <img
                  :src="entry.userPictureUrl || '/default-avatar.svg'"
                  :alt="entry.userName"
                  class="w-8 h-8 rounded-full object-cover"
                />
                <span class="text-st-text font-medium">{{ entry.userName }}</span>
              </div>
            </td>
            <td class="text-center p-3 text-green-400 font-medium">{{ entry.wins }}</td>
            <td class="text-center p-3 text-red-400 font-medium">{{ entry.losses }}</td>
            <td class="text-center p-3 text-st-gold font-medium">{{ entry.draws }}</td>
            <td class="text-center p-3 text-st-text font-bold">{{ entry.points }}</td>
            <td class="text-center p-3 text-st-text-dim">
              <span :class="entry.scoreDifferential > 0 ? 'text-green-400' : entry.scoreDifferential < 0 ? 'text-red-400' : ''">
                {{ entry.scoreDifferential > 0 ? '+' : '' }}{{ entry.scoreDifferential }}
              </span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Match Matrix -->
    <div v-if="activeTab === 'matrix'" class="overflow-x-auto">
      <table class="border-collapse text-sm">
        <thead>
          <tr>
            <th class="p-2 text-st-text-dim"></th>
            <th
              v-for="p in participants"
              :key="'h-' + p.id"
              class="p-2 text-center text-st-text-dim font-medium text-xs whitespace-nowrap"
            >
              {{ p.name }}
            </th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in participants" :key="'r-' + row.id">
            <td class="p-2 text-st-text font-medium text-xs whitespace-nowrap">{{ row.name }}</td>
            <td
              v-for="col in participants"
              :key="'c-' + col.id"
              :class="[
                'p-2 text-center text-xs font-medium border border-st-border/30 min-w-[40px]',
                matrixCellClass(row.id, col.id)
              ]"
            >
              {{ getMatrixCell(row.id, col.id) }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Match List by Round -->
    <div class="space-y-4">
      <h3 class="text-lg font-bold text-st-text">{{ t('format.matchList') }}</h3>
      <div v-for="[round, matches] in matchesByRound" :key="round" class="space-y-2">
        <h4 class="text-sm font-semibold text-st-gold">
          {{ t('admin.bracket.round', { n: round }) }}
        </h4>
        <div
          v-for="match in matches"
          :key="match.id"
          class="flex items-center gap-3 p-3 bg-st-surface rounded-lg border border-st-border cursor-pointer hover:border-st-gold/50 transition-colors"
          @click="onMatchClick(match)"
        >
          <!-- Participant 1 -->
          <div class="flex items-center gap-2 flex-1">
            <img
              v-if="match.participant1"
              :src="match.participant1.userPictureUrl || '/default-avatar.svg'"
              class="w-6 h-6 rounded-full object-cover"
            />
            <span
              :class="[
                'text-sm font-medium',
                match.winner && match.participant1 && match.winner.id === match.participant1.id
                  ? 'text-st-gold'
                  : 'text-st-text'
              ]"
            >
              {{ match.participant1?.userName ?? '—' }}
            </span>
          </div>

          <!-- Score -->
          <div class="text-sm font-bold text-st-text-dim whitespace-nowrap">
            <template v-if="match.participant1Score != null && match.participant2Score != null">
              {{ match.participant1Score }} - {{ match.participant2Score }}
            </template>
            <template v-else-if="match.isDraw">
              {{ t('admin.bracket.draw') }}
            </template>
            <template v-else>
              vs
            </template>
          </div>

          <!-- Participant 2 -->
          <div class="flex items-center gap-2 flex-1 justify-end">
            <span
              :class="[
                'text-sm font-medium',
                match.winner && match.participant2 && match.winner.id === match.participant2.id
                  ? 'text-st-gold'
                  : 'text-st-text'
              ]"
            >
              {{ match.participant2?.userName ?? '—' }}
            </span>
            <img
              v-if="match.participant2"
              :src="match.participant2.userPictureUrl || '/default-avatar.svg'"
              class="w-6 h-6 rounded-full object-cover"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
