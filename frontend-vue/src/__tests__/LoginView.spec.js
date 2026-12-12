import { mount } from '@vue/test-utils'
import { describe, it, expect } from 'vitest'
import LoginView from '../views/LoginView.vue'

describe('LoginView.vue', () => {
  it('debe renderizar el formulario de login correctamente', () => {
    // Montamos el componente
    const wrapper = mount(LoginView)
    
    // Verificamos que el título sea el correcto
    expect(wrapper.find('h2').text()).toBe('Iniciar Sesión - FleetCheck')
    
    // Verificamos que existan los inputs de email y contraseña
    expect(wrapper.find('input[type="email"]').exists()).toBe(true)
    expect(wrapper.find('input[type="password"]').exists()).toBe(true)
    
    // Verificamos que el botón de entrar exista y tenga el texto correcto
    expect(wrapper.find('button').text()).toBe('Entrar')
  })
})