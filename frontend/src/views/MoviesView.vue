<template>
  <div>
    <h1 class="page-title">Films à l'affiche</h1>

    <div class="search-bar">
      <input
        v-model="searchQuery"
        type="text"
        placeholder="Rechercher un film..."
        @input="onSearch"
      />
    </div>

    <div v-if="loading" class="loading">Chargement...</div>

    <div v-else class="movies-grid">
      <router-link
        v-for="movie in movies"
        :key="movie.id"
        :to="`/movies/${movie.id}`"
        class="movie-card"
      >
        <div class="movie-poster">
          <img :src="movie.imageUrl || '/placeholder.jpg'" :alt="movie.title" />
        </div>
        <div class="movie-info">
          <h3>{{ movie.title }}</h3>
          <p class="genre">{{ movie.genre }}</p>
          <p class="director">{{ movie.director }}</p>
          <div class="meta">
            <span class="rating">★ {{ movie.rating }}</span>
            <span class="duration">{{ movie.durationMinutes }} min</span>
          </div>
        </div>
      </router-link>
    </div>

    <p v-if="!loading && movies.length === 0" class="empty">Aucun film trouvé.</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const movies       = ref([])
const loading      = ref(true)
const searchQuery  = ref('')
let   searchTimeout = null

onMounted(() => loadMovies())

async function loadMovies() {
  loading.value = true
  try {
    const res = await axios.get('/api/movies')
    movies.value = res.data
  } finally {
    loading.value = false
  }
}

function onSearch() {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(async () => {
    if (!searchQuery.value.trim()) {
      loadMovies()
      return
    }
    loading.value = true
    try {
      const res = await axios.get('/api/movies/search', {
        params: { title: searchQuery.value }
      })
      movies.value = res.data
    } finally {
      loading.value = false
    }
  }, 400)
}
</script>

<style scoped>
.page-title { margin-bottom: 1.5rem; font-size: 1.8rem; }
.search-bar { margin-bottom: 2rem; }
.search-bar input {
  width: 100%;
  max-width: 400px;
  padding: 0.7rem 1rem;
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 6px;
  color: #e0e0e0;
  font-size: 1rem;
}
.search-bar input:focus { outline: none; border-color: #e94560; }
.loading { text-align: center; padding: 3rem; color: #aaa; }
.movies-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1.5rem;
}
.movie-card {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 10px;
  overflow: hidden;
  text-decoration: none;
  color: inherit;
  transition: transform 0.2s, border-color 0.2s;
}
.movie-card:hover { transform: translateY(-4px); border-color: #e94560; }
.movie-poster { height: 140px; background: #0f0f1a; overflow: hidden; }
.movie-poster img { width: 100%; height: 100%; object-fit: cover; }
.movie-info { padding: 1rem; }
.movie-info h3 { font-size: 1rem; margin-bottom: 0.4rem; }
.genre { font-size: 0.8rem; color: #e94560; margin-bottom: 0.2rem; }
.director { font-size: 0.8rem; color: #aaa; margin-bottom: 0.6rem; }
.meta { display: flex; justify-content: space-between; font-size: 0.85rem; }
.rating { color: #f5a623; }
.duration { color: #aaa; }
.empty { text-align: center; color: #aaa; padding: 3rem; }
</style>
