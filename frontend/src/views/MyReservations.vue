<template>
  <div>
    <h1 class="page-title">Mes réservations</h1>

    <div v-if="loading" class="loading">Chargement...</div>

    <div v-else-if="reservations.length === 0" class="empty">
      Vous n'avez pas encore de réservation.
    </div>

    <div v-else class="reservations-list">
      <div v-for="res in reservations" :key="res.id" class="res-card">
        <div class="res-header">
          <span class="res-id">#{{ res.id }}</span>
          <span :class="['status', res.status.toLowerCase()]">{{ res.status }}</span>
        </div>
        <div class="res-body">
          <p class="movie-title">{{ res.showtime?.movie?.title }}</p>
          <p class="details">
            {{ formatDate(res.showtime?.startTime) }}
            — {{ res.showtime?.room }}
          </p>
          <p class="seats">{{ res.numberOfSeats }} place(s) — <strong class="price">{{ res.totalPrice }} €</strong></p>
        </div>
        <button
          v-if="res.status === 'CONFIRMED'"
          @click="cancel(res.id)"
          class="btn-cancel"
        >
          Annuler
        </button>
      </div>
    </div>

    <div class="lookup">
      <h3>Consulter une réservation par ID</h3>
      <div class="lookup-form">
        <input v-model.number="lookupId" type="number" min="1" placeholder="ID réservation" />
        <button @click="fetchReservation" class="btn-fetch">Rechercher</button>
      </div>
      <pre v-if="lookupResult" class="lookup-result">{{ JSON.stringify(lookupResult, null, 2) }}</pre>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useAuthStore } from '../stores/auth.js'

const authStore    = useAuthStore()
const reservations = ref([])
const loading      = ref(true)
const lookupId     = ref('')
const lookupResult = ref(null)

onMounted(async () => {
  try {
    const res = await axios.get(`/api/reservations/user/${authStore.userId}`)
    reservations.value = res.data
  } finally {
    loading.value = false
  }
})

async function cancel(id) {
  await axios.delete(`/api/reservations/${id}`)
  reservations.value = reservations.value.map(r =>
    r.id === id ? { ...r, status: 'CANCELLED' } : r
  )
}

async function fetchReservation() {
  if (!lookupId.value) return
  try {
    const res = await axios.get(`/api/reservations/${lookupId.value}`)
    lookupResult.value = res.data
  } catch (e) {
    lookupResult.value = { error: e.response?.status === 404 ? 'Introuvable' : 'Erreur' }
  }
}

function formatDate(dt) {
  if (!dt) return '—'
  return new Date(dt).toLocaleString('fr-FR', {
    weekday: 'short', day: '2-digit', month: 'short',
    hour: '2-digit', minute: '2-digit'
  })
}
</script>

<style scoped>
.page-title { margin-bottom: 2rem; font-size: 1.8rem; }
.loading, .empty { text-align: center; padding: 3rem; color: #aaa; }
.reservations-list { display: flex; flex-direction: column; gap: 1rem; margin-bottom: 3rem; }
.res-card {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 10px;
  padding: 1.2rem 1.5rem;
  display: flex;
  align-items: center;
  gap: 1.5rem;
  flex-wrap: wrap;
}
.res-header { display: flex; gap: 1rem; align-items: center; min-width: 120px; }
.res-id { color: #aaa; font-size: 0.9rem; }
.status { padding: 0.2rem 0.6rem; border-radius: 4px; font-size: 0.8rem; font-weight: 600; text-transform: uppercase; }
.status.confirmed { background: #1b4332; color: #4caf50; }
.status.cancelled { background: #3b1515; color: #e94560; }
.res-body { flex: 1; }
.movie-title { font-weight: 600; margin-bottom: 0.3rem; }
.details { color: #aaa; font-size: 0.9rem; margin-bottom: 0.3rem; }
.seats { font-size: 0.9rem; }
.price { color: #e94560; }
.btn-cancel {
  background: transparent;
  border: 1px solid #e94560;
  color: #e94560;
  padding: 0.4rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}
.btn-cancel:hover { background: #e94560; color: white; }
.lookup {
  margin-top: 3rem;
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 10px;
  padding: 1.5rem;
}
.lookup h3 { margin-bottom: 1rem; }
.lookup-form { display: flex; gap: 0.8rem; margin-bottom: 1rem; }
.lookup-form input {
  padding: 0.5rem 1rem;
  background: #0f0f1a;
  border: 1px solid #2a2a4a;
  border-radius: 6px;
  color: #e0e0e0;
  width: 160px;
}
.btn-fetch {
  background: #e94560;
  color: white;
  border: none;
  border-radius: 6px;
  padding: 0.5rem 1.2rem;
  cursor: pointer;
  font-weight: 600;
}
.lookup-result {
  background: #0f0f1a;
  border: 1px solid #2a2a4a;
  border-radius: 6px;
  padding: 1rem;
  font-size: 0.85rem;
  color: #4caf50;
  overflow-x: auto;
}
</style>
