<template>
  <div class="home">
    <div class="hero">
      <h1>Bienvenue sur <span>CineMax</span></h1>
      <p>Réservez vos places de cinéma en quelques clics</p>
      <router-link to="/movies" class="btn-primary">Voir les films</router-link>
    </div>
  </div>
</template>

<style scoped>
.hero {
  text-align: center;
  padding: 5rem 2rem;
}
.hero h1 { font-size: 3rem; margin-bottom: 1rem; }
.hero h1 span { color: #e94560; }
.hero p { font-size: 1.2rem; color: #aaa; margin-bottom: 2rem; }
.btn-primary {
  background: #e94560;
  color: white;
  padding: 0.8rem 2rem;
  border-radius: 6px;
  text-decoration: none;
  font-weight: 600;
  transition: background 0.2s;
}
.btn-primary:hover { background: #c73652; }
</style>
