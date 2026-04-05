<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useToast } from 'primevue/usetoast'
import { useConfirm } from 'primevue/useconfirm'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import ConfirmDialog from 'primevue/confirmdialog'
import { getUsers, deleteUser, type UserResponse } from '@/api/users'

const { t } = useI18n()
const router = useRouter()
const toast = useToast()
const confirm = useConfirm()

const users = ref<UserResponse[]>([])
const searchQuery = ref('')
const loading = ref(false)

async function loadUsers() {
  loading.value = true
  try {
    users.value = await getUsers(searchQuery.value || undefined)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
}

function onSearch() {
  loadUsers()
}

function confirmDelete(user: UserResponse) {
  confirm.require({
    message: `${t('common.confirmDelete')} "${user.name}"?`,
    header: t('common.delete'),
    accept: async () => {
      try {
        await deleteUser(user.id)
        toast.add({ severity: 'success', summary: t('common.delete'), detail: t('common.deleted'), life: 2000 })
        loadUsers()
      } catch (e) {
        toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
      }
    },
  })
}

onMounted(loadUsers)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-st-text">{{ $t('admin.users.title') }}</h1>
      <Button :label="$t('admin.users.createNew')" icon="pi pi-plus" @click="router.push('/admin/users/new')" />
    </div>

    <div class="flex gap-2">
      <InputText v-model="searchQuery" :placeholder="$t('common.search')" class="flex-1" @keyup.enter="onSearch" />
      <Button :label="$t('common.search')" icon="pi pi-search" @click="onSearch" />
    </div>

    <DataTable :value="users" :loading="loading" stripedRows>
      <Column :header="$t('admin.users.picture')">
        <template #body="{ data }">
          <img
            v-if="data.pictureUrl"
            :src="data.pictureUrl"
            :alt="data.name"
            class="w-10 h-10 rounded-full object-cover ring-2 ring-st-border"
          />
          <div v-else class="w-10 h-10 rounded-full bg-st-surface flex items-center justify-center text-st-text-dim">
            --
          </div>
        </template>
      </Column>
      <Column field="name" :header="$t('admin.users.name')" sortable />
      <Column :header="$t('admin.users.nicknames')">
        <template #body="{ data }">
          {{ data.nicknames.join(', ') }}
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
              @click="router.push(`/admin/users/${data.id}/edit`)"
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
