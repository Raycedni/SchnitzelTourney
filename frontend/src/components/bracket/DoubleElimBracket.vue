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
const SECTION_GAP = 60

// Filter matches by bracket side
const winnersMatches = computed(() =>
  props.bracket.matches.filter((m) => m.bracketSide === 'WINNERS')
)

const losersMatches = computed(() =>
  props.bracket.matches.filter((m) => m.bracketSide === 'LOSERS')
)

const grandFinalMatches = computed(() =>
  props.bracket.matches.filter((m) => m.bracketSide === 'GRAND_FINAL')
)

// Compute rounds per bracket
const winnersRounds = computed(() => {
  if (winnersMatches.value.length === 0) return 0
  return Math.max(...winnersMatches.value.map((m) => m.roundNumber))
})

const losersRounds = computed(() => {
  if (losersMatches.value.length === 0) return 0
  return Math.max(...losersMatches.value.map((m) => m.roundNumber))
})

// Position calculation for a bracket section
interface MatchWithPosition extends BracketMatchResponse {
  x: number
  y: number
}

function layoutMatches(matches: BracketMatchResponse[], yOffset: number): MatchWithPosition[] {
  if (matches.length === 0) return []
  const maxRound = Math.max(...matches.map((m) => m.roundNumber))
  return matches.map((match) => {
    const roundMatches = matches.filter((m) => m.roundNumber === match.roundNumber)
    const verticalGap = BASE_VERTICAL_GAP * Math.pow(2, match.roundNumber - 1)
    const matchBlockHeight = MATCH_HEIGHT + verticalGap
    const roundOffset = (Math.pow(2, match.roundNumber - 1) - 1) * (MATCH_HEIGHT + BASE_VERTICAL_GAP) / 2
    const x = VIEWBOX_PADDING + (match.roundNumber - 1) * ROUND_WIDTH
    const y = yOffset + ROUND_LABEL_OFFSET + match.matchPosition * matchBlockHeight + roundOffset
    return { ...match, x, y }
  })
}

const round1WinnersCount = computed(() =>
  winnersMatches.value.filter((m) => m.roundNumber === 1).length
)

const winnersHeight = computed(() =>
  ROUND_LABEL_OFFSET + Math.max(round1WinnersCount.value, 1) * (MATCH_HEIGHT + BASE_VERTICAL_GAP)
)

const losersYOffset = computed(() =>
  VIEWBOX_PADDING + winnersHeight.value + SECTION_GAP
)

const round1LosersCount = computed(() => {
  if (losersMatches.value.length === 0) return 0
  const minRound = Math.min(...losersMatches.value.map((m) => m.roundNumber))
  return losersMatches.value.filter((m) => m.roundNumber === minRound).length
})

const losersHeight = computed(() =>
  ROUND_LABEL_OFFSET + Math.max(round1LosersCount.value, 1) * (MATCH_HEIGHT + BASE_VERTICAL_GAP)
)

const winnersPositioned = computed(() => layoutMatches(winnersMatches.value, VIEWBOX_PADDING))
const losersPositioned = computed(() => layoutMatches(losersMatches.value, losersYOffset.value))

const grandFinalPositioned = computed<MatchWithPosition[]>(() => {
  const maxRounds = Math.max(winnersRounds.value, losersRounds.value)
  const x = VIEWBOX_PADDING + maxRounds * ROUND_WIDTH
  const midY = (VIEWBOX_PADDING + winnersHeight.value / 2 + losersYOffset.value + losersHeight.value / 2) / 2
  return grandFinalMatches.value.map((match, i) => ({
    ...match,
    x,
    y: midY - MATCH_HEIGHT / 2 + i * (MATCH_HEIGHT + BASE_VERTICAL_GAP),
  }))
})

const allPositioned = computed(() => [
  ...winnersPositioned.value,
  ...losersPositioned.value,
  ...grandFinalPositioned.value,
])

