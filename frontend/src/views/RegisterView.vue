<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>Inscription</h2>
      <form @submit.prevent="handleRegister">
        <div class="field">
          <label>Nom d'utilisateur</label>
          <input v-model="username" type="text" required placeholder="john_doe" />
        </div>
        <div class="field">
          <label>Email</label>
          <input v-model="email" type="email" required placeholder="john@example.com" />
        </div>
        <div class="field">
          <label>Mot de passe</label>
          <input v-model="password" type="password" required minlength="6" />
        </div>
        <p v-if="error" class="error">{{ error }}</p>
        <button type="submit" :disabled="loading" class="btn-submit">
          {{ loading ? 'Inscription...' : "S'inscrire" }}
        </button>
      </form>
      <p class="switch">Déjà un compte ? <router-link to="/login">Se connecter</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../stores/auth.js'

const authStore = useAuthStore()
const username  = ref('')
const email     = ref('')
const password  = ref('')
const error     = ref('')
const loading   = ref(false)

async function handleRegister() {
  error.value   = ''
  loading.value = true
  try {
    await authStore.register(username.value, email.value, password.value)
  } catch (e) {
    error.value = e.response?.data?.error ?? "Erreur lors de l'inscription"
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { display: flex; justify-content: center; padding: 4rem 1rem; }
.auth-card {
  background: #1a1a2e;
  border: 1px solid #2a2a4a;
  border-radius: 12px;
  padding: 2.5rem;
  width: 100%;
  max-width: 420px;
}
h2 { margin-bottom: 1.5rem; color: #e94560; }
.field { margin-bottom: 1.2rem; }
.field label { display: block; margin-bottom: 0.4rem; font-size: 0.9rem; color: #aaa; }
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
.error { color: #e94560; margin-bottom: 1rem; font-size: 0.9rem; }
.btn-submit {
  width: 100%;
  padding: 0.8rem;
  background: #e94560;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
}
.btn-submit:hover:not(:disabled) { background: #c73652; }
.btn-submit:disabled { opacity: 0.6; cursor: not-allowed; }
.switch { margin-top: 1.2rem; font-size: 0.9rem; color: #aaa; text-align: center; }
.switch a { color: #e94560; }
</style>
