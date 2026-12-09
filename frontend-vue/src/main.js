import { createApp } from 'vue';
import App from './App.vue';
import router from './router'; // Importante que tenga esta línea

const app = createApp(App);
app.use(router); // Importante que tenga esta línea
app.mount('#app');