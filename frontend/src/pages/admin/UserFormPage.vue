<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Button from 'primevue/button'
import FileUpload, { type FileUploadSelectEvent } from 'primevue/fileupload'
import Select from 'primevue/select'
import Slider from 'primevue/slider'
import { getUser, createUser, updateUser, getUserSkillProficiencies, assignUserSkillProficiency, removeUserSkillProficiency, type UserSkillProficiencyResponse } from '@/api/users'
import { getSkills, type SkillResponse } from '@/api/skills'
import { getUserRecords, type TournamentRecordResponse } from '@/api/records'
import UserRecordsList from '@/components/records/UserRecordsList.vue'

const route = useRoute()
const router = useRouter()
const { t } = useI18n()
const toast = useToast()

const isEdit = computed(() => !!route.params.id)
const userId = computed(() => Number(route.params.id))

const name = ref('')
const nicknames = ref<string[]>([])
const newNickname = ref('')
const selectedFile = ref<File | null>(null)
const currentPictureUrl = ref<string | null>(null)
const saving = ref(false)
const userRecords = ref<TournamentRecordResponse[]>([])

// Skills proficiency state
const allSkills = ref<SkillResponse[]>([])
const proficiencies = ref<UserSkillProficiencyResponse[]>([])
const selectedNewSkillId = ref<number | null>(null)

const availableSkills = computed(() => {
  const assignedIds = new Set(proficiencies.value.map(p => p.skillId))
  return allSkills.value.filter(s => !assignedIds.has(s.id))
})

function addNickname() {
  const trimmed = newNickname.value.trim()
  if (trimmed && !nicknames.value.includes(trimmed)) {
    nicknames.value.push(trimmed)
    newNickname.value = ''
  }
}

function removeNickname(index: number) {
  nicknames.value.splice(index, 1)
}

function onFileSelect(event: FileUploadSelectEvent) {
  const file = event.files?.[0]
  if (file) {
    selectedFile.value = file
    currentPictureUrl.value = URL.createObjectURL(file)
  }
}

async function onSave() {
  if (!name.value.trim()) {
    toast.add({ severity: 'warn', summary: t('common.error'), detail: t('admin.users.nameRequired'), life: 3000 })
    return
  }
  saving.value = true
  try {
    const data = { name: name.value.trim(), nicknames: nicknames.value }
    if (isEdit.value) {
      await updateUser(userId.value, data, selectedFile.value ?? undefined)
      toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
    } else {
      await createUser(data, selectedFile.value ?? undefined)
      toast.add({ severity: 'success', summary: t('common.created'), life: 2000 })
    }
    router.push('/admin/users')
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    saving.value = false
  }
}

