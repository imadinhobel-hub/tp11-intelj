<template>
  <div class="booking-page">
    <h1>Réserver des places</h1>

    <div v-if="showtime" class="showtime-summary">
      <h2>{{ showtime.movie?.title }}</h2>
      <p>{{ formatDate(showtime.startTime) }} — {{ showtime.room }}</p>
      <p>Prix unitaire : <strong class="price">{{ showtime.price }} €</strong></p>
      <p>Places disponibles : {{ showtime.availableSeats }}</p>
    </div>

    <form class="booking-form" @submit.prevent="handleBook">
      <div class="field">
        <label>Nombre de places</label>
        <input
          v-model.number="seats"
          type="number"
          min="1"
          :max="showtime?.availableSeats ?? 10"
          required
        />
      </div>

      <div class="total" v-if="showtime">
        Total : <strong class="price">{{ (seats * showtime.price).toFixed(2) }} €</strong>
      </div>

      <p v-if="error" class="error">{{ error }}</p>
      <p v-if="success" class="success">{{ success }}</p>

      <button type="submit" :disabled="loading" class="btn-submit">
        {{ loading ? 'Réservation en cours...' : 'Confirmer la réservation' }}
      </button>
    </form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

const route    = useRoute()
const router   = useRouter()
const showtime = ref(null)
const seats    = ref(1)
const loading  = ref(false)
const error    = ref('')
const success  = ref('')

onMounted(async () => {
  const res = await axios.get(`/api/showtimes/${route.params.showtimeId}`)
  showtime.value = res.data
})

async function handleBook() {
  error.value   = ''
  success.value = ''
  loading.value = true
  try {
    const res = await axios.post('/api/reservations', {
      showtimeId: route.params.showtimeId,
      seats: seats.value
    })
    success.value = `Réservation confirmée ! Total payé : ${res.data.totalPrice} €`
    setTimeout(() => router.push('/my-reservations'), 2000)
  } catch (e) {
    error.value = e.response?.data?.error ?? 'Erreur lors de la réservation'
  } finally {
    loading.value = false
  }
}

function formatDate(dt) {
  return new Date(dt).toLocaleString('fr-FR', {
    weekday: 'long', day: '2-digit', month: 'long',
    hour: '2-digit', minute: '2-digit'
  })
}
</script>

<style scoped>
.booking-page { max-width: 560px; margin: 0 auto; }
h1 { margin-bottom: 2rem; font-size: 1.8rem; }
.showtime-summary {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 10px;
  padding: 1.5rem;
  margin-bottom: 2rem;
}
.showtime-summary h2 { margin-bottom: 0.5rem; color: #e94560; }
.showtime-summary p { color: #aaa; margin-bottom: 0.3rem; }
.price { color: #e94560; }
.booking-form { background: #1a1a2e; border: 1px solid #2a2a4a; border-radius: 10px; padding: 2rem; }
.field { margin-bottom: 1.5rem; }
.field label { display: block; margin-bottom: 0.5rem; color: #aaa; }
.field input {
  width: 100%;
  padding: 0.7rem 1rem;
  background: #0f0f1a;
  border: 1px solid #2a2a4a;
  border-radius: 6px;
  color: #e0e0e0;
  font-size: 1rem;
}
.field input:focus { outline: none; border-color: #e94560; }
.total { margin-bottom: 1.5rem; font-size: 1.1rem; }
.error { color: #e94560; margin-bottom: 1rem; }
.success { color: #4caf50; margin-bottom: 1rem; }
.btn-submit {
  width: 100%;
  padding: 0.9rem;
  background: #e94560;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 1rem;
  font-weight: 700;
  cursor: pointer;
}
.btn-submit:hover:not(:disabled) { background: #c73652; }
.btn-submit:disabled { opacity: 0.6; cursor: not-allowed; }
</style>
