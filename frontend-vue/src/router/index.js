import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/LoginView.vue';
import HomeView from '../views/HomeView.vue';
import CambiarPasswordView from '../views/CambiarPasswordView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: LoginView },
    { path: '/cambiar-password', name: 'cambiar-password', component: CambiarPasswordView },
    { 
      path: '/', 
      name: 'home', 
      component: HomeView,
      meta: { requiresAuth: true }
    }
  ]
});

router.beforeEach((to, from) => {
  const token = localStorage.getItem('token');
  
  if (to.meta.requiresAuth && !token) {
    return '/login';
  } else if ((to.path === '/login' || to.path === '/cambiar-password') && token) {
    return '/';
  }
});

export default router;