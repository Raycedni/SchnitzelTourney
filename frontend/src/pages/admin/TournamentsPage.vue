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
import { getTournaments, deleteTournament, type TournamentResponse } from '@/api/tournaments'

const { t } = useI18n()
const router = useRouter()
const toast = useToast()
const confirm = useConfirm()

const tournaments = ref<TournamentResponse[]>([])
const searchQuery = ref('')
const loading = ref(false)

async function loadTournaments() {
  loading.value = true
  try {
    tournaments.value = await getTournaments(searchQuery.value || undefined)
  } catch (e) {
    toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
  } finally {
    loading.value = false
  }
}

function onSearch() {
  loadTournaments()
}

function confirmDelete(tournament: TournamentResponse) {
  confirm.require({
    message: t('admin.tournaments.confirmDelete', { name: tournament.name }),
    header: t('common.delete'),
    accept: async () => {
      try {
        await deleteTournament(tournament.id)
        toast.add({ severity: 'success', summary: t('common.delete'), detail: t('common.deleted'), life: 2000 })
        loadTournaments()
      } catch (e) {
        toast.add({ severity: 'error', summary: t('common.error'), detail: String(e), life: 3000 })
      }
    },
  })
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

onMounted(loadTournaments)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-st-text">{{ $t('admin.tournaments.title') }}</h1>
      <Button :label="$t('admin.tournaments.createNew')" icon="pi pi-plus" @click="router.push('/admin/tournaments/new')" />
    </div>

    <div class="flex gap-2">
      <InputText v-model="searchQuery" :placeholder="$t('common.search')" class="flex-1" @keyup.enter="onSearch" />
      <Button :label="$t('common.search')" icon="pi pi-search" @click="onSearch" />
    </div>

    <div v-if="tournaments.length === 0 && !loading" class="text-center text-st-text-dim py-8">
      {{ $t('admin.tournaments.noTournaments') }}
    </div>

    <DataTable v-else :value="tournaments" :loading="loading" stripedRows>
      <Column :header="$t('admin.tournaments.picture')">
        <template #body="{ data }">
          <img
            v-if="data.pictureUrl"
            :src="data.pictureUrl"
            :alt="data.name"
            class="w-10 h-10 rounded-lg object-cover"
          />
          <div v-else class="w-10 h-10 rounded-lg bg-st-surface flex items-center justify-center text-st-text-dim">
            --
          </div>
        </template>
      </Column>
      <Column field="name" :header="$t('admin.tournaments.name')" sortable />
      <Column :header="$t('admin.tournaments.status')">
        <template #body="{ data }">
          <span :class="statusClass(data.status)">{{ data.status }}</span>
        </template>
      </Column>
      <Column field="skillCount" :header="$t('admin.tournaments.skillCount')" />
      <Column field="participantCount" :header="$t('admin.tournaments.participantCount')" />
      <Column :header="$t('common.actions')">
        <template #body="{ data }">
          <div class="flex gap-2">
            <Button
              icon="pi pi-pencil"
              severity="info"
              text
              rounded
              :aria-label="$t('common.edit')"
              @click="router.push(`/admin/tournaments/${data.id}/edit`)"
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
