<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import FileUpload, { type FileUploadSelectEvent } from 'primevue/fileupload'
import { getUser, createUser, updateUser } from '@/api/users'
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

onMounted(async () => {
  if (isEdit.value) {
    try {
      const user = await getUser(userId.value)
      name.value = user.name
      nicknames.value = [...user.nicknames]
      currentPictureUrl.value = user.pictureUrl
      try {
        userRecords.value = await getUserRecords(userId.value)
      } catch {
        // Records may not exist yet — non-blocking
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

    <div v-if="isEdit" class="mt-6 border-t border-st-border pt-4">
      <h2 class="text-xl font-bold mb-3 text-st-text">{{ $t('admin.users.records') }}</h2>
      <UserRecordsList :records="userRecords" />
    </div>
  </div>
</template>
