<template>
  <div id="app">
    <nav class="navbar">
      <router-link to="/" class="brand">🎬 CineMax</router-link>
      <div class="nav-links">
        <router-link to="/movies">Films</router-link>
        <template v-if="authStore.isAuthenticated">
          <router-link to="/my-reservations">Mes réservations</router-link>
          <span class="username">{{ authStore.username }}</span>
          <button class="btn-logout" @click="authStore.logout">Déconnexion</button>
        </template>
        <template v-else>
          <router-link to="/login">Connexion</router-link>
          <router-link to="/register">Inscription</router-link>
        </template>
      </div>
    </nav>

    <main class="container">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useAuthStore } from './stores/auth.js'
const authStore = useAuthStore()
</script>

<style>
* { box-sizing: border-box; margin: 0; padding: 0; }

body {
  font-family: 'Segoe UI', sans-serif;
  background: #0f0f1a;
  color: #e0e0e0;
  min-height: 100vh;
}

.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1rem 2rem;
  background: #1a1a2e;
  border-bottom: 1px solid #e94560;
}

.brand {
  font-size: 1.5rem;
  font-weight: 700;
  color: #e94560;
  text-decoration: none;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.nav-links a {
  color: #e0e0e0;
  text-decoration: none;
  transition: color 0.2s;
}

.nav-links a:hover, .nav-links a.router-link-active {
  color: #e94560;
}

.username {
  color: #e94560;
  font-weight: 600;
}

.btn-logout {
  background: transparent;
  border: 1px solid #e94560;
  color: #e94560;
  padding: 0.3rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-logout:hover {
  background: #e94560;
  color: white;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
}
</style>
