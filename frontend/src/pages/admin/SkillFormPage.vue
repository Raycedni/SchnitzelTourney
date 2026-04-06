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
import { getSkill, createSkill, updateSkill, getSkillProficiencies, assignSkillProficiency, removeSkillProficiency, type UserSkillProficiencyResponse } from '@/api/skills'
import { getLanguages, type LanguageResponse } from '@/api/languages'
import { getTextConstants } from '@/api/textConstants'
import { getUsers, type UserResponse } from '@/api/users'

const route = useRoute()
const router = useRouter()
const { t } = useI18n()
const toast = useToast()

const isEdit = computed(() => !!route.params.id)
const skillId = computed(() => Number(route.params.id))

const languages = ref<LanguageResponse[]>([])
const names = ref<Record<string, string>>({})
const descriptions = ref<Record<string, string>>({})
const selectedFile = ref<File | null>(null)
const currentPictureUrl = ref<string | null>(null)
const saving = ref(false)

// User ratings state
const allUsers = ref<UserResponse[]>([])
const proficiencies = ref<UserSkillProficiencyResponse[]>([])
const selectedNewUserId = ref<number | null>(null)

const availableUsers = computed(() => {
  const ratedUserIds = new Set(proficiencies.value.map(p => p.userId))
  return allUsers.value.filter(u => !ratedUserIds.has(u.id))
})

function onFileSelect(event: FileUploadSelectEvent) {
  const file = event.files?.[0]
  if (file) {
    selectedFile.value = file
    currentPictureUrl.value = URL.createObjectURL(file)
  }
}

async function onSave() {
  saving.value = true
  try {
    const data = { names: names.value, descriptions: descriptions.value }
    if (isEdit.value) {
      await updateSkill(skillId.value, data, selectedFile.value ?? undefined)
      toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
    } else {
      await createSkill(data, selectedFile.value ?? undefined)
      toast.add({ severity: 'success', summary: t('common.created'), life: 2000 })
    }
    router.push('/admin/skills')
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    saving.value = false
  }
}

// User proficiency management
async function addUser() {
  if (!selectedNewUserId.value) return
  try {
    const result = await assignSkillProficiency(skillId.value, selectedNewUserId.value, 50)
    proficiencies.value.push(result)
    selectedNewUserId.value = null
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function updateRating(prof: UserSkillProficiencyResponse, newRating: number) {
  try {
    await assignSkillProficiency(skillId.value, prof.userId, newRating)
    prof.rating = newRating
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function removeUser(prof: UserSkillProficiencyResponse) {
  try {
    await removeSkillProficiency(skillId.value, prof.userId)
    proficiencies.value = proficiencies.value.filter(p => p.userId !== prof.userId)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

onMounted(async () => {
  try {
    languages.value = await getLanguages()

    // Initialize empty name/description for each language
    for (const lang of languages.value) {
      names.value[lang.code] = ''
      descriptions.value[lang.code] = ''
    }

    if (isEdit.value) {
      const skill = await getSkill(skillId.value)
      currentPictureUrl.value = skill.pictureUrl

      // Load existing translations for this skill's name and description keys
      for (const lang of languages.value) {
        const constants = await getTextConstants(lang.id)
        const nameConst = constants.find((c) => c.key === skill.nameKey)
        const descConst = constants.find((c) => c.key === skill.descriptionKey)
        if (nameConst) names.value[lang.code] = nameConst.value
        if (descConst) descriptions.value[lang.code] = descConst.value
      }

      // Load users and proficiencies in parallel
      const [usersData, profsData] = await Promise.all([
        getUsers(),
        getSkillProficiencies(skillId.value)
      ])
      allUsers.value = usersData
      proficiencies.value = profsData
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
        {{ isEdit ? $t('admin.skills.edit') : $t('admin.skills.createNew') }}
      </h1>
    </div>

    <div class="space-y-4">
      <div>
        <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.skills.picture') }}</label>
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

      <div v-for="lang in languages" :key="lang.id" class="border border-st-border rounded-lg p-4 space-y-3 bg-st-card">
        <h3 class="font-semibold text-sm text-st-gold">{{ lang.name }} ({{ lang.code }})</h3>
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.skills.name') }}</label>
          <InputText v-model="names[lang.code]" class="w-full" />
        </div>
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.skills.description') }}</label>
          <InputText v-model="descriptions[lang.code]" class="w-full" />
        </div>
      </div>
    </div>

    <div class="flex gap-2">
      <Button :label="$t('common.save')" :loading="saving" @click="onSave" />
      <Button :label="$t('common.cancel')" severity="secondary" text @click="router.push('/admin/skills')" />
    </div>

    <!-- User Ratings Section (edit mode only) -->
    <div v-if="isEdit" class="border border-st-border rounded-lg p-4 space-y-4 bg-st-card">
      <h2 class="text-xl font-bold text-st-text">{{ $t('admin.skills.userRatings') }}</h2>

      <!-- Existing proficiencies -->
      <div v-if="proficiencies.length" class="space-y-3">
        <div
          v-for="prof in proficiencies"
          :key="prof.userId"
          class="flex items-center gap-3 p-3 bg-st-surface rounded-lg border border-st-border"
        >
          <img
            v-if="prof.userPictureUrl"
            :src="prof.userPictureUrl"
            :alt="prof.userName"
            class="w-6 h-6 rounded-full object-cover"
          />
          <div v-else class="w-6 h-6 rounded-full bg-st-surface flex items-center justify-center text-st-text-dim text-xs">--</div>
          <span class="text-sm font-medium text-st-text min-w-[100px]">{{ prof.userName }}</span>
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
            @click="removeUser(prof)"
          />
        </div>
      </div>
      <div v-else class="text-center text-st-text-dim py-4">
        {{ $t('admin.skills.noUserRatings') }}
      </div>

      <!-- Add user row -->
      <div class="flex gap-2 items-center">
        <Select
          v-model="selectedNewUserId"
          :options="availableUsers"
          optionLabel="name"
          optionValue="id"
          :placeholder="$t('admin.skills.addUser')"
          class="flex-1"
          filter
          :showClear="true"
        >
          <template #option="{ option }">
            <div class="flex items-center gap-2">
              <img
                v-if="option.pictureUrl"
                :src="option.pictureUrl"
                :alt="option.name"
                class="w-6 h-6 rounded-full object-cover"
              />
              <div v-else class="w-6 h-6 rounded-full bg-st-surface flex items-center justify-center text-st-text-dim text-xs">--</div>
              <span>{{ option.name }}</span>
            </div>
          </template>
        </Select>
        <Button :label="$t('common.add')" :disabled="!selectedNewUserId" @click="addUser" />
      </div>
    </div>
  </div>
</template>
