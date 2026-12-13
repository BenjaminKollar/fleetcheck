<template>
  <div style="padding: 20px; font-family: sans-serif;">
    <h2>Panel de Control - Flota</h2>
    <button @click="logout" style="margin-bottom: 20px; background: #ff4d4d; color: white; border: none; padding: 8px 12px; cursor: pointer;">Cerrar Sesión</button>
    
    <h3>Vehículos Registrados:</h3>
    <ul>
      <li v-for="vehiculo in vehiculos" :key="vehiculo.id">
        <strong>{{ vehiculo.patente }}</strong> - {{ vehiculo.tipo }} ({{ vehiculo.responsable }})
      </li>
    </ul>
    <p v-if="vehiculos.length === 0">No hay vehículos en la base de datos.</p>
    <p v-if="error" style="color: red;">{{ error }}</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const vehiculos = ref([]);
const error = ref('');
const router = useRouter();

onMounted(async () => {
  console.log('>>> HOMEVIEW MONTADO. Token en localStorage:', localStorage.getItem('token'));
  try {
    const response = await api.get('/vehiculos');
    console.log('>>> RESPUESTA VEHICULOS:', response.data);
    vehiculos.value = response.data;
  } catch (err) {
    console.error(">>> ERROR AL CARGAR VEHICULOS:", err);
    // Si el error es 401, el interceptor de api.js ya hará la redirección.
    // Pero mostramos el error para saber qué pasó.
    error.value = 'Error al cargar los vehículos: ' + (err.response?.status || err.message);
  }
});

const logout = () => {
  localStorage.removeItem('token');
  router.push('/login');
};
</script>