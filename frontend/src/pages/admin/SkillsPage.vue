<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import { useConfirm } from 'primevue/useconfirm'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import Button from 'primevue/button'
import ConfirmDialog from 'primevue/confirmdialog'
import { getSkills, deleteSkill, type SkillResponse } from '@/api/skills'

const { t } = useI18n()
const router = useRouter()
const toast = useToast()
const confirm = useConfirm()

const skills = ref<SkillResponse[]>([])
const loading = ref(false)

async function loadSkills() {
  loading.value = true
  try {
    skills.value = await getSkills()
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
}

function confirmDelete(skill: SkillResponse) {
  confirm.require({
    message: `${t('common.confirmDelete')} "${t(skill.nameKey)}"?`,
    header: t('common.delete'),
    accept: async () => {
      try {
        await deleteSkill(skill.id)
        toast.add({ severity: 'success', summary: t('common.delete'), detail: t('common.deleted'), life: 2000 })
        loadSkills()
      } catch (e) {
        toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
      }
    },
  })
}

onMounted(loadSkills)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-st-text">{{ $t('admin.skills.title') }}</h1>
      <Button :label="$t('admin.skills.createNew')" icon="pi pi-plus" @click="router.push('/admin/skills/new')" />
    </div>

    <DataTable :value="skills" :loading="loading" stripedRows>
      <Column :header="$t('admin.skills.picture')">
        <template #body="{ data }">
          <img
            v-if="data.pictureUrl"
            :src="data.pictureUrl"
            :alt="$t(data.nameKey)"
            class="w-10 h-10 rounded object-cover"
          />
          <div v-else class="w-10 h-10 rounded bg-st-surface flex items-center justify-center text-st-text-dim">
            --
          </div>
        </template>
      </Column>
      <Column :header="$t('admin.skills.name')" sortable>
        <template #body="{ data }">
          {{ $t(data.nameKey) }}
        </template>
      </Column>
      <Column :header="$t('admin.skills.description')">
        <template #body="{ data }">
          {{ $t(data.descriptionKey) }}
        </template>
      </Column>
      <Column :header="$t('common.actions')">
        <template #body="{ data }">
          <div class="flex gap-2">
            <Button
              icon="pi pi-pencil"
              severity="info"
              text
              rounded
              :aria-label="$t('common.edit')"
              @click="router.push(`/admin/skills/${data.id}/edit`)"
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

    <ConfirmDialog />
  </div>
</template>
