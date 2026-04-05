<script setup lang="ts">
import { ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import Dialog from 'primevue/dialog'
import Button from 'primevue/button'
import InputNumber from 'primevue/inputnumber'
import { recordMatchResult, type BracketMatchResponse } from '@/api/tournaments'

const props = defineProps<{
  visible: boolean
  match: BracketMatchResponse | null
  tournamentId: number
}>()

const emit = defineEmits<{
  'update:visible': [value: boolean]
  'result-recorded': [match: BracketMatchResponse]
}>()

const { t } = useI18n()
const toast = useToast()

const participant1Score = ref<number | null>(null)
const participant2Score = ref<number | null>(null)
const submitting = ref(false)

watch(() => props.visible, (val) => {
  if (val) {
    participant1Score.value = props.match?.participant1Score ?? null
    participant2Score.value = props.match?.participant2Score ?? null
  }
})

function closeDialog() {
  emit('update:visible', false)
}

async function selectWinner(winnerId: number) {
  if (!props.match) return
  submitting.value = true
  try {
    const data: { winnerId: number; participant1Score?: number; participant2Score?: number } = { winnerId }
    if (participant1Score.value != null) data.participant1Score = participant1Score.value
    if (participant2Score.value != null) data.participant2Score = participant2Score.value

    const updated = await recordMatchResult(props.tournamentId, props.match.id, data)
    toast.add({ severity: 'success', summary: t('admin.bracket.matchRecorded'), life: 2000 })
    emit('result-recorded', updated)
    closeDialog()
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: t('admin.bracket.matchError'), life: 3000 })
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <Dialog
    :visible="visible"
    @update:visible="emit('update:visible', $event)"
    modal
    :header="t('admin.bracket.matchDetail')"
    class="w-full max-w-lg"
  >
    <div v-if="match" class="space-y-6">
      <!-- Participant 1 -->
      <div v-if="match.participant1" class="flex items-center gap-4 p-4 bg-st-surface rounded-lg border border-st-border">
        <img
          :src="match.participant1.userPictureUrl || '/default-avatar.png'"
          :alt="match.participant1.userName"
          class="w-12 h-12 rounded-full object-cover"
        />
        <div class="flex-1">
          <div class="font-bold text-lg text-st-text">{{ match.participant1.userName }}</div>
        </div>
        <div class="flex items-center gap-3">
          <div class="text-center">
            <label class="block text-xs text-st-text-dim mb-1">{{ t('admin.bracket.score') }}</label>
            <InputNumber
              v-model="participant1Score"
              :min="0"
              class="w-20"
              input-class="w-full text-center"
            />
          </div>
          <Button
            :label="t('admin.bracket.selectWinner')"
            severity="success"
            :loading="submitting"
            :disabled="!!match.winner"
            @click="selectWinner(match.participant1.id)"
          />
        </div>
      </div>

      <div class="text-center text-st-gold font-bold text-sm">VS</div>

      <!-- Participant 2 -->
      <div v-if="match.participant2" class="flex items-center gap-4 p-4 bg-st-surface rounded-lg border border-st-border">
        <img
          :src="match.participant2.userPictureUrl || '/default-avatar.png'"
          :alt="match.participant2.userName"
          class="w-12 h-12 rounded-full object-cover"
        />
        <div class="flex-1">
          <div class="font-bold text-lg text-st-text">{{ match.participant2.userName }}</div>
        </div>
        <div class="flex items-center gap-3">
          <div class="text-center">
            <label class="block text-xs text-st-text-dim mb-1">{{ t('admin.bracket.score') }}</label>
            <InputNumber
              v-model="participant2Score"
              :min="0"
              class="w-20"
              input-class="w-full text-center"
            />
          </div>
          <Button
            :label="t('admin.bracket.selectWinner')"
            severity="success"
            :loading="submitting"
            :disabled="!!match.winner"
            @click="selectWinner(match.participant2.id)"
          />
        </div>
      </div>
    </div>
  </Dialog>
</template>
