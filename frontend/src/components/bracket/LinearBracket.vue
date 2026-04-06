<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import type { BracketResponse, BracketMatchResponse, TournamentResponse } from '@/api/tournaments'
import MatchNode from './MatchNode.vue'

const props = defineProps<{
  bracket: BracketResponse
  tournament: TournamentResponse
  formatType?: string
}>()

const emit = defineEmits<{
  'select-match': [match: BracketMatchResponse]
}>()

const { t } = useI18n()

const isStepladder = computed(() => props.formatType === 'STEPLADDER')

// Layout constants
const MATCH_WIDTH = 200
const MATCH_HEIGHT = 64
const VERTICAL_GAP = 32
const CONNECTOR_GAP = 16
const VIEWBOX_PADDING = 32

interface MatchWithPosition extends BracketMatchResponse {
  x: number
  y: number
}

// Sort matches by round number
const sortedMatches = computed(() => {
  const matches = [...props.bracket.matches].sort((a, b) => a.roundNumber - b.roundNumber)
  // For stepladder, reverse display order (lowest round at bottom)
  if (isStepladder.value) return matches.reverse()
  return matches
})

const matchesPositioned = computed<MatchWithPosition[]>(() => {
  const centerX = VIEWBOX_PADDING
  return sortedMatches.value.map((match, i) => ({
    ...match,
    x: centerX,
    y: VIEWBOX_PADDING + i * (MATCH_HEIGHT + VERTICAL_GAP + CONNECTOR_GAP),
  }))
})

const svgWidth = computed(() => VIEWBOX_PADDING * 2 + MATCH_WIDTH)
const svgHeight = computed(() =>
  VIEWBOX_PADDING * 2 + matchesPositioned.value.length * (MATCH_HEIGHT + VERTICAL_GAP + CONNECTOR_GAP)
)

function getMatchLabel(match: BracketMatchResponse, index: number): string {
  if (isStepladder.value) {
    // Stepladder: reversed order, label by original round
    const totalMatches = sortedMatches.value.length
    if (index === 0) return t('format.finalMatch')
    return t('admin.bracket.round', { n: match.roundNumber })
  }
  // KotH
  if (match.roundNumber === 1) return t('format.initialChallenge')
  return `${t('format.defense')} #${match.roundNumber - 1}`
}

function onMatchClick(match: MatchWithPosition) {
  emit('select-match', match)
}
</script>

<template>
  <div class="flex flex-col items-center">
    <!-- Format title -->
    <h3 class="text-lg font-bold text-st-gold mb-4">
      {{ isStepladder ? t('format.stepladder') : t('format.kingOfTheHill') }}
    </h3>

    <svg
      :viewBox="`0 0 ${svgWidth} ${svgHeight}`"
      :width="svgWidth"
      :height="svgHeight"
      class="bracket-svg max-w-full h-auto"
    >
      <!-- Vertical connector lines between consecutive matches -->
      <template v-for="(match, i) in matchesPositioned" :key="'conn-' + match.id">
        <line
          v-if="i < matchesPositioned.length - 1"
          :x1="match.x + MATCH_WIDTH / 2"
          :y1="match.y + MATCH_HEIGHT"
          :x2="match.x + MATCH_WIDTH / 2"
          :y2="matchesPositioned[i + 1]!.y"
          :stroke="match.winner ? '#FACC15' : '#444444'"
          stroke-width="1.5"
        />
      </template>

      <!-- Match labels -->
      <text
        v-for="(match, i) in matchesPositioned"
        :key="'lbl-' + match.id"
        :x="match.x + MATCH_WIDTH + 12"
        :y="match.y + MATCH_HEIGHT / 2"
        font-size="11"
        fill="#888888"
        dominant-baseline="middle"
      >
        {{ getMatchLabel(match, i) }}
      </text>

      <!-- Match nodes -->
      <MatchNode
        v-for="match in matchesPositioned"
        :key="match.id"
        :match="match"
        :x="match.x"
        :y="match.y"
        @click="onMatchClick(match)"
      />
    </svg>
  </div>
</template>
