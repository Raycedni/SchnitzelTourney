<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import { useConfirm } from 'primevue/useconfirm'
import Button from 'primevue/button'
import ConfirmDialog from 'primevue/confirmdialog'
import BracketSvg from '@/components/bracket/BracketSvg.vue'
import DoubleElimBracket from '@/components/bracket/DoubleElimBracket.vue'
import ConsolationBracket from '@/components/bracket/ConsolationBracket.vue'
import RoundRobinDisplay from '@/components/bracket/RoundRobinDisplay.vue'
import LinearBracket from '@/components/bracket/LinearBracket.vue'
import MatchDetailPanel from '@/components/bracket/MatchDetailPanel.vue'
import {
  getTournament,
  getBracket,
  deleteBracket,
  completeTournament,
  type TournamentResponse,
  type BracketResponse,
  type BracketMatchResponse,
} from '@/api/tournaments'

const route = useRoute()
const router = useRouter()
const { t } = useI18n()
const toast = useToast()
const confirm = useConfirm()

const tournamentId = computed(() => Number(route.params.id))

const tournament = ref<TournamentResponse | null>(null)
const bracket = ref<BracketResponse | null>(null)
const selectedMatch = ref<BracketMatchResponse | null>(null)
const matchPanelVisible = ref(false)
const showCelebration = ref(false)
const winnerName = ref('')
const loading = ref(true)

const bracketComponent = computed(() => {
  switch (bracket.value?.format) {
    case 'DOUBLE_ELIMINATION': return DoubleElimBracket
    case 'CONSOLATION': return ConsolationBracket
    case 'ROUND_ROBIN': return RoundRobinDisplay
    case 'KING_OF_THE_HILL':
    case 'STEPLADDER': return LinearBracket
    default: return BracketSvg
  }
})

const allMatchesResolved = computed(() => {
  if (!bracket.value) return false
  return bracket.value.matches
    .filter((m) => !m.isBye && m.participant1 && m.participant2)
    .every((m) => m.winner != null)
})

const showCompleteButton = computed(() =>
  tournament.value?.status === 'ACTIVE' &&
  tournament.value?.completionMode === 'MANUAL' &&
  allMatchesResolved.value
)

function openMatchDetail(match: BracketMatchResponse) {
  if (match.participant1 && match.participant2 && !match.isBye && (!match.winner || match.isDraw)) {
    selectedMatch.value = match
    matchPanelVisible.value = true
  }
}

async function onResultRecorded(updatedMatch: BracketMatchResponse) {
  if (!bracket.value || !tournament.value) return

  // Update the match in bracket data
  const idx = bracket.value.matches.findIndex((m) => m.id === updatedMatch.id)
  if (idx !== -1) {
    bracket.value.matches[idx] = updatedMatch
  }

  // Re-fetch bracket to get updated advancement state
  try {
    bracket.value = await getBracket(tournamentId.value)
  } catch (e) {
    // Ignore -- we already have the local update
  }

  // Check if final match was resolved and auto-complete is enabled
  if (updatedMatch.nextMatchId == null && updatedMatch.winner) {
    try {
      const refreshedTournament = await getTournament(tournamentId.value)
      tournament.value = refreshedTournament
      if (refreshedTournament.status === 'COMPLETE') {
        winnerName.value = updatedMatch.winner.userName
        showCelebration.value = true
      }
    } catch (e) {
      // Ignore
    }
  }
}

function confirmDeleteBracket() {
  confirm.require({
    message: t('admin.bracket.deleteConfirm'),
    header: t('admin.bracket.deleteBracket'),
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await deleteBracket(tournamentId.value)
        toast.add({ severity: 'success', summary: t('common.deleted'), life: 2000 })
        router.push(`/admin/tournaments/${tournamentId.value}/edit`)
      } catch (e) {
        toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
      }
    },
  })
}

function confirmComplete() {
  confirm.require({
    message: t('admin.bracket.completeConfirm'),
    header: t('admin.bracket.completeTournament'),
    accept: async () => {
      try {
        await completeTournament(tournamentId.value)
        toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
        tournament.value = await getTournament(tournamentId.value)
      } catch (e) {
        toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
      }
    },
  })
}

function goToRecords() {
  router.push('/admin/records')
}

onMounted(async () => {
  try {
    const [t, b] = await Promise.all([
      getTournament(tournamentId.value),
      getBracket(tournamentId.value),
    ])
    tournament.value = t
    bracket.value = b
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="p-4">
    <div v-if="loading" class="flex justify-center py-12">
      <i class="pi pi-spinner pi-spin text-2xl text-st-gold"></i>
    </div>

    <template v-if="!loading && tournament && bracket">
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <Button
            icon="pi pi-arrow-left"
            severity="secondary"
            text
            rounded
            @click="router.push(`/admin/tournaments/${tournamentId}/edit`)"
          />
          <h1 class="text-2xl font-bold text-st-text">{{ tournament.name }} <span class="text-st-text-muted">-</span> <span class="st-gradient-text">{{ $t('admin.bracket.title') }}</span></h1>
        </div>
        <div class="flex gap-2">
          <Button
            v-if="tournament.status === 'ACTIVE'"
            :label="$t('admin.bracket.deleteBracket')"
            severity="danger"
            outlined
            @click="confirmDeleteBracket"
          />
          <Button
            v-if="showCompleteButton"
            :label="$t('admin.bracket.completeTournament')"
            severity="primary"
            @click="confirmComplete"
          />
        </div>
      </div>

      <!-- Bracket SVG viewport: scrollable + pinch zoom per D-04 -->
      <div
        class="overflow-auto border border-st-border rounded-lg bg-st-card"
        style="touch-action: pan-x pan-y pinch-zoom;"
      >
        <component
          :is="bracketComponent"
          :bracket="bracket"
          :tournament="tournament"
          :format-type="bracket?.format"
          @select-match="openMatchDetail"
        />
      </div>

      <!-- Match detail panel -->
      <MatchDetailPanel
        v-model:visible="matchPanelVisible"
        :match="selectedMatch"
        :tournament-id="tournament.id"
        :format="bracket?.format"
        @result-recorded="onResultRecorded"
      />

      <!-- Celebration overlay for auto-complete (D-12) -->
      <div
        v-if="showCelebration"
        class="fixed inset-0 bg-black/80 backdrop-blur-sm flex items-center justify-center z-50"
      >
        <div class="bg-st-card border border-st-gold/50 rounded-2xl p-8 max-w-md text-center shadow-2xl">
          <h2 class="text-2xl font-bold mb-2 text-st-gold">{{ $t('admin.bracket.winner') }}</h2>
          <p class="text-3xl font-bold mb-4 st-gradient-text">{{ winnerName }}</p>
          <div class="flex gap-3 justify-center">
            <Button :label="$t('admin.bracket.viewRecords')" @click="goToRecords" />
            <Button
              :label="$t('admin.bracket.backToTournament')"
              severity="secondary"
              @click="showCelebration = false"
            />
          </div>
        </div>
      </div>

      <!-- ConfirmDialog for delete/complete -->
      <ConfirmDialog />
    </template>
  </div>
</template>