// Skill proficiency management
async function addSkill() {
  if (!selectedNewSkillId.value) return
  try {
    const result = await assignUserSkillProficiency(userId.value, selectedNewSkillId.value, 50)
    proficiencies.value.push(result)
    selectedNewSkillId.value = null
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function updateRating(prof: UserSkillProficiencyResponse, newRating: number) {
  try {
    await assignUserSkillProficiency(userId.value, prof.skillId, newRating)
    prof.rating = newRating
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function removeSkill(prof: UserSkillProficiencyResponse) {
  try {
    await removeUserSkillProficiency(userId.value, prof.skillId)
    proficiencies.value = proficiencies.value.filter(p => p.skillId !== prof.skillId)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

function getSkillPictureUrl(skillId: number): string | null {
  return allSkills.value.find(s => s.id === skillId)?.pictureUrl ?? null
}

onMounted(async () => {
  if (isEdit.value) {
    try {
      const user = await getUser(userId.value)
      name.value = user.name
      nicknames.value = [...user.nicknames]
      currentPictureUrl.value = user.pictureUrl

      // Load skills and proficiencies in parallel
      const [skillsData, profsData] = await Promise.all([
        getSkills(),
        getUserSkillProficiencies(userId.value)
      ])
      allSkills.value = skillsData
      proficiencies.value = profsData

      try {
        userRecords.value = await getUserRecords(userId.value)
      } catch {
        // Records may not exist yet -- non-blocking
      }
    } catch (e) {
      toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
    }
  }
})
</script>

<template>
  <div class="max-w-2xl space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-st-text">
        {{ isEdit ? $t('admin.users.edit') : $t('admin.users.createNew') }}
      </h1>
    </div>

    <div class="space-y-4">
      <div>
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.users.name') }}</label>
        <InputText v-model="name" class="w-full" />
      </div>

      <div>
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.users.picture') }}</label>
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
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.users.nicknames') }}</label>
        <div class="flex flex-wrap gap-2 mb-2">
          <span
            v-for="(nick, idx) in nicknames"
            :key="idx"
            class="inline-flex items-center gap-1 px-3 py-1 bg-st-gold/15 text-st-gold rounded-full text-sm border border-st-gold/30"
          >
            {{ nick }}
            <button
              type="button"
              class="ml-1 text-st-gold hover:text-st-orange"
              @click="removeNickname(idx)"
            >
              &times;
            </button>
          </span>
        </div>
        <div class="flex gap-2">
          <InputText
            v-model="newNickname"
            :placeholder="$t('admin.users.addNickname')"
            class="flex-1"
            @keyup.enter="addNickname"
          />
          <Button :label="$t('common.add')" @click="addNickname" />
        </div>
      </div>
    </div>

    <div class="flex gap-2">
      <Button :label="$t('common.save')" :loading="saving" @click="onSave" />
      <Button :label="$t('common.cancel')" severity="secondary" text @click="router.push('/admin/users')" />
    </div>

    <!-- Skills Proficiency Section (edit mode only) -->
    <div v-if="isEdit" class="border border-st-border rounded-lg p-4 space-y-4 bg-st-card">
      <h2 class="text-xl font-bold text-st-text">{{ $t('admin.users.skills') }}</h2>

      <!-- Existing proficiencies -->
      <div v-if="proficiencies.length" class="space-y-3">
        <div
          v-for="prof in proficiencies"
          :key="prof.skillId"
          class="flex items-center gap-3 p-3 bg-st-surface rounded-lg border border-st-border"
        >
          <img
            v-if="getSkillPictureUrl(prof.skillId)"
            :src="getSkillPictureUrl(prof.skillId)!"
            :alt="$t(prof.skillNameKey)"
            class="w-6 h-6 rounded object-cover"
          />
          <div v-else class="w-6 h-6 rounded bg-st-surface flex items-center justify-center text-st-text-dim text-xs">--</div>
          <span class="text-sm font-medium text-st-text min-w-[100px]">{{ $t(prof.skillNameKey) }}</span>
          <Slider
            :modelValue="prof.rating"
            @update:modelValue="(v: number) => updateRating(prof, v)"
            :min="0"
            :max="100"
            class="flex-1"
          />
          <InputNumber
            :modelValue="prof.rating"
            @update:modelValue="(v: number | null) => { if (v !== null) updateRating(prof, v) }"
            :min="0"
            :max="100"
            class="w-20"
            inputClass="w-full text-center"
          />
          <Button
            icon="pi pi-trash"
            severity="danger"
            text
            rounded
            size="small"
            @click="removeSkill(prof)"
          />
        </div>
      </div>
      <div v-else class="text-center text-st-text-dim py-4">
        {{ $t('admin.users.noSkills') }}
      </div>

      <!-- Add skill row -->
      <div class="flex gap-2 items-center">
        <Select
          v-model="selectedNewSkillId"
          :options="availableSkills"
          optionLabel="nameKey"
          optionValue="id"
          :placeholder="$t('admin.users.addSkill')"
          class="flex-1"
          :showClear="true"
        >
          <template #option="{ option }">
            <div class="flex items-center gap-2">
              <img
                v-if="option.pictureUrl"
                :src="option.pictureUrl"
                :alt="$t(option.nameKey)"
                class="w-6 h-6 rounded object-cover"
              />
              <div v-else class="w-6 h-6 rounded bg-st-surface flex items-center justify-center text-st-text-dim text-xs">--</div>
              <span>{{ $t(option.nameKey) }}</span>
            </div>
          </template>
          <template #value="{ value }">
            <span v-if="value">{{ $t(allSkills.find(s => s.id === value)?.nameKey ?? '') }}</span>
            <span v-else class="text-st-text-dim">{{ $t('admin.users.addSkill') }}</span>
          </template>
        </Select>
        <Button :label="$t('common.add')" :disabled="!selectedNewSkillId" @click="addSkill" />
      </div>
    </div>

    <div v-if="isEdit" class="mt-6 border-t border-st-border pt-4">
      <h2 class="text-xl font-bold mb-3 text-st-text">{{ $t('admin.users.records') }}</h2>
      <UserRecordsList :records="userRecords" />
    </div>
  </div>
</template>
