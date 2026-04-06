<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import FileUpload, { type FileUploadSelectEvent } from 'primevue/fileupload'
import MultiSelect from 'primevue/multiselect'
import Select from 'primevue/select'
import Checkbox from 'primevue/checkbox'
import SelectButton from 'primevue/selectbutton'
import AutoComplete, { type AutoCompleteCompleteEvent } from 'primevue/autocomplete'
import Dialog from 'primevue/dialog'
import Tooltip from 'primevue/tooltip'
import InputNumber from 'primevue/inputnumber'
import {
  getTournament,
  createTournament,
  updateTournament,
  updateTournamentStatus,
  generateBracket,
  addParticipant,
  removeParticipant,
  searchUsersForTournament,
  type TournamentResponse,
  type TournamentParticipantResponse,
  type UserSearchResult,
  type TournamentSkillWeight,
} from '@/api/tournaments'
import { getSkills, type SkillResponse } from '@/api/skills'
import { createUser } from '@/api/users'

const route = useRoute()
const router = useRouter()
const { t } = useI18n()
const toast = useToast()

const isEdit = computed(() => !!route.params.id)
const tournamentId = computed(() => Number(route.params.id))

// Tournament metadata
const name = ref('')
const selectedSkillIds = ref<number[]>([])
const seedingStrategy = ref<'RANDOM' | 'SKILL_BASED' | 'STREAK_BASED'>('RANDOM')
const completionMode = ref<'AUTO_COMPLETE' | 'MANUAL'>('AUTO_COMPLETE')
const selectedFormat = ref('SINGLE_ELIMINATION')
const bracketResetEnabled = ref(false)
const selectedFile = ref<File | null>(null)
const currentPictureUrl = ref<string | null>(null)
const saving = ref(false)
const generating = ref(false)

const formatOptions = computed(() => [
  { label: t('format.singleElimination'), value: 'SINGLE_ELIMINATION' },
  { label: t('format.doubleElimination'), value: 'DOUBLE_ELIMINATION' },
  { label: t('format.consolation'), value: 'CONSOLATION' },
  { label: t('format.roundRobin'), value: 'ROUND_ROBIN' },
  { label: t('format.kingOfTheHill'), value: 'KING_OF_THE_HILL' },
  { label: t('format.stepladder'), value: 'STEPLADDER' },
])

const seedingOptions = computed(() => [
  { label: t('admin.bracket.seeding.random'), value: 'RANDOM' as const },
  {
    label: t('admin.bracket.seeding.skillBased'),
    value: 'SKILL_BASED' as const,
    disabled: selectedSkillIds.value.length === 0
  },
  { label: t('admin.bracket.seeding.streakBased'), value: 'STREAK_BASED' as const },
])

const completionOptions = computed(() => [
  { label: t('admin.bracket.completion.autoComplete'), value: 'AUTO_COMPLETE' as const },
  { label: t('admin.bracket.completion.manual'), value: 'MANUAL' as const },
])

// Loaded data
const tournament = ref<TournamentResponse | null>(null)
const skills = ref<SkillResponse[]>([])
const participants = ref<TournamentParticipantResponse[]>([])

// AutoComplete state
const selectedUser = ref<UserSearchResult | null>(null)
const filteredUsers = ref<UserSearchResult[]>([])

// Inline user creation dialog
const showCreateDialog = ref(false)
const newUserName = ref('')
const newUserFile = ref<File | null>(null)
const creating = ref(false)

// Skill weights state
const skillWeights = ref<Map<number, number>>(new Map())

const showSkillWeights = computed(() => {
  return selectedSkillIds.value.length > 1 && seedingStrategy.value === 'SKILL_BASED'
})

const skillWeightTotal = computed(() => {
  let total = 0
  for (const w of skillWeights.value.values()) {
    total += w
  }
  return total
})

function distributeWeightsEqually(skillIds: number[]) {
  const count = skillIds.length
  if (count === 0) return
  const base = Math.floor(100 / count)
  const remainder = 100 - base * count
  const newWeights = new Map<number, number>()
  skillIds.forEach((id, idx) => {
    newWeights.set(id, base + (idx < remainder ? 1 : 0))
  })
  skillWeights.value = newWeights
}

