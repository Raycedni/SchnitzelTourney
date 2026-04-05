<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import type { BracketResponse, BracketMatchResponse, TournamentResponse } from '@/api/tournaments'
import MatchNode from './MatchNode.vue'

const props = defineProps<{
  bracket: BracketResponse
  tournament: TournamentResponse
}>()

const emit = defineEmits<{
  'select-match': [match: BracketMatchResponse]
}>()

const { t } = useI18n()

// Layout constants per UI-SPEC SVG Layout Specification
const MATCH_WIDTH = 200
const MATCH_HEIGHT = 64
const HORIZONTAL_GAP = 40
const ROUND_WIDTH = MATCH_WIDTH + HORIZONTAL_GAP // 240
const BASE_VERTICAL_GAP = 16
const VIEWBOX_PADDING = 32
const ROUND_LABEL_OFFSET = 24

interface MatchWithPosition extends BracketMatchResponse {
  x: number
  y: number
}

function calculateMatchPosition(roundNumber: number, matchPosition: number): { x: number; y: number } {
  const verticalGap = BASE_VERTICAL_GAP * Math.pow(2, roundNumber - 1)
  const matchBlockHeight = MATCH_HEIGHT + verticalGap
  const roundOffset = (Math.pow(2, roundNumber - 1) - 1) * (MATCH_HEIGHT + BASE_VERTICAL_GAP) / 2
  const x = VIEWBOX_PADDING + (roundNumber - 1) * ROUND_WIDTH
  const y = VIEWBOX_PADDING + ROUND_LABEL_OFFSET + matchPosition * matchBlockHeight + roundOffset
  return { x, y }
}

const matchesWithPositions = computed<MatchWithPosition[]>(() => {
  return props.bracket.matches.map((match) => {
    const pos = calculateMatchPosition(match.roundNumber, match.matchPosition)
    return { ...match, x: pos.x, y: pos.y }
  })
})

const matchById = computed(() => {
  const map = new Map<number, MatchWithPosition>()
  matchesWithPositions.value.forEach((m) => map.set(m.id, m))
  return map
})

const totalRounds = computed(() => props.bracket.totalRounds)

const round1Matches = computed(() =>
  props.bracket.matches.filter((m) => m.roundNumber === 1).length
)

const svgWidth = computed(() =>
  VIEWBOX_PADDING * 2 + totalRounds.value * ROUND_WIDTH
)

const svgHeight = computed(() =>
  VIEWBOX_PADDING * 2 + ROUND_LABEL_OFFSET + round1Matches.value * (MATCH_HEIGHT + BASE_VERTICAL_GAP)
)

function getRoundLabel(roundNumber: number): string {
  const total = totalRounds.value
  if (roundNumber === total) return t('admin.bracket.final')
  if (roundNumber === total - 1 && total >= 2) return t('admin.bracket.semifinals')
  if (roundNumber === total - 2 && total >= 3) return t('admin.bracket.quarterfinals')
  return t('admin.bracket.round', { n: roundNumber })
}

function connectorPath(match: MatchWithPosition): string {
  if (!match.nextMatchId) return ''
  const next = matchById.value.get(match.nextMatchId)
  if (!next) return ''

  const startX = match.x + MATCH_WIDTH
  const startY = match.y + MATCH_HEIGHT / 2
  const endX = next.x
  const endY = next.y + MATCH_HEIGHT / 2
  const midX = match.x + MATCH_WIDTH + HORIZONTAL_GAP / 2

  return `M ${startX} ${startY} H ${midX} V ${endY} H ${endX}`
}

function connectorColor(match: MatchWithPosition): string {
  if (match.winner) return '#22C55E'
  return '#9CA3AF'
}

function onMatchClick(match: MatchWithPosition) {
  emit('select-match', match)
}
</script>

<template>
  <svg
    :viewBox="`0 0 ${svgWidth} ${svgHeight}`"
    :width="svgWidth"
    :height="svgHeight"
    class="bracket-svg"
  >
    <!-- Round labels -->
    <text
      v-for="r in totalRounds"
      :key="'label-' + r"
      :x="VIEWBOX_PADDING + (r - 1) * ROUND_WIDTH + MATCH_WIDTH / 2"
      :y="VIEWBOX_PADDING"
      text-anchor="middle"
      font-size="14"
      font-weight="bold"
      fill="#4B5563"
    >
      {{ getRoundLabel(r) }}
    </text>

    <!-- Connector lines from each match to its next match -->
    <template v-for="match in matchesWithPositions" :key="'conn-' + match.id">
      <path
        v-if="match.nextMatchId"
        :d="connectorPath(match)"
        fill="none"
        :stroke="connectorColor(match)"
        stroke-width="1.5"
        :style="{ transition: 'stroke 300ms ease-in-out' }"
      />
    </template>

    <!-- Match nodes -->
    <MatchNode
      v-for="match in matchesWithPositions"
      :key="match.id"
      :match="match"
      :x="match.x"
      :y="match.y"
      @click="onMatchClick(match)"
    />
  </svg>
</template>
