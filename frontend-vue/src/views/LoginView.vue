<template>
  <div class="login-container">
    <h2>Iniciar Sesión - FleetCheck</h2>
    
    <!-- ✅ ELIMINADO EL <form>. Ahora es un simple div. Es imposible que recargue la página -->
    <div class="form-group">
      <label>Email:</label>
      <input v-model="email" type="email" required @keyup.enter="handleLogin" />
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
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const email = ref('admin@fleetcheck.com');
const password = ref('123456');
const error = ref('');
const mensajeExito = ref('');
const router = useRouter();

const handleLogin = async () => {
  console.log('>>> INICIANDO LOGIN con:', email.value); 
  
  try {
    error.value = '';
    mensajeExito.value = '';
    
    // Limpiamos cualquier token viejo antes de loguear
    localStorage.removeItem('token');
    
    const response = await api.post('/auth/login', {
      email: email.value,
      password: password.value
    });
    
    console.log('>>> RESPUESTA DEL BACKEND:', response.data);
    
    // Verificamos que el token realmente venga
    if (response.data && response.data.token) {
        localStorage.setItem('token', response.data.token);
        console.log('>>> TOKEN GUARDADO, REDIRIGIENDO...');
        router.push('/');
    } else {
        error.value = 'El backend no devolvió un token válido.';
    }

  } catch (err) {
    console.error('>>> ERROR EN LOGIN:', err);
    
    if (err.code === 'ERR_NETWORK') {
      error.value = 'Error de conexión. ¿El backend en IntelliJ está encendido?';
    } else if (err.response && err.response.status === 401) {
      error.value = 'Credenciales incorrectas (401).';
    } else if (err.response && err.response.status === 500) {
      error.value = 'Error interno del servidor (500). Revisa IntelliJ.';
    } else {
      error.value = 'Error en el servidor. Revisa la consola de IntelliJ.';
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
    const response = await api.post('/auth/recuperar-password', {
      email: email.value
    });
    mensajeExito.value = response.data.mensaje;
  } catch (err) {
    console.error(err);
    error.value = 'Error al intentar recuperar la contraseña';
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
</style>