function updateSkillWeight(skillId: number, weight: number | null) {
  if (weight === null) return
  const newMap = new Map(skillWeights.value)
  newMap.set(skillId, weight)
  skillWeights.value = newMap
}

// Watch selectedSkillIds to sync weights
watch(selectedSkillIds, (newIds) => {
  if (newIds.length <= 1) {
    skillWeights.value = new Map()
    return
  }
  const currentWeights = skillWeights.value
  // If no weights exist yet, auto-distribute
  if (currentWeights.size === 0) {
    distributeWeightsEqually(newIds)
    return
  }
  // Sync: remove deselected, add new with 0
  const newMap = new Map<number, number>()
  for (const id of newIds) {
    newMap.set(id, currentWeights.get(id) ?? 0)
  }
  skillWeights.value = newMap
}, { deep: true })

// Duplicate dialog
const showDuplicateDialog = ref(false)
const duplicateUser = ref<UserSearchResult | null>(null)

function onFileSelect(event: FileUploadSelectEvent) {
  const file = event.files?.[0]
  if (file) {
    selectedFile.value = file
    currentPictureUrl.value = URL.createObjectURL(file)
  }
}

function onNewUserFileSelect(event: FileUploadSelectEvent) {
  const file = event.files?.[0]
  if (file) {
    newUserFile.value = file
  }
}

function statusClass(status: string) {
  switch (status) {
    case 'DRAFT':
      return 'bg-blue-900/30 text-blue-400 border border-blue-800 px-2 py-1 rounded-full text-xs font-semibold'
    case 'ACTIVE':
      return 'bg-green-900/30 text-green-400 border border-green-800 px-2 py-1 rounded-full text-xs font-semibold'
    case 'COMPLETE':
      return 'bg-st-surface text-st-text-muted border border-st-border px-2 py-1 rounded-full text-xs font-semibold'
    default:
      return 'px-2 py-1 rounded-full text-xs'
  }
}

async function changeStatus(newStatus: 'DRAFT' | 'ACTIVE' | 'COMPLETE') {
  try {
    const updated = await updateTournamentStatus(tournamentId.value, newStatus)
    tournament.value = updated
    participants.value = updated.participants ?? participants.value
    toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: t('admin.tournaments.invalidTransition'), life: 3000 })
  }
}

async function onSave() {
  if (!name.value.trim()) {
    toast.add({ severity: 'warn', summary: t('common.error'), detail: t('admin.tournaments.nameRequired'), life: 3000 })
    return
  }

  // Validate skill weights if applicable
  if (showSkillWeights.value && skillWeightTotal.value !== 100) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: t('admin.tournaments.weightMustBe100'), life: 3000 })
    return
  }

  saving.value = true
  try {
    const weightsArray: TournamentSkillWeight[] | undefined = showSkillWeights.value
      ? Array.from(skillWeights.value.entries()).map(([skillId, weight]) => ({ skillId, weight }))
      : undefined

    const data = {
      name: name.value.trim(),
      skillIds: selectedSkillIds.value,
      seedingStrategy: seedingStrategy.value,
      completionMode: completionMode.value,
      format: selectedFormat.value,
      bracketResetEnabled: bracketResetEnabled.value,
      skillWeights: weightsArray,
    }
    if (isEdit.value) {
      await updateTournament(tournamentId.value, data, selectedFile.value ?? undefined)
      toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
    } else {
      await createTournament(data, selectedFile.value ?? undefined)
      toast.add({ severity: 'success', summary: t('common.created'), life: 2000 })
    }
    router.push('/admin/tournaments')
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    saving.value = false
  }
}

// Participant management
function isParticipantAssigned(userId: number): boolean {
  return participants.value.some((p) => p.userId === userId)
}

