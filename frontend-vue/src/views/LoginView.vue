<template>
  <div class="login-container">
    <h2>Iniciar Sesión - FleetCheck</h2>
    
    <div class="form-group">
      <label>Email:</label>
      <input v-model="email" type="email" required />
    </div>
    <div class="form-group">
      <label>Contraseña:</label>
      <input v-model="password" type="password" required @keyup.enter="handleLogin" />
    </div>
    
    <button type="button" @click="handleLogin" class="btn-login">Entrar</button>

    <div class="forgot-password-container">
      <a href="#" @click.prevent="handleRecuperarPassword" class="forgot-link">
        ¿Olvidaste tu contraseña?
      </a>
    </div>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="mensajeExito" class="success">{{ mensajeExito }}</p>
    
    <div class="change-link">
      <router-link to="/cambiar-password">¿Ya tienes un código? Cambiar contraseña</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const email = ref('');
const password = ref('');
const error = ref('');
const mensajeExito = ref('');
const router = useRouter();

const handleLogin = async () => {
  try {
    error.value = '';
    mensajeExito.value = '';
    localStorage.removeItem('token');
    
    const response = await api.post('/auth/login', {
      email: email.value,
      password: password.value
    });
    
    localStorage.setItem('token', response.data.token);
    router.push('/');
  } catch (err) {
    console.error(err);
    if (err.code === 'ERR_NETWORK') {
      error.value = 'Error de conexión. ¿El backend está encendido?';
    } else if (err.response && err.response.status === 401) {
      error.value = 'Credenciales incorrectas.';
    } else {
      error.value = 'Error en el servidor.';
    }
  }
};

const handleRecuperarPassword = async () => {
  if (!email.value) {
    error.value = 'Por favor, ingresa tu correo primero';
    return;
  }
  try {
    error.value = '';
    await api.post('/auth/recuperar-password', {
      email: email.value
    });
    // ✅ REDIRECCIÓN AUTOMÁTICA a la pantalla de cambio de contraseña
    // Pasamos el email por query param para mostrarlo en la siguiente pantalla
    router.push({
      path: '/cambiar-password',
      query: { email: email.value }
    });
  } catch (err) {
    console.error(err);
    error.value = 'Error al solicitar la recuperación.';
  }
};
</script>

<style scoped>
.login-container { max-width: 350px; margin: 50px auto; padding: 20px; border: 1px solid #ccc; border-radius: 8px; font-family: sans-serif; }
.form-group { margin-bottom: 15px; }
input { width: 100%; padding: 8px; margin-top: 5px; box-sizing: border-box; }
.btn-login { width: 100%; padding: 10px; background: #42b983; color: white; border: none; cursor: pointer; font-weight: bold; border-radius: 4px; }
.error { color: red; font-size: 14px; margin-top: 10px; }
.success { color: #42b983; font-size: 14px; margin-top: 10px; font-weight: bold; }
.forgot-password-container { text-align: center; margin-top: 15px; }
.forgot-link { color: #007bff; text-decoration: none; font-size: 14px; }
.forgot-link:hover { text-decoration: underline; }
.change-link { text-align: center; margin-top: 15px; }
.change-link a { color: #42b983; font-weight: bold; font-size: 13px; }
.change-link a:hover { text-decoration: underline; }
</style>