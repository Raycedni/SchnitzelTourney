<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import { useConfirm } from 'primevue/useconfirm'
import { useLocaleStore } from '@/stores/locale'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import Dialog from 'primevue/dialog'
import ConfirmDialog from 'primevue/confirmdialog'
import { getLanguages, createLanguage, updateLanguage, deleteLanguage, type LanguageResponse } from '@/api/languages'

const { t } = useI18n()
const toast = useToast()
const confirm = useConfirm()
const localeStore = useLocaleStore()

const languages = ref<LanguageResponse[]>([])
const loading = ref(false)

const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const formCode = ref('')
const formName = ref('')

async function loadLanguages() {
  loading.value = true
  try {
    languages.value = await getLanguages()
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
}

function openCreate() {
  isEditing.value = false
  editingId.value = null
  formCode.value = ''
  formName.value = ''
  dialogVisible.value = true
}

function openEdit(lang: LanguageResponse) {
  isEditing.value = true
  editingId.value = lang.id
  formCode.value = lang.code
  formName.value = lang.name
  dialogVisible.value = true
}

async function saveLanguage() {
  if (!formCode.value.trim() || !formName.value.trim()) {
    toast.add({ severity: 'warn', summary: t('common.error'), detail: t('common.requiredFields'), life: 3000 })
    return
  }
  try {
    const data = { code: formCode.value.trim(), name: formName.value.trim() }
    if (isEditing.value && editingId.value != null) {
      await updateLanguage(editingId.value, data)
      toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
    } else {
      await createLanguage(data)
      toast.add({ severity: 'success', summary: t('common.created'), life: 2000 })
    }
    dialogVisible.value = false
    await loadLanguages()
    await localeStore.loadLocale(localeStore.currentLocale)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

function confirmDelete(lang: LanguageResponse) {
  confirm.require({
    message: `${t('common.confirmDelete')} "${lang.name}"?`,
    header: t('common.delete'),
    accept: async () => {
      try {
        await deleteLanguage(lang.id)
        toast.add({ severity: 'success', summary: t('common.delete'), detail: t('common.deleted'), life: 2000 })
        await loadLanguages()
        await localeStore.loadLocale(localeStore.currentLocale)
      } catch (e) {
        toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
      }
    },
  })
}

onMounted(loadLanguages)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-st-text">{{ $t('admin.languages.title') }}</h1>
      <Button :label="$t('admin.languages.createNew')" icon="pi pi-plus" @click="openCreate" />
    </div>

    <DataTable :value="languages" :loading="loading" stripedRows>
      <Column field="code" :header="$t('admin.languages.code')" sortable />
      <Column field="name" :header="$t('admin.languages.name')" sortable />
      <Column :header="$t('common.actions')">
        <template #body="{ data }">
          <div class="flex gap-2">
            <Button
              icon="pi pi-pencil"
              severity="info"
              text
              rounded
              :aria-label="$t('common.edit')"
              @click="openEdit(data)"
            />
            <Button
              icon="pi pi-trash"
              severity="danger"
              text
              rounded
              :aria-label="$t('common.delete')"
              @click="confirmDelete(data)"
            />
          </div>
        </template>
      </Column>
    </DataTable>

    <Dialog v-model:visible="dialogVisible" :header="isEditing ? $t('common.edit') : $t('admin.languages.createNew')" modal class="w-full max-w-md">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.languages.code') }}</label>
          <InputText v-model="formCode" class="w-full" />
        </div>
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.languages.name') }}</label>
          <InputText v-model="formName" class="w-full" />
        </div>
      </div>
      <template #footer>
        <Button :label="$t('common.cancel')" @click="dialogVisible = false" text />
        <Button :label="$t('common.save')" @click="saveLanguage" />
      </template>
    </Dialog>

    <ConfirmDialog />
  </div>
</template>