const matchById = computed(() => {
  const map = new Map<number, MatchWithPosition>()
  allPositioned.value.forEach((m) => map.set(m.id, m))
  return map
})

// SVG dimensions
const totalColumns = computed(() => {
  const maxRounds = Math.max(winnersRounds.value, losersRounds.value)
  return maxRounds + (grandFinalMatches.value.length > 0 ? 1 : 0)
})

const svgWidth = computed(() =>
  VIEWBOX_PADDING * 2 + (totalColumns.value + 1) * ROUND_WIDTH
)

const svgHeight = computed(() =>
  losersYOffset.value + losersHeight.value + VIEWBOX_PADDING
)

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

function loserConnectorPath(match: MatchWithPosition): string {
  if (!match.loserNextMatchId) return ''
  const next = matchById.value.get(match.loserNextMatchId)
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
</script>

<template>
  <svg
    :viewBox="`0 0 ${svgWidth} ${svgHeight}`"
    :width="svgWidth"
    :height="svgHeight"
    class="bracket-svg max-w-full h-auto"
  >
    <!-- Winners bracket label -->
    <text
      :x="VIEWBOX_PADDING"
      :y="VIEWBOX_PADDING - 4"
      font-size="16"
      font-weight="bold"
      fill="#FACC15"
    >
      {{ t('format.winnersBracket') }}
    </text>

    <!-- Winners connector lines -->
    <template v-for="match in winnersPositioned" :key="'wconn-' + match.id">
      <path
        v-if="match.nextMatchId"
        :d="connectorPath(match)"
        fill="none"
        :stroke="connectorColor(match)"
        stroke-width="1.5"
      />
      <path
        v-if="match.loserNextMatchId"
        :d="loserConnectorPath(match)"
        fill="none"
        stroke="#666666"
        stroke-width="1"
        stroke-dasharray="4 3"
      />
    </template>

    <!-- Winners match nodes -->
    <MatchNode
      v-for="match in winnersPositioned"
      :key="'w-' + match.id"
      :match="match"
      :x="match.x"
      :y="match.y"
      @click="onMatchClick(match)"
    />

    <!-- Losers bracket label -->
    <text
      :x="VIEWBOX_PADDING"
      :y="losersYOffset - 4"
      font-size="16"
      font-weight="bold"
      fill="#EF4444"
    >
      {{ t('format.losersBracket') }}
    </text>

    <!-- Losers connector lines -->
    <template v-for="match in losersPositioned" :key="'lconn-' + match.id">
      <path
        v-if="match.nextMatchId"
        :d="connectorPath(match)"
        fill="none"
        :stroke="connectorColor(match)"
        stroke-width="1.5"
      />
    </template>

    <!-- Losers match nodes -->
    <MatchNode
      v-for="match in losersPositioned"
      :key="'l-' + match.id"
      :match="match"
      :x="match.x"
      :y="match.y"
      @click="onMatchClick(match)"
    />

    <!-- Grand Final label -->
    <text
      v-if="grandFinalPositioned.length > 0"
      :x="grandFinalPositioned[0]!.x + MATCH_WIDTH / 2"
      :y="grandFinalPositioned[0]!.y - 8"
      text-anchor="middle"
      font-size="16"
      font-weight="bold"
      fill="#FACC15"
    >
      {{ t('format.grandFinal') }}
    </text>

    <!-- Grand Final connector lines -->
    <template v-for="match in grandFinalPositioned" :key="'gconn-' + match.id">
      <path
        v-if="match.nextMatchId"
        :d="connectorPath(match)"
        fill="none"
        :stroke="connectorColor(match)"
        stroke-width="1.5"
      />
    </template>

    <!-- Grand Final match nodes -->
    <MatchNode
      v-for="match in grandFinalPositioned"
      :key="'g-' + match.id"
      :match="match"
      :x="match.x"
      :y="match.y"
      @click="onMatchClick(match)"
    />
  </svg>
</template>
