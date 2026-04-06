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

// Layout constants (matching BracketSvg)
const MATCH_WIDTH = 200
const MATCH_HEIGHT = 64
const HORIZONTAL_GAP = 40
const ROUND_WIDTH = MATCH_WIDTH + HORIZONTAL_GAP
const BASE_VERTICAL_GAP = 16
const VIEWBOX_PADDING = 32
const ROUND_LABEL_OFFSET = 24
const CONSOLATION_GAP = 48

// Filter matches by bracket side
const mainMatches = computed(() =>
  props.bracket.matches.filter((m) => m.bracketSide === 'MAIN' || m.bracketSide === 'WINNERS')
)

const consolationMatches = computed(() =>
  props.bracket.matches.filter((m) => m.bracketSide === 'CONSOLATION')
)

interface MatchWithPosition extends BracketMatchResponse {
  x: number
  y: number
}

const totalMainRounds = computed(() => {
  if (mainMatches.value.length === 0) return 0
  return Math.max(...mainMatches.value.map((m) => m.roundNumber))
})

const round1MainCount = computed(() =>
  mainMatches.value.filter((m) => m.roundNumber === 1).length
)

const mainHeight = computed(() =>
  ROUND_LABEL_OFFSET + Math.max(round1MainCount.value, 1) * (MATCH_HEIGHT + BASE_VERTICAL_GAP)
)

function layoutBracket(matches: BracketMatchResponse[], yOffset: number): MatchWithPosition[] {
  return matches.map((match) => {
    const verticalGap = BASE_VERTICAL_GAP * Math.pow(2, match.roundNumber - 1)
    const matchBlockHeight = MATCH_HEIGHT + verticalGap
    const roundOffset = (Math.pow(2, match.roundNumber - 1) - 1) * (MATCH_HEIGHT + BASE_VERTICAL_GAP) / 2
    const x = VIEWBOX_PADDING + (match.roundNumber - 1) * ROUND_WIDTH
    const y = yOffset + ROUND_LABEL_OFFSET + match.matchPosition * matchBlockHeight + roundOffset
    return { ...match, x, y }
  })
}

const mainPositioned = computed(() => layoutBracket(mainMatches.value, VIEWBOX_PADDING))

const consolationYOffset = computed(() =>
  VIEWBOX_PADDING + mainHeight.value + CONSOLATION_GAP
)

const consolationPositioned = computed<MatchWithPosition[]>(() => {
  if (consolationMatches.value.length === 0) return []
  // Place consolation match(es) centered below the main bracket, aligned with semi-final round
  const semiRound = totalMainRounds.value >= 2 ? totalMainRounds.value - 1 : 1
  return consolationMatches.value.map((match, i) => ({
    ...match,
    x: VIEWBOX_PADDING + (semiRound - 1) * ROUND_WIDTH,
    y: consolationYOffset.value + i * (MATCH_HEIGHT + BASE_VERTICAL_GAP),
  }))
})

const allPositioned = computed(() => [
  ...mainPositioned.value,
  ...consolationPositioned.value,
])

const matchById = computed(() => {
  const map = new Map<number, MatchWithPosition>()
  allPositioned.value.forEach((m) => map.set(m.id, m))
  return map
})

const svgWidth = computed(() =>
  VIEWBOX_PADDING * 2 + (totalMainRounds.value + 1) * ROUND_WIDTH
)

const svgHeight = computed(() => {
  const consolationBottom = consolationPositioned.value.length > 0
    ? Math.max(...consolationPositioned.value.map((m) => m.y + MATCH_HEIGHT))
    : consolationYOffset.value
  return consolationBottom + VIEWBOX_PADDING
})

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
  return match.winner ? '#FACC15' : '#444444'
}

function onMatchClick(match: MatchWithPosition) {
  emit('select-match', match)
}

function getRoundLabel(roundNumber: number): string {
  const total = totalMainRounds.value
  if (roundNumber === total) return t('admin.bracket.final')
  if (roundNumber === total - 1 && total >= 2) return t('admin.bracket.semifinals')
  if (roundNumber === total - 2 && total >= 3) return t('admin.bracket.quarterfinals')
  return t('admin.bracket.round', { n: roundNumber })
}
</script>

<template>
  <svg
    :viewBox="`0 0 ${svgWidth} ${svgHeight}`"
    :width="svgWidth"
    :height="svgHeight"
    class="bracket-svg max-w-full h-auto"
  >
    <!-- Main bracket round labels -->
    <text
      v-for="r in totalMainRounds"
      :key="'label-' + r"
      :x="VIEWBOX_PADDING + (r - 1) * ROUND_WIDTH + MATCH_WIDTH / 2"
      :y="VIEWBOX_PADDING"
      text-anchor="middle"
      font-size="14"
      font-weight="bold"
      fill="#FACC15"
    >
      {{ getRoundLabel(r) }}
    </text>

    <!-- Main bracket connector lines -->
    <template v-for="match in mainPositioned" :key="'conn-' + match.id">
      <path
        v-if="match.nextMatchId"
        :d="connectorPath(match)"
        fill="none"
        :stroke="connectorColor(match)"
        stroke-width="1.5"
      />
    </template>

    <!-- Main bracket match nodes -->
    <MatchNode
      v-for="match in mainPositioned"
      :key="match.id"
      :match="match"
      :x="match.x"
      :y="match.y"
      @click="onMatchClick(match)"
    />

    <!-- Consolation match label -->
    <text
      v-if="consolationPositioned.length > 0"
      :x="consolationPositioned[0]!.x + MATCH_WIDTH / 2"
      :y="consolationPositioned[0]!.y - 8"
      text-anchor="middle"
      font-size="14"
      font-weight="bold"
      fill="#F97316"
    >
      {{ t('format.consolationMatch') }}
    </text>

    <!-- Consolation match nodes -->
    <MatchNode
      v-for="match in consolationPositioned"
      :key="'c-' + match.id"
      :match="match"
      :x="match.x"
      :y="match.y"
      @click="onMatchClick(match)"
    />
  </svg>
</template>
