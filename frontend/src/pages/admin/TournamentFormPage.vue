<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import FileUpload, { type FileUploadSelectEvent } from 'primevue/fileupload'
import MultiSelect from 'primevue/multiselect'
import AutoComplete, { type AutoCompleteCompleteEvent } from 'primevue/autocomplete'
import Dialog from 'primevue/dialog'
import {
  getTournament,
  createTournament,
  updateTournament,
  updateTournamentStatus,
  addParticipant,
  removeParticipant,
  searchUsersForTournament,
  type TournamentResponse,
  type TournamentParticipantResponse,
  type UserSearchResult,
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
const selectedFile = ref<File | null>(null)
const currentPictureUrl = ref<string | null>(null)
const saving = ref(false)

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
      return 'bg-blue-100 text-blue-800 px-2 py-1 rounded-full text-xs'
    case 'ACTIVE':
      return 'bg-green-100 text-green-800 px-2 py-1 rounded-full text-xs'
    case 'COMPLETE':
      return 'bg-gray-100 text-gray-800 px-2 py-1 rounded-full text-xs'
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
  saving.value = true
  try {
    const data = { name: name.value.trim(), skillIds: selectedSkillIds.value }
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

onMounted(async () => {
  try {
    skills.value = await getSkills()

    if (isEdit.value) {
      const data = await getTournament(tournamentId.value)
      tournament.value = data
      name.value = data.name
      selectedSkillIds.value = [...data.skillIds]
      currentPictureUrl.value = data.pictureUrl
      participants.value = data.participants ?? []
    }
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
})
</script>

<template>
  <div class="max-w-2xl space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold">
        {{ isEdit ? $t('admin.tournaments.edit') : $t('admin.tournaments.createNew') }}
      </h1>
    </div>

    <!-- Tournament Metadata Form -->
    <div class="space-y-4">
      <div>
        <label class="block text-sm font-medium mb-1">{{ $t('admin.tournaments.name') }}</label>
        <InputText v-model="name" class="w-full" />
      </div>

      <div>
        <label class="block text-sm font-medium mb-1">{{ $t('admin.tournaments.picture') }}</label>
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
        <label class="block text-sm font-medium mb-1">{{ $t('admin.tournaments.skills') }}</label>
        <MultiSelect
          v-model="selectedSkillIds"
          :options="skills"
          optionLabel="nameKey"
          optionValue="id"
          filter
          :placeholder="$t('admin.tournaments.skills')"
          class="w-full"
          display="chip"
        >
          <template #option="{ option }">
            {{ $t(option.nameKey) }}
          </template>
          <template #chip="{ value }">
            {{ $t(skills.find((s) => s.id === value)?.nameKey ?? '') }}
          </template>
        </MultiSelect>
      </div>

      <!-- Status display and actions (edit only) -->
      <div v-if="isEdit && tournament">
        <label class="block text-sm font-medium mb-1">{{ $t('admin.tournaments.status') }}</label>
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
    </div>

    <div class="flex gap-2">
      <Button :label="$t('common.save')" :loading="saving" @click="onSave" />
      <Button :label="$t('common.cancel')" severity="secondary" text @click="router.push('/admin/tournaments')" />
    </div>

    <!-- Participant Management (edit mode only) -->
    <div v-if="isEdit" class="space-y-4 border-t pt-6">
      <h2 class="text-xl font-bold">
        {{ $t('admin.tournaments.participants') }}
        <span class="text-sm font-normal text-gray-500">({{ participants.length }})</span>
      </h2>

      <!-- Frozen state banners -->
      <div
        v-if="tournament?.status === 'ACTIVE'"
        class="bg-yellow-50 border border-yellow-200 text-yellow-800 rounded-lg p-4"
      >
        {{ $t('admin.tournaments.participantFrozen') }}
      </div>
      <div
        v-if="tournament?.status === 'COMPLETE'"
        class="bg-gray-100 border border-gray-200 text-gray-700 rounded-lg p-4"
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
                :src="option.pictureUrl || '/default-avatar.png'"
                class="w-8 h-8 rounded-full object-cover"
                :alt="option.name"
              />
              <div class="flex-1">
                <div class="font-bold">{{ option.name }}</div>
                <div v-if="option.skillRatings.length" class="flex gap-2 text-xs text-gray-500">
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
          class="bg-white rounded-lg p-4 shadow-sm relative"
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
              :src="p.userPictureUrl || '/default-avatar.png'"
              class="w-10 h-10 rounded-full object-cover"
              :alt="p.userName"
            />
            <span class="text-sm text-center">{{ p.userName }}</span>
          </div>
        </div>
      </div>
      <div v-else class="text-center text-gray-500 py-8">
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
          <label class="block text-sm mb-1">{{ $t('admin.users.name') }}</label>
          <InputText v-model="newUserName" class="w-full" />
        </div>
        <div>
          <label class="block text-sm mb-1">{{ $t('admin.users.picture') }}</label>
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