async function onSearchUsers(event: AutoCompleteCompleteEvent) {
  try {
    filteredUsers.value = await searchUsersForTournament(tournamentId.value, event.query)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function onUserSelected(event: { value: UserSearchResult }) {
  const user = event.value
  if (isParticipantAssigned(user.id)) {
    duplicateUser.value = user
    showDuplicateDialog.value = true
    return
  }
  try {
    const participant = await addParticipant(tournamentId.value, user.id)
    participants.value.push(participant)
    selectedUser.value = null
    toast.add({ severity: 'success', summary: t('common.saved'), detail: user.name, life: 2000 })
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function insertAsDouble() {
  if (!duplicateUser.value) return
  try {
    const participant = await addParticipant(tournamentId.value, duplicateUser.value.id)
    participants.value.push(participant)
    toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    showDuplicateDialog.value = false
    selectedUser.value = null
    duplicateUser.value = null
  }
}

async function moveParticipant() {
  if (!duplicateUser.value) return
  try {
    // Remove existing entry and re-add at end
    const existing = participants.value.find((p) => p.userId === duplicateUser.value!.id)
    if (existing) {
      await removeParticipant(tournamentId.value, existing.id)
      participants.value = participants.value.filter((p) => p.id !== existing.id)
    }
    const participant = await addParticipant(tournamentId.value, duplicateUser.value.id)
    participants.value.push(participant)
    toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    showDuplicateDialog.value = false
    selectedUser.value = null
    duplicateUser.value = null
  }
}

async function createAndAssign() {
  if (!newUserName.value.trim()) {
    toast.add({ severity: 'warn', summary: t('common.error'), detail: t('admin.users.nameRequired'), life: 3000 })
    return
  }
  creating.value = true
  try {
    const newUser = await createUser({ name: newUserName.value.trim(), nicknames: [] }, newUserFile.value ?? undefined)
    const participant = await addParticipant(tournamentId.value, newUser.id)
    participants.value.push(participant)
    showCreateDialog.value = false
    newUserName.value = ''
    newUserFile.value = null
    toast.add({ severity: 'success', summary: t('common.created'), detail: newUser.name, life: 2000 })
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    creating.value = false
  }
}

async function onRemoveParticipant(participantId: number) {
  try {
    await removeParticipant(tournamentId.value, participantId)
    participants.value = participants.value.filter((p) => p.id !== participantId)
    toast.add({ severity: 'success', summary: t('common.deleted'), life: 2000 })
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function onGenerateBracket() {
  generating.value = true
  try {
    await generateBracket(tournamentId.value)
    router.push(`/admin/tournaments/${tournamentId.value}/bracket`)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: t('admin.bracket.generateError'), life: 3000 })
  } finally {
    generating.value = false
  }
}

onMounted(async () => {
  try {
    skills.value = await getSkills()

    if (isEdit.value) {
      const data = await getTournament(tournamentId.value)
      tournament.value = data
      name.value = data.name
      selectedSkillIds.value = [...data.skillIds]
      seedingStrategy.value = data.seedingStrategy ?? 'RANDOM'
      completionMode.value = data.completionMode ?? 'AUTO_COMPLETE'
      selectedFormat.value = data.format ?? 'SINGLE_ELIMINATION'
      bracketResetEnabled.value = data.bracketResetEnabled ?? false
      currentPictureUrl.value = data.pictureUrl
      participants.value = data.participants ?? []

      // Load skill weights
      if (data.skillWeights && data.skillWeights.length > 0) {
        const weightMap = new Map<number, number>()
        for (const sw of data.skillWeights) {
          weightMap.set(sw.skillId, sw.weight)
        }
        skillWeights.value = weightMap
      } else if (selectedSkillIds.value.length > 1 && seedingStrategy.value === 'SKILL_BASED') {
        distributeWeightsEqually(selectedSkillIds.value)
      }
    }
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
})
</script>

<template>
  <div class="max-w-2xl space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-st-text">
        {{ isEdit ? $t('admin.tournaments.edit') : $t('admin.tournaments.createNew') }}
      </h1>
    </div>

    <!-- Tournament Metadata Form -->
    <div class="space-y-4">
      <div>
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.tournaments.name') }}</label>
        <InputText v-model="name" class="w-full" />
      </div>

      <div>
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.tournaments.picture') }}</label>
        <div v-if="currentPictureUrl" class="mb-2">
          <img :src="currentPictureUrl" alt="" class="w-20 h-20 rounded-lg object-cover" />
        </div>
        <FileUpload
          mode="basic"
          accept="image/*"
          :maxFileSize="2000000"
          :chooseLabel="$t('common.upload')"
          @select="onFileSelect"
        />
      </div>

      <div>
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.tournaments.skills') }}</label>
        <MultiSelect
          v-model="selectedSkillIds"
          :options="skills"
          optionLabel="nameKey"
          optionValue="id"
          filter
          :placeholder="$t('admin.tournaments.skills')"
          class="w-full"
          display="chip"
          :showToggleAll="false"
        >
          <template #option="{ option }">
            <div class="flex items-center gap-3 py-1">
              <img
                :src="option.pictureUrl || '/default-skill.svg'"
                :alt="$t(option.nameKey)"
                class="w-8 h-8 rounded object-cover"
              />
              <span class="text-st-text">{{ $t(option.nameKey) }}</span>
            </div>
          </template>
          <template #chip="{ value, removeCallback }">
            <div class="p-chip p-multiselect-chip" style="border-radius: 9999px; background: rgba(250, 204, 21, 0.15); color: #FACC15; display: inline-flex; align-items: center; gap: 0.25rem; padding: 0.15rem 0.6rem;">
              <span class="p-chip-label">{{ $t(skills.find((s) => s.id === value)?.nameKey ?? '') }}</span>
              <span class="pi pi-times-circle p-chip-remove-icon" style="cursor: pointer; font-size: 0.75rem; color: #FACC15;" @click="(removeCallback as any)($event)" />
            </div>
          </template>
        </MultiSelect>
      </div>

      <!-- Status display and actions (edit only) -->
      <div v-if="isEdit && tournament">
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.tournaments.status') }}</label>
        <div class="flex items-center gap-3">
          <span :class="statusClass(tournament.status)">{{ tournament.status }}</span>
          <div class="flex gap-2">
            <Button
              v-if="tournament.status === 'DRAFT'"
              :label="$t('admin.tournaments.startTournament')"
              icon="pi pi-play"
              @click="changeStatus('ACTIVE')"
            />
            <Button
              v-if="tournament.status === 'ACTIVE'"
              :label="$t('admin.tournaments.completeTournament')"
              icon="pi pi-check"
              @click="changeStatus('COMPLETE')"
            />
            <Button
              v-if="tournament.status === 'ACTIVE'"
              :label="$t('admin.tournaments.revertToDraft')"
              icon="pi pi-undo"
              severity="secondary"
              @click="changeStatus('DRAFT')"
            />
          </div>
        </div>
      </div>

      <!-- Format selector (edit, DRAFT only) -->
      <div v-if="isEdit && tournament?.status === 'DRAFT'">
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('format.label') }}</label>
        <Select
          v-model="selectedFormat"
          :options="formatOptions"
          optionLabel="label"
          optionValue="value"
          class="w-full"
        />
      </div>

      <!-- Format-specific settings: bracket reset for Double Elimination -->
      <div v-if="isEdit && tournament?.status === 'DRAFT' && selectedFormat === 'DOUBLE_ELIMINATION'" class="p-3 bg-surface-50 dark:bg-st-surface rounded-lg border border-st-border">
        <div class="flex items-center gap-2">
          <Checkbox v-model="bracketResetEnabled" :binary="true" inputId="bracketReset" />
          <label for="bracketReset" class="text-sm font-medium text-st-text">{{ $t('format.bracketReset') }}</label>
        </div>
        <p class="text-xs text-st-text-dim mt-1">{{ $t('format.bracketResetHint') }}</p>
      </div>

      <!-- Seeding Strategy (edit, DRAFT only) -->
      <div v-if="isEdit && tournament?.status === 'DRAFT'">
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.bracket.seedingStrategy') }}</label>
        <div
          v-tooltip="selectedSkillIds.length === 0 ? $t('admin.bracket.seeding.noSkillsTooltip') : undefined"
          class="inline-flex"
        >
          <SelectButton
            v-model="seedingStrategy"
            :options="seedingOptions"
            optionLabel="label"
            optionValue="value"
            optionDisabled="disabled"
          />
        </div>
      </div>

      <!-- Skill Weights (edit, DRAFT, SKILL_BASED, 2+ skills) -->
      <div v-if="isEdit && tournament?.status === 'DRAFT' && showSkillWeights" class="border border-st-border rounded-lg p-4 space-y-3 bg-st-card">
        <h3 class="font-semibold text-sm text-st-text">{{ $t('admin.tournaments.skillWeights') }}</h3>
        <div
          v-for="skillId in selectedSkillIds"
          :key="skillId"
          class="flex items-center gap-3"
        >
          <img
            :src="skills.find(s => s.id === skillId)?.pictureUrl || '/default-skill.svg'"
            class="w-6 h-6 rounded object-cover"
          />
          <span class="text-sm text-st-text min-w-[100px]">
            {{ $t(skills.find(s => s.id === skillId)?.nameKey ?? '') }}
          </span>
          <InputNumber
            :modelValue="skillWeights.get(skillId) ?? 0"
            @update:modelValue="(v: number | null) => updateSkillWeight(skillId, v)"
            :min="1"
            :max="100"
            suffix="%"
            class="w-28"
            inputClass="w-full text-center"
          />
        </div>
        <div class="flex items-center gap-2 pt-2 border-t border-st-border">
          <span class="text-sm font-medium text-st-text-muted">{{ $t('admin.tournaments.weightTotal') }}:</span>
          <span
            class="text-sm font-bold"
            :class="skillWeightTotal === 100 ? 'text-green-400' : 'text-red-400'"
          >
            {{ skillWeightTotal }}%
          </span>
          <span v-if="skillWeightTotal !== 100" class="text-xs text-red-400">
            {{ $t('admin.tournaments.weightMustBe100') }}
          </span>
        </div>
      </div>

      <!-- Completion Mode (edit, DRAFT only) -->
      <div v-if="isEdit && tournament?.status === 'DRAFT'">
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.bracket.completionMode') }}</label>
        <SelectButton
          v-model="completionMode"
          :options="completionOptions"
          optionLabel="label"
          optionValue="value"
        />
      </div>

      <!-- Generate Bracket button (DRAFT, >= 2 participants) -->
      <div v-if="isEdit && tournament?.status === 'DRAFT' && participants.length >= 2">
        <Button
          :label="$t('admin.bracket.generate')"
          icon="pi pi-sitemap"
          severity="primary"
          :loading="generating"
          @click="onGenerateBracket"
        />
      </div>

      <!-- View Bracket link (ACTIVE or COMPLETE) -->
      <div v-if="isEdit && tournament && (tournament.status === 'ACTIVE' || tournament.status === 'COMPLETE')">
        <Button
          :label="$t('admin.bracket.viewBracket')"
          icon="pi pi-eye"
          severity="info"
          outlined
          @click="router.push(`/admin/tournaments/${tournamentId}/bracket`)"
        />
      </div>
    </div>

    <div class="flex gap-2">
      <Button :label="$t('common.save')" :loading="saving" @click="onSave" />
      <Button :label="$t('common.cancel')" severity="secondary" text @click="router.push('/admin/tournaments')" />
    </div>

    <!-- Participant Management (edit mode only) -->
    <div v-if="isEdit" class="space-y-4 border-t border-st-border pt-6">
      <h2 class="text-xl font-bold text-st-text">
        {{ $t('admin.tournaments.participants') }}
        <span class="text-sm font-normal text-st-text-dim">({{ participants.length }})</span>
      </h2>

      <!-- Frozen state banners -->
      <div
        v-if="tournament?.status === 'ACTIVE'"
        class="bg-st-gold/10 border border-st-gold/30 text-st-gold rounded-lg p-4"
      >
        {{ $t('admin.tournaments.participantFrozen') }}
      </div>
      <div
        v-if="tournament?.status === 'COMPLETE'"
        class="bg-st-surface border border-st-border text-st-text-muted rounded-lg p-4"
      >
        {{ $t('admin.tournaments.tournamentComplete') }}
      </div>

      <!-- Search + New User row (only when DRAFT) -->
      <div v-if="tournament?.status === 'DRAFT'" class="flex gap-2">
        <AutoComplete
          v-model="selectedUser"
          :suggestions="filteredUsers"
          @complete="onSearchUsers"
          @item-select="onUserSelected"
          optionLabel="name"
          :delay="300"
          :minLength="1"
          :placeholder="$t('admin.tournaments.searchUser')"
          class="flex-1"
        >
          <template #option="{ option }">
            <div
              class="flex items-center gap-3 p-2"
              :class="{ 'opacity-40': isParticipantAssigned(option.id) }"
            >
              <img
                :src="option.pictureUrl || '/default-avatar.svg'"
                class="w-8 h-8 rounded-full object-cover ring-1 ring-st-border"
                :alt="option.name"
              />
              <div class="flex-1">
                <div class="font-bold text-st-text">{{ option.name }}</div>
                <div v-if="option.skillRatings.length" class="flex gap-2 text-xs text-st-text-dim">
                  <span v-for="sr in option.skillRatings" :key="sr.skillId">
                    {{ $t(sr.skillNameKey) }}: {{ sr.rating }}
                  </span>
                </div>
              </div>
            </div>
          </template>
        </AutoComplete>
        <Button
          :label="$t('admin.tournaments.createUser')"
          icon="pi pi-user-plus"
          severity="secondary"
          @click="showCreateDialog = true"
        />
      </div>

      <!-- Participant Card Grid -->
      <div v-if="participants.length" class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
        <div
          v-for="p in participants"
          :key="p.id"
          class="bg-st-card rounded-lg p-4 border border-st-border relative hover:border-st-gold/40 transition-colors"
        >
          <Button
            v-if="tournament?.status === 'DRAFT'"
            icon="pi pi-times"
            severity="danger"
            text
            rounded
            class="absolute top-1 right-1"
            size="small"
            :aria-label="$t('admin.tournaments.removeParticipant')"
            @click="onRemoveParticipant(p.id)"
          />
          <div class="flex flex-col items-center gap-2">
            <img
              :src="p.userPictureUrl || '/default-avatar.svg'"
              class="w-10 h-10 rounded-full object-cover"
              :alt="p.userName"
            />
            <span class="text-sm text-center text-st-text">{{ p.userName }}</span>
          </div>
        </div>
      </div>
      <div v-else class="text-center text-st-text-dim py-8">
        {{ $t('admin.tournaments.noParticipants') }}
      </div>
    </div>

    <!-- Duplicate Participant Dialog -->
    <Dialog v-model:visible="showDuplicateDialog" modal :header="$t('admin.tournaments.duplicateWarning')" class="w-96">
      <p class="mb-4">{{ duplicateUser?.name }} is already a participant.</p>
      <div class="flex gap-2 justify-end">
        <Button :label="$t('admin.tournaments.insertAsDouble')" @click="insertAsDouble" />
        <Button :label="$t('admin.tournaments.moveParticipant')" severity="secondary" @click="moveParticipant" />
        <Button :label="$t('common.cancel')" severity="secondary" text @click="showDuplicateDialog = false" />
      </div>
    </Dialog>

    <!-- Inline User Creation Dialog -->
    <Dialog v-model:visible="showCreateDialog" modal :header="$t('admin.tournaments.createUser')" class="w-96">
      <div class="space-y-4">
        <div>
          <label class="block text-sm mb-1 text-st-text-muted">{{ $t('admin.users.name') }}</label>
          <InputText v-model="newUserName" class="w-full" />
        </div>
        <div>
          <label class="block text-sm mb-1 text-st-text-muted">{{ $t('admin.users.picture') }}</label>
          <FileUpload
            mode="basic"
            accept="image/*"
            :maxFileSize="2000000"
            @select="onNewUserFileSelect"
          />
        </div>
      </div>
      <template #footer>
        <Button :label="$t('common.cancel')" severity="secondary" text @click="showCreateDialog = false" />
        <Button :label="$t('admin.tournaments.createAndAssign')" :loading="creating" @click="createAndAssign" />
      </template>
    </Dialog>
  </div>
</template>
