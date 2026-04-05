<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import type { BracketMatchResponse } from '@/api/tournaments'

const props = defineProps<{
  match: BracketMatchResponse
  x: number
  y: number
}>()

const emit = defineEmits<{
  click: []
}>()

const { t } = useI18n()

const MATCH_WIDTH = 200
const MATCH_HEIGHT = 64

const isClickable = computed(() =>
  props.match.participant1 && props.match.participant2 && !props.match.winner && !props.match.isBye
)

const strokeColor = computed(() => {
  if (props.match.winner) return '#FACC15'
  return '#444444'
})

const clipId1 = computed(() => `avatar-clip-${props.match.id}-1`)
const clipId2 = computed(() => `avatar-clip-${props.match.id}-2`)

function isLoser(participantSlot: 1 | 2) {
  if (!props.match.winner) return false
  const participant = participantSlot === 1 ? props.match.participant1 : props.match.participant2
  if (!participant) return false
  return participant.id !== props.match.winner.id
}

function onClick() {
  if (isClickable.value) {
    emit('click')
  }
}
</script>

<template>
  <g
    :transform="`translate(${x}, ${y})`"
    :style="{ cursor: isClickable ? 'pointer' : 'default' }"
    @click="onClick"
  >
    <!-- Match card background -->
    <rect
      :width="MATCH_WIDTH"
      :height="MATCH_HEIGHT"
      rx="6"
      ry="6"
      fill="#1C1C1C"
      :stroke="strokeColor"
      stroke-width="1.5"
      :style="{ transition: 'stroke 200ms ease-in-out' }"
    />

    <!-- Participant 1 slot -->
    <g v-if="match.participant1" :style="{ opacity: isLoser(1) ? 0.4 : 1, transition: 'opacity 200ms ease-out' }">
      <defs>
        <clipPath :id="clipId1">
          <circle cx="18" cy="16" r="10" />
        </clipPath>
      </defs>
      <image
        v-if="match.participant1.userPictureUrl"
        :href="match.participant1.userPictureUrl"
        x="8" y="6" width="20" height="20"
        :clip-path="`url(#${clipId1})`"
        preserveAspectRatio="xMidYMid slice"
      />
      <circle v-else cx="18" cy="16" r="10" fill="#333333" />
      <text x="32" y="20" font-size="12" fill="#F5F5F5" dominant-baseline="middle">
        {{ match.participant1.userName }}
      </text>
      <text
        v-if="match.participant1Score != null"
        :x="MATCH_WIDTH - 8" y="20"
        font-size="12" font-weight="bold" fill="#F5F5F5"
        text-anchor="end" dominant-baseline="middle"
      >
        {{ match.participant1Score }}
      </text>
    </g>

    <!-- BYE text for participant 1 slot -->
    <text
      v-if="!match.participant1 && match.isBye"
      x="32" y="20"
      font-size="12" font-style="italic" fill="#737373" dominant-baseline="middle"
    >
      {{ t('admin.bracket.bye') }}
    </text>

    <!-- Divider line -->
    <line x1="0" y1="32" :x2="MATCH_WIDTH" y2="32" stroke="#333333" stroke-width="1" />

    <!-- Participant 2 slot -->
    <g v-if="match.participant2" :style="{ opacity: isLoser(2) ? 0.4 : 1, transition: 'opacity 200ms ease-out' }">
      <defs>
        <clipPath :id="clipId2">
          <circle cx="18" cy="48" r="10" />
        </clipPath>
      </defs>
      <image
        v-if="match.participant2.userPictureUrl"
        :href="match.participant2.userPictureUrl"
        x="8" y="38" width="20" height="20"
        :clip-path="`url(#${clipId2})`"
        preserveAspectRatio="xMidYMid slice"
      />
      <circle v-else cx="18" cy="48" r="10" fill="#333333" />
      <text x="32" y="48" font-size="12" fill="#F5F5F5" dominant-baseline="middle">
        {{ match.participant2.userName }}
      </text>
      <text
        v-if="match.participant2Score != null"
        :x="MATCH_WIDTH - 8" y="48"
        font-size="12" font-weight="bold" fill="#F5F5F5"
        text-anchor="end" dominant-baseline="middle"
      >
        {{ match.participant2Score }}
      </text>
    </g>

    <!-- BYE text for participant 2 slot -->
    <text
      v-if="!match.participant2 && match.isBye"
      x="32" y="48"
      font-size="12" font-style="italic" fill="#737373" dominant-baseline="middle"
    >
      {{ t('admin.bracket.bye') }}
    </text>
  </g>
</template>
