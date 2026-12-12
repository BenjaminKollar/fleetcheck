<template>
  <div style="padding: 20px; font-family: sans-serif;">
    <h2>Panel de Control - Flota</h2>
    <button @click="logout" style="margin-bottom: 20px; background: #ff4d4d; color: white; border: none; padding: 8px 12px; cursor: pointer;">Cerrar Sesión</button>
    
    <h3>Mantenciones Registradas:</h3>
    <ul>
      <li v-for="mantencion in mantenciones" :key="mantencion.id">
        <strong>{{ mantencion.tipo }}</strong> - Vence: {{ mantencion.fechaVencimiento }}
      </li>
    </ul>
    <p v-if="mantenciones.length === 0">No hay mantenciones en la base de datos.</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const mantenciones = ref([]);
const router = useRouter();

onMounted(async () => {
  try {
    const response = await api.get('/mantenciones');
    mantenciones.value = response.data;
  } catch (error) {
    console.error("Error al cargar datos", error);
    if (error.response?.status === 403 || error.response?.status === 401) {
      logout();
    }
  }
});

const logout = () => {
  localStorage.removeItem('token');
  router.push('/login');
};
</script>