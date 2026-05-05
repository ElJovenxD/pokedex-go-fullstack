<script setup>
import { ref, onMounted, watch } from 'vue'
import { Search, Sparkles, Sword, Shield, Heart, ChevronLeft, ChevronRight, Hash, BookOpen, Radar } from 'lucide-vue-next'
const raids = ref([])
const busqueda = ref('')
const filtroTipo = ref('')
const cargando = ref(true)
const mostrarModalTipos = ref(false)

// Paginación controlada por el backend
const paginaActual = ref(1) 
const totalPaginas = ref(1)
const ordenarPor = ref('pokedexNumero')
const ordenDireccion = ref('asc')

// Función central para ir al servidor
const cargarDatos = async () => {
  cargando.value = true;
  try {
    // ¡LA URL DEFINITIVA! Ahora manda sortBy y sortDir a Java
    const url = `http://localhost:8081/api/raids?page=${paginaActual.value - 1}&size=20&busqueda=${busqueda.value}&tipo=${filtroTipo.value}&sortBy=${ordenarPor.value}&sortDir=${ordenDireccion.value}`;
    
    const respuesta = await fetch(url);
    const datosPaginados = await respuesta.json();
    raids.value = datosPaginados.content.map(raid => ({ ...raid, mostrarShiny: false }));
    totalPaginas.value = datosPaginados.totalPages;
  } catch (error) {
    console.error("Error al conectar con el servidor:", error);
  } finally {
    cargando.value = false;
  }
}

// Arrancamos la primera vez (¡Sin el .sort!)
onMounted(() => {
  cargarDatos();
})

// Si el usuario escribe o cambia el tipo, regresamos a la página 1 y buscamos de nuevo
watch([busqueda, filtroTipo, ordenarPor], () => {
  // Truco UX Inteligente: Si elige Pokedex va hacia arriba. Si elige stats, va hacia abajo (los más fuertes primero)
  ordenDireccion.value = ordenarPor.value === 'pokedexNumero' ? 'asc' : 'desc';
  
  paginaActual.value = 1;
  cargarDatos();
})

const cambiarPagina = (delta) => {
  paginaActual.value += delta;
  cargarDatos();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

const toggleShiny = (raid) => { raid.mostrarShiny = !raid.mostrarShiny; }

const obtenerClaseTipo = (tipoString) => {
  const tipoPrincipal = tipoString.split(',')[0].trim();
  return `tipo-${tipoPrincipal}`;
}
</script>

<template>
  <main class="app-container">
    <header class="header-futurista">
      <h1>SISTEMA POKÉDEX <span class="accent">GO</span></h1>
      <p class="subtitle">Base de Datos de Incursiones</p>
    </header>
    
    <div class="controles-container">
      <div class="input-wrapper">
        <Search class="icono-input" :size="20" />
        <input type="text" v-model="busqueda" placeholder="Buscar por nombre o ID..." class="buscador" @input="paginaActual = 1" />
      </div>
      
      <select v-model="filtroTipo" class="filtro-select" @change="paginaActual = 1">
        <option value="">Todos los Tipos</option>
        <option value="normal">Normal</option>
        <option value="fire">Fuego</option>
        <option value="water">Agua</option>
        <option value="grass">Planta</option>
        <option value="electric">Eléctrico</option>
        <option value="ice">Hielo</option>
        <option value="fighting">Lucha</option>
        <option value="poison">Veneno</option>
        <option value="ground">Tierra</option>
        <option value="flying">Volador</option>
        <option value="psychic">Psíquico</option>
        <option value="bug">Bicho</option>
        <option value="rock">Roca</option>
        <option value="ghost">Fantasma</option>
        <option value="dragon">Dragón</option>
        <option value="dark">Siniestro</option>
        <option value="steel">Acero</option>
        <option value="fairy">Hada</option>
      </select>
      <select v-model="ordenarPor" class="filtro-select">
        <option value="pokedexNumero">Ordenar: # Pokédex</option>
        <option value="cpMax">Ordenar: Mayor CP</option>
        <option value="ataqueBase">Ordenar: Más Ataque</option>
        <option value="defensaBase">Ordenar: Más Defensa</option>
        <option value="hpBase">Ordenar: Más Salud (HP)</option>
      </select>
      <button @click="mostrarModalTipos = true" class="btn-secundario">
        <BookOpen :size="18" /> VER DEBILIDADES
      </button>
    </div>
    
    <div v-if="cargando" class="cargando-container">
      <div class="spinner-futurista"></div>
      <p>ESTABLECIENDO CONEXIÓN CON EL SERVIDOR...</p>
    </div>

    <div v-else-if="raids.length === 0" class="empty-state">
      <Radar :size="80" class="icono-radar" />
      <h2>SIN SEÑAL EN EL RADAR</h2>
      <p>No se detectaron formas de vida que coincidan con los parámetros de búsqueda.</p>
    </div>

    <div v-else>
      <div class="grid-raids">
        <div v-for="raid in raids" :key="raid.id" class="tarjeta-glass">
          
          <div class="tarjeta-header">
            <div class="id-badge">
              <Hash :size="14" />{{ raid.pokedexNumero }}
            </div>
            <button @click="toggleShiny(raid)" class="btn-shiny" :class="{ activo: raid.mostrarShiny }" :disabled="!raid.shinyDisponible" :title="raid.shinyDisponible ? 'Ver Shiny' : 'Shiny no disponible'">
              <Sparkles :size="18" />
            </button>
          </div>

          <div class="imagen-container">
            <img :src="raid.mostrarShiny ? raid.imagenShinyUrl : raid.imagenUrl" class="foto-pokemon" />
            <h2 class="pokemon-nombre">{{ raid.nombre }}</h2>
          </div>
          
          <div class="insignias">
            <span class="insignia" :class="obtenerClaseTipo(raid.tipo)">{{ raid.tipo.toUpperCase() }}</span>
            <span class="insignia clima-badge">{{ raid.climaPotenciador.toUpperCase() }}</span>
          </div>

          <!-- Stats Profesionales -->
          <div class="stats-grid">
            <div class="stat-item">
              <Sword :size="16" class="stat-icon atk" />
              <span>{{ raid.ataqueBase }}</span>
            </div>
            <div class="stat-item">
              <Shield :size="16" class="stat-icon def" />
              <span>{{ raid.defensaBase }}</span>
            </div>
            <div class="stat-item">
              <Heart :size="16" class="stat-icon hp" />
              <span>{{ raid.hpBase }}</span>
            </div>
          </div>

          <div class="cp-container">
            <div class="cp-box">
              <span class="cp-label">MÁX CP (LVL 20)</span>
              <span class="cp-valor">{{ raid.cpMax }}</span>
            </div>
            <div class="cp-box boost">
              <span class="cp-label">CLIMA BOOST (LVL 25)</span>
              <span class="cp-valor clima-texto">{{ raid.cpMaxClima }}</span>
            </div>
          </div>

          <div class="moveset-tech">
            <div class="move-row">
              <span class="move-type">RÁPIDO</span>
              <span class="move-name">{{ raid.ataquesRapidos }}</span>
            </div>
            <div class="move-row">
              <span class="move-type">CARGADO</span>
              <span class="move-name">{{ raid.ataquesCargados }}</span>
            </div>
            <!-- LA DEBILIDAD RECUPERADA -->
          <div class="debilidad-tech">
            <span class="debilidad-label">DEBILIDAD AL DAÑO</span>
            <span class="debilidad-valor">{{ raid.debilidadPrincipal }}</span>
          </div>
          </div>
          

        </div>
      </div>

      <div class="paginacion-container">
        <button @click="cambiarPagina(-1)" :disabled="paginaActual === 1" class="btn-paginacion">
          <ChevronLeft :size="20" /> ANTERIOR
        </button>
        <span class="paginacion-texto">PÁG. {{ paginaActual }} / {{ totalPaginas }}</span>
        <button @click="cambiarPagina(1)" :disabled="paginaActual === totalPaginas" class="btn-paginacion">
          SIGUIENTE <ChevronRight :size="20" />
        </button>
      </div>
    </div>
    <!-- MODAL TABLA DE TIPOS -->
    <div v-if="mostrarModalTipos" class="modal-overlay" @click="mostrarModalTipos = false">
      <div class="modal-content" @click.stop>
        <h2><BookOpen :size="24" /> TABLA DE EFECTIVIDAD</h2>
       <div class="tabla-grid">
          <div class="tipo-fila">
            <span class="insignia principal tipo-normal">NORMAL</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-fighting">LUCHA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-fire">FUEGO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-water">AGUA</span> <span class="insignia tipo-ground">TIERRA</span> <span class="insignia tipo-rock">ROCA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-water">AGUA</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-grass">PLANTA</span> <span class="insignia tipo-electric">ELÉCTRICO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-grass">PLANTA</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-fire">FUEGO</span> <span class="insignia tipo-ice">HIELO</span> <span class="insignia tipo-poison">VENENO</span> <span class="insignia tipo-flying">VOLADOR</span> <span class="insignia tipo-bug">BICHO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-electric">ELÉCTRICO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-ground">TIERRA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-ice">HIELO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-fire">FUEGO</span> <span class="insignia tipo-fighting">LUCHA</span> <span class="insignia tipo-rock">ROCA</span> <span class="insignia tipo-steel">ACERO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-fighting">LUCHA</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-flying">VOLADOR</span> <span class="insignia tipo-psychic">PSÍQUICO</span> <span class="insignia tipo-fairy">HADA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-poison">VENENO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-ground">TIERRA</span> <span class="insignia tipo-psychic">PSÍQUICO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-ground">TIERRA</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-water">AGUA</span> <span class="insignia tipo-grass">PLANTA</span> <span class="insignia tipo-ice">HIELO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-flying">VOLADOR</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-electric">ELÉCTRICO</span> <span class="insignia tipo-ice">HIELO</span> <span class="insignia tipo-rock">ROCA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-psychic">PSÍQUICO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-bug">BICHO</span> <span class="insignia tipo-ghost">FANTASMA</span> <span class="insignia tipo-dark">SINIESTRO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-bug">BICHO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-fire">FUEGO</span> <span class="insignia tipo-flying">VOLADOR</span> <span class="insignia tipo-rock">ROCA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-rock">ROCA</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-water">AGUA</span> <span class="insignia tipo-grass">PLANTA</span> <span class="insignia tipo-fighting">LUCHA</span> <span class="insignia tipo-ground">TIERRA</span> <span class="insignia tipo-steel">ACERO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-ghost">FANTASMA</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-ghost">FANTASMA</span> <span class="insignia tipo-dark">SINIESTRO</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-dragon">DRAGÓN</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-ice">HIELO</span> <span class="insignia tipo-dragon">DRAGÓN</span> <span class="insignia tipo-fairy">HADA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-dark">SINIESTRO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-fighting">LUCHA</span> <span class="insignia tipo-bug">BICHO</span> <span class="insignia tipo-fairy">HADA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-steel">ACERO</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-fire">FUEGO</span> <span class="insignia tipo-fighting">LUCHA</span> <span class="insignia tipo-ground">TIERRA</span></div>
          </div>
          <div class="tipo-fila">
            <span class="insignia principal tipo-fairy">HADA</span> 
            <span class="texto-debil">Débil a:</span>
            <div class="grupo-insignias"><span class="insignia tipo-poison">VENENO</span> <span class="insignia tipo-steel">ACERO</span></div>
          </div>
        </div>
        <button @click="mostrarModalTipos = false" class="btn-cerrar-modal">CERRAR ESCÁNER</button>
      </div>
    </div>
  </main>
</template>

<style scoped>
/* Tipografía tecnológica */
@import url('https://fonts.googleapis.com/css2?family=Rajdhani:wght@400;600;700&display=swap');

.app-container {
  font-family: 'Rajdhani', sans-serif;
  background: radial-gradient(circle at top, #1a1e29, #0d1017);
  min-height: 100vh;
  color: #e2e8f0;
  padding: 40px 20px;
}

.header-futurista {
  text-align: center;
  margin-bottom: 40px;
}

.header-futurista h1 {
  font-size: 3.5rem;
  font-weight: 700;
  letter-spacing: 4px;
  margin: 0;
  text-shadow: 0 0 20px rgba(56, 189, 248, 0.3);
}

.accent {
  color: #38bdf8;
}

.subtitle {
  color: #94a3b8;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.controles-container {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.input-wrapper {
  position: relative;
  width: 100%;
  max-width: 400px;
}

.icono-input {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #64748b;
}

.buscador, .filtro-select {
  width: 100%;
  background: rgba(30, 41, 59, 0.7);
  border: 1px solid #334155;
  color: white;
  padding: 12px 15px 12px 45px;
  border-radius: 8px;
  font-family: 'Rajdhani', sans-serif;
  font-size: 1.1rem;
  outline: none;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.filtro-select {
  max-width: 200px;
  padding: 12px 15px;
}

.buscador:focus, .filtro-select:focus {
  border-color: #38bdf8;
  box-shadow: 0 0 15px rgba(56, 189, 248, 0.2);
}

.grid-raids {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 25px;
  max-width: 1400px;
  margin: 0 auto;
}

/* Glassmorphism Profesional */
.tarjeta-glass {
  background: rgba(30, 41, 59, 0.4);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease, border-color 0.3s ease;
  display: flex;
  flex-direction: column;
}

.tarjeta-glass:hover {
  transform: translateY(-5px);
  border-color: rgba(56, 189, 248, 0.3);
}

.tarjeta-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.id-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(0, 0, 0, 0.3);
  padding: 4px 10px;
  border-radius: 20px;
  font-weight: 700;
  color: #94a3b8;
}

.btn-shiny {
  background: none;
  border: none;
  color: #475569;
  cursor: pointer;
  transition: all 0.3s ease;
  padding: 5px;
}

.btn-shiny:hover:not(:disabled) {
  color: #fbbf24;
  filter: drop-shadow(0 0 8px rgba(251, 191, 36, 0.6));
}

.btn-shiny.activo {
  color: #fbbf24;
}

.btn-shiny:disabled {
  opacity: 0.2;
  cursor: not-allowed;
}

.imagen-container {
  text-align: center;
  margin-bottom: 15px;
}

.foto-pokemon {
  width: 140px;
  height: 140px;
  object-fit: contain;
  filter: drop-shadow(0 10px 15px rgba(0,0,0,0.4));
}

.pokemon-nombre {
  margin: 10px 0 0;
  font-size: 1.8rem;
  font-weight: 700;
  letter-spacing: 1px;
}

.insignias {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 20px;
}

.insignia {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 0.9rem;
  font-weight: 700;
  letter-spacing: 1px;
}

.clima-badge {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

/* Colores de Tipos */
.tipo-grass { background: #16a34a; color: white; }
.tipo-fire { background: #dc2626; color: white; }
.tipo-water { background: #2563eb; color: white; }
.tipo-bug { background: #84cc16; color: black; }
.tipo-normal { background: #64748b; color: white; }
.tipo-poison { background: #9333ea; color: white; }
.tipo-electric { background: #eab308; color: black; }
.tipo-psychic { background: #ec4899; color: white; }

.stats-grid {
  display: flex;
  justify-content: space-around;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 10px;
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 1.2rem;
  font-weight: 700;
}

.stat-icon.atk { color: #ef4444; }
.stat-icon.def { color: #3b82f6; }
.stat-icon.hp { color: #22c55e; }

.cp-container {
  display: flex;
  background: linear-gradient(90deg, rgba(56,189,248,0.1) 0%, rgba(56,189,248,0.05) 100%);
  border: 1px solid rgba(56, 189, 248, 0.2);
  border-radius: 8px;
  margin-bottom: 20px;
}

.cp-box {
  flex: 1;
  text-align: center;
  padding: 10px;
}

.cp-box.boost {
  border-left: 1px solid rgba(56, 189, 248, 0.2);
}

.cp-label {
  display: block;
  font-size: 0.75rem;
  color: #94a3b8;
  margin-bottom: 2px;
}

.cp-valor {
  font-size: 1.5rem;
  font-weight: 700;
}

.clima-texto {
  color: #38bdf8;
  text-shadow: 0 0 10px rgba(56, 189, 248, 0.4);
}

.moveset-tech {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  padding: 12px;
  margin-top: auto;
}

.move-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 0.9rem;
}

.move-row:last-child { margin-bottom: 0; }

.move-type {
  color: #64748b;
  font-weight: 700;
}

.move-name {
  color: #f8fafc;
  text-align: right;
}

.paginacion-container {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 50px;
}

.btn-paginacion {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #38bdf8;
  color: #0f172a;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 700;
  font-family: 'Rajdhani', sans-serif;
  font-size: 1.1rem;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-paginacion:hover:not(:disabled) {
  background: #7dd3fc;
  box-shadow: 0 0 15px rgba(56, 189, 248, 0.4);
}

.btn-paginacion:disabled {
  background: #334155;
  color: #64748b;
  cursor: not-allowed;
}

.paginacion-texto {
  font-size: 1.2rem;
  font-weight: 700;
  letter-spacing: 2px;
}

.spinner-futurista {
  width: 60px;
  height: 60px;
  border: 3px solid rgba(56, 189, 248, 0.1);
  border-top-color: #38bdf8;
  border-radius: 50%;
  margin: 0 auto 20px;
  animation: spin 1s linear infinite;
  box-shadow: 0 0 20px rgba(56, 189, 248, 0.2);
}
/* Estilos para las Debilidades */
.debilidad-tech {
  margin-top: 15px;
  padding-top: 12px;
  border-top: 1px dashed rgba(255, 255, 255, 0.1);
  text-align: center;
}

.debilidad-label {
  display: block;
  font-size: 0.75rem;
  color: #ef4444; /* Rojo alerta tecnológico */
  font-weight: 700;
  letter-spacing: 2px;
  margin-bottom: 4px;
}

.debilidad-valor {
  font-size: 0.95rem;
  color: #cbd5e1;
  line-height: 1.4;
}

/* Colores de los 18 Tipos Oficiales */
.tipo-normal { background: #64748b; color: white; } 
.tipo-fire { background: #ef4444; color: white; } 
.tipo-water { background: #3b82f6; color: white; } 
.tipo-grass { background: #22c55e; color: white; } 
.tipo-electric { background: #eab308; color: black; } 
.tipo-ice { background: #38bdf8; color: black; } 
.tipo-fighting { background: #b91c1c; color: white; } 
.tipo-poison { background: #9333ea; color: white; } 
.tipo-ground { background: #d97706; color: white; } 
.tipo-flying { background: #818cf8; color: white; } 
.tipo-psychic { background: #ec4899; color: white; } 
.tipo-bug { background: #84cc16; color: black; } 
.tipo-rock { background: #a16207; color: white; } 
.tipo-ghost { background: #4f46e5; color: white; } 
.tipo-dragon { background: #4338ca; color: white; } 
.tipo-dark { background: #334155; color: white; } 
.tipo-steel { background: #94a3b8; color: black; } 
.tipo-fairy { background: #f472b6; color: black; }

/* Botón secundario */
.btn-secundario {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(56, 189, 248, 0.1);
  color: #38bdf8;
  border: 1px solid rgba(56, 189, 248, 0.3);
  padding: 10px 20px;
  border-radius: 8px;
  font-family: 'Rajdhani', sans-serif;
  font-weight: 700;
  font-size: 1.1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}
.btn-secundario:hover {
  background: rgba(56, 189, 248, 0.2);
  box-shadow: 0 0 15px rgba(56, 189, 248, 0.2);
}

/* Modal Futurista */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(13, 16, 23, 0.85);
  backdrop-filter: blur(8px);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: rgba(30, 41, 59, 0.95);
  border: 1px solid rgba(56, 189, 248, 0.3);
  box-shadow: 0 0 40px rgba(0, 0, 0, 0.5);
  border-radius: 16px;
  padding: 30px;
  max-width: 600px;
  width: 90%;
  max-height: 85vh;
  overflow-y: auto;
}

.modal-content h2 {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #38bdf8;
  margin-top: 0;
  border-bottom: 1px dashed rgba(56, 189, 248, 0.3);
  padding-bottom: 15px;
  margin-bottom: 20px;
}

.tabla-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tipo-fila {
  display: flex;
  align-items: center;
  gap: 15px;
  background: rgba(0, 0, 0, 0.2);
  padding: 10px;
  border-radius: 8px;
  font-size: 1.1rem;
  color: #cbd5e1;
}

.tipo-fila .insignia {
  min-width: 100px;
  text-align: center;
}

.btn-cerrar-modal {
  width: 100%;
  margin-top: 25px;
  padding: 12px;
  background: #ef4444;
  color: white;
  border: none;
  border-radius: 8px;
  font-family: 'Rajdhani', sans-serif;
  font-weight: 700;
  font-size: 1.2rem;
  cursor: pointer;
  transition: background 0.3s;
}
.btn-cerrar-modal:hover {
  background: #dc2626;
  box-shadow: 0 0 15px rgba(239, 68, 68, 0.4);
}
/* AJUSTES PARA EL MODAL DE TIPOS VISUALES */
.tipo-fila {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(0, 0, 0, 0.2);
  padding: 12px;
  border-radius: 8px;
  flex-wrap: wrap; /* Si la pantalla es pequeña, baja a la siguiente línea */
}

.tipo-fila .insignia.principal {
  min-width: 100px;
  text-align: center;
  font-size: 1rem;
}

.texto-debil {
  color: #94a3b8;
  font-size: 0.85rem;
  text-transform: uppercase;
  letter-spacing: 1px;
  min-width: 70px;
}

.grupo-insignias {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.grupo-insignias .insignia {
  font-size: 0.8rem;
  padding: 3px 10px;
  box-shadow: 0 2px 5px rgba(0,0,0,0.3); /* Un poco de sombra para que resalten */
}
/* ESTILOS DEL ESTADO VACÍO */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #64748b;
  background: rgba(30, 41, 59, 0.3);
  border: 1px dashed rgba(56, 189, 248, 0.3);
  border-radius: 16px;
  max-width: 600px;
  margin: 0 auto;
}

.icono-radar {
  color: #ef4444; /* Rojo alerta */
  margin-bottom: 20px;
  animation: pulse 2s infinite;
}

.empty-state h2 {
  color: #e2e8f0;
  letter-spacing: 2px;
  margin-bottom: 10px;
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.5; filter: drop-shadow(0 0 15px rgba(239, 68, 68, 0.8)); }
  100% { transform: scale(1); opacity: 1; }
}

/* =========================================
   DISEÑO RESPONSIVO (MAGIA PARA CELULARES) 
   ========================================= */
@media (max-width: 768px) {
  .header-futurista h1 {
    font-size: 2.2rem; /* Achicamos el título gigante */
    letter-spacing: 2px;
  }
  
  .controles-container {
    flex-direction: column; /* Apilamos los controles uno sobre otro */
    align-items: stretch;
  }
  
  .filtro-select, .btn-secundario, .input-wrapper {
    max-width: 100%;
    width: 100%;
    justify-content: center;
  }
  
  .grid-raids {
    grid-template-columns: 1fr; /* Forzamos una sola columna para las tarjetas */
  }
  
  .modal-content {
    padding: 15px;
    width: 95%;
  }

  .tipo-fila {
    flex-direction: column; /* Apilamos la tabla de tipos */
    align-items: flex-start;
    gap: 8px;
  }
  
  .texto-debil {
    margin-top: 5px;
  }
}

@keyframes spin { 
  to { transform: rotate(360deg); } 
}
</style>