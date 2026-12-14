<template>
  <div class="change-password-container">
    <h2>Cambiar Contraseña - FleetCheck</h2>
    
    <!-- ✅ Mensaje contextual: le dice al usuario a qué correo se envió el código -->
    <div v-if="emailEnviado" class="info-box">
      <p class="info-title">📧 Código enviado</p>
      <p class="info-text">
        Hemos enviado un código de recuperación a <strong>{{ emailEnviado }}</strong>.
        Revisa tu bandeja de entrada y pega el código aquí abajo.
      </p>
    </div>
    <div v-else class="info-box">
      <p class="info-text">
        Ingresa el código que recibiste en tu correo y tu nueva contraseña.
      </p>
    </div>
    
    <div class="form-group">
      <label>Código de recuperación:</label>
      <input v-model="token" type="text" required placeholder="Pega aquí el código del correo" />
    </div>
    <div class="form-group">
      <label>Nueva contraseña:</label>
      <input v-model="nuevaPassword" type="password" required minlength="6" />
    </div>
    <div class="form-group">
      <label>Confirmar contraseña:</label>
      <input v-model="confirmarPassword" type="password" required minlength="6" />
    </div>
    
    <button type="button" @click="handleCambiar" class="btn-submit">Cambiar Contraseña</button>
    
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="mensajeExito" class="success">{{ mensajeExito }}</p>
    
    <div class="links">
      <router-link to="/login">← Volver al inicio de sesión</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import api from '../services/api';

const token = ref('');
const nuevaPassword = ref('');
const confirmarPassword = ref('');
const error = ref('');
const mensajeExito = ref('');
const emailEnviado = ref('');
const router = useRouter();
const route = useRoute();

onMounted(() => {
  // ✅ Leemos el email que viene por query param desde LoginView
  if (route.query.email) {
    emailEnviado.value = route.query.email;
  }
});

const handleCambiar = async () => {
  error.value = '';
  mensajeExito.value = '';

  if (!token.value || !token.value.trim()) {
    error.value = 'Por favor, ingresa el código de recuperación.';
    return;
  }
  if (nuevaPassword.value !== confirmarPassword.value) {
    error.value = 'Las contraseñas no coinciden.';
    return;
  }
  if (nuevaPassword.value.length < 6) {
    error.value = 'La contraseña debe tener al menos 6 caracteres.';
    return;
  }

  try {
    const response = await api.post('/auth/cambiar-password', {
      token: token.value.trim(),
      nuevaPassword: nuevaPassword.value
    });
    mensajeExito.value = response.data.mensaje + ' Redirigiendo al login...';
    setTimeout(() => router.push('/login'), 2000);
  } catch (err) {
    console.error(err);
    if (err.response && err.response.data && err.response.data.error) {
      error.value = err.response.data.error;
    } else {
      error.value = 'Error al cambiar la contraseña. Verifica el código.';
    }
  }
};
</script>

<style scoped>
.change-password-container { max-width: 420px; margin: 50px auto; padding: 20px; border: 1px solid #ccc; border-radius: 8px; font-family: sans-serif; }
.info-box { background: #e8f5f0; border-left: 4px solid #42b983; padding: 12px; border-radius: 4px; margin-bottom: 20px; }
.info-title { margin: 0 0 6px 0; font-weight: bold; color: #2c7a5a; font-size: 14px; }
.info-text { margin: 0; font-size: 13px; color: #333; line-height: 1.5; }
.form-group { margin-bottom: 15px; }
input { width: 100%; padding: 8px; margin-top: 5px; box-sizing: border-box; }
.btn-submit { width: 100%; padding: 10px; background: #42b983; color: white; border: none; cursor: pointer; font-weight: bold; border-radius: 4px; }
.error { color: red; font-size: 14px; margin-top: 10px; }
.success { color: #42b983; font-size: 14px; margin-top: 10px; font-weight: bold; }
.links { text-align: center; margin-top: 15px; }
.links a { color: #007bff; text-decoration: none; font-size: 14px; }
.links a:hover { text-decoration: underline; }
</style>