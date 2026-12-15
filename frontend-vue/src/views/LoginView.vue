
<template>
  <div class="login-container">
    <h2>Iniciar Sesión - FleetCheck</h2>

    <div class="form-group">
      <label>Email:</label>
      <input
        v-model="email"
        type="email"
        required
        @keyup.enter="handleLogin"
      />
    </div>

    <div class="form-group">
      <label>Contraseña:</label>
      <input
        v-model="password"
        type="password"
        required
        @keyup.enter="handleLogin"
      />
    </div>

    <button
      type="button"
      @click="handleLogin"
      class="btn-login"
    >
      Entrar
    </button>

    <div class="forgot-password-container">
      <a
        href="#"
        @click.prevent="handleRecuperarPassword"
        class="forgot-link"
      >
        ¿Olvidaste tu contraseña?
      </a>
    </div>

    <p v-if="error" class="error">{{ error }}</p>

    <div class="change-link">
      <router-link to="/cambiar-password">
        ¿Ya tienes un código? Cambiar contraseña
      </router-link>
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
const router = useRouter();

const handleLogin = async () => {
  error.value = '';

  if (!email.value.trim() || !password.value) {
    error.value = 'Debes ingresar tu correo y contraseña.';
    return;
  }

  try {
    localStorage.removeItem('token');

    const response = await api.post('/auth/login', {
      email: email.value.trim(),
      password: password.value
    });

    if (response.data && response.data.token) {
      localStorage.setItem('token', response.data.token);
      password.value = '';
      router.push('/');
    } else {
      error.value = 'No fue posible iniciar sesión.';
    }
  } catch (err) {
    if (err.code === 'ERR_NETWORK') {
      error.value = 'Error de conexión con el servidor.';
    } else if (err.response?.status === 401) {
      error.value = 'Credenciales incorrectas (401).';
    } else if (err.response?.status === 403) {
      error.value = 'Acceso denegado (403).';
    } else if (err.response?.status === 500) {
      error.value = 'Error interno del servidor (500).';
    } else {
      error.value = 'No fue posible iniciar sesión.';
    }
  }
};

const handleRecuperarPassword = async () => {
  error.value = '';

  if (!email.value.trim()) {
    error.value = 'Por favor, ingresa tu correo primero.';
    return;
  }

  try {
    await api.post('/auth/recuperar-password', {
      email: email.value.trim()
    });

    router.push({
      path: '/cambiar-password',
      query: { email: email.value.trim() }
    });
  } catch {
    error.value = 'Error al solicitar la recuperación.';
  }
};
</script>

<style scoped>
.login-container {
  max-width: 350px;
  margin: 50px auto;
  padding: 20px;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-family: sans-serif;
}

.form-group {
  margin-bottom: 15px;
}

input {
  width: 100%;
  padding: 8px;
  margin-top: 5px;
  box-sizing: border-box;
}

.btn-login {
  width: 100%;
  padding: 10px;
  background: #42b983;
  color: white;
  border: none;
  cursor: pointer;
  font-weight: bold;
  border-radius: 4px;
}

.error {
  color: red;
  font-size: 14px;
  margin-top: 10px;
}

.forgot-password-container {
  text-align: center;
  margin-top: 15px;
}

.forgot-link {
  color: #007bff;
  text-decoration: none;
  font-size: 14px;
}

.forgot-link:hover {
  text-decoration: underline;
}

.change-link {
  text-align: center;
  margin-top: 15px;
}

.change-link a {
  color: #42b983;
  font-weight: bold;
  font-size: 13px;
}

.change-link a:hover {
  text-decoration: underline;
}
</style>
