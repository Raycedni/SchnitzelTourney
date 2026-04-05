<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import { useConfirm } from 'primevue/useconfirm'
import { useLocaleStore } from '@/stores/locale'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import Button from 'primevue/button'
import Select from 'primevue/select'
import Dialog from 'primevue/dialog'
import ConfirmDialog from 'primevue/confirmdialog'
import { getLanguages, type LanguageResponse } from '@/api/languages'
import {
  getTextConstants,
  createTextConstant,
  updateTextConstant,
  deleteTextConstant,
  type TextConstantResponse,
} from '@/api/textConstants'

const { t } = useI18n()
const toast = useToast()
const confirm = useConfirm()
const localeStore = useLocaleStore()

const languages = ref<LanguageResponse[]>([])
const textConstants = ref<TextConstantResponse[]>([])
const loading = ref(false)

const filterLanguageId = ref<number | null>(null)

const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const formLanguageId = ref<number | null>(null)
const formKey = ref('')
const formValue = ref('')

async function loadLanguages() {
  try {
    languages.value = await getLanguages()
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

async function loadTextConstants() {
  loading.value = true
  try {
    textConstants.value = await getTextConstants(filterLanguageId.value ?? undefined)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
}

function onFilterChange() {
  loadTextConstants()
}

function openCreate() {
  isEditing.value = false
  editingId.value = null
  formLanguageId.value = filterLanguageId.value
  formKey.value = ''
  formValue.value = ''
  dialogVisible.value = true
}

function openEdit(tc: TextConstantResponse) {
  isEditing.value = true
  editingId.value = tc.id
  formLanguageId.value = tc.languageId
  formKey.value = tc.key
  formValue.value = tc.value
  dialogVisible.value = true
}

async function saveTextConstant() {
  if (formLanguageId.value == null || !formKey.value.trim() || !formValue.value.trim()) {
    toast.add({ severity: 'warn', summary: t('common.error'), detail: t('common.requiredFields'), life: 3000 })
    return
  }
  try {
    const data = { languageId: formLanguageId.value, key: formKey.value.trim(), value: formValue.value.trim() }
    if (isEditing.value && editingId.value != null) {
      await updateTextConstant(editingId.value, data)
      toast.add({ severity: 'success', summary: t('common.saved'), life: 2000 })
    } else {
      await createTextConstant(data)
      toast.add({ severity: 'success', summary: t('common.created'), life: 2000 })
    }
    dialogVisible.value = false
    await loadTextConstants()
    await localeStore.loadLocale(localeStore.currentLocale)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  }
}

function confirmDelete(tc: TextConstantResponse) {
  confirm.require({
    message: `${t('common.confirmDelete')} "${tc.key}"?`,
    header: t('common.delete'),
    accept: async () => {
      try {
        await deleteTextConstant(tc.id)
        toast.add({ severity: 'success', summary: t('common.delete'), detail: t('common.deleted'), life: 2000 })
        await loadTextConstants()
        await localeStore.loadLocale(localeStore.currentLocale)
      } catch (e) {
        toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
      }
    },
  })
}

onMounted(async () => {
  await loadLanguages()
  await loadTextConstants()
})
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-st-text">{{ $t('admin.translations.title') }}</h1>
      <Button :label="$t('common.create')" icon="pi pi-plus" @click="openCreate" />
    </div>

    <div class="flex gap-2 items-center">
      <label class="text-sm font-medium text-st-text-muted">{{ $t('admin.translations.filterByLanguage') }}:</label>
      <Select
        v-model="filterLanguageId"
        :options="languages"
        optionLabel="name"
        optionValue="id"
        :placeholder="$t('common.all')"
        showClear
        class="w-64"
        @change="onFilterChange"
      />
    </div>

    <DataTable :value="textConstants" :loading="loading" stripedRows paginator :rows="20">
      <Column field="key" :header="$t('admin.translations.key')" sortable />
      <Column field="value" :header="$t('admin.translations.value')" sortable />
      <Column field="languageCode" :header="$t('admin.translations.language')" sortable />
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

    <Dialog v-model:visible="dialogVisible" :header="isEditing ? $t('common.edit') : $t('common.create')" modal class="w-full max-w-lg">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.translations.language') }}</label>
          <Select
            v-model="formLanguageId"
            :options="languages"
            optionLabel="name"
            optionValue="id"
            class="w-full"
          />
        </div>
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.translations.key') }}</label>
          <InputText v-model="formKey" class="w-full" />
        </div>
        <div>
          <label class="block text-sm font-medium mb-1 text-st-text-muted">{{ $t('admin.translations.value') }}</label>
          <Textarea v-model="formValue" rows="3" class="w-full" />
        </div>
      </div>
      <template #footer>
        <Button :label="$t('common.cancel')" @click="dialogVisible = false" text />
        <Button :label="$t('common.save')" @click="saveTextConstant" />
      </template>
    </Dialog>

    <ConfirmDialog />
  </div>
</template>
