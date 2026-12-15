import { mount, flushPromises } from '@vue/test-utils';
import { describe, it, expect, vi, beforeEach } from 'vitest';

// ✅ Mock de vue-router: el componente usa useRoute() y useRouter()
vi.mock('vue-router', () => ({
  useRouter: () => ({ push: vi.fn() }),
  useRoute: () => ({ query: {} })
}));

// ✅ Mock del servicio api: así no hacemos HTTP real en los tests
vi.mock('../services/api', () => ({
  default: {
    post: vi.fn()
  }
}));

import CambiarPasswordView from '../views/CambiarPasswordView.vue';
import api from '../services/api';

describe('CambiarPasswordView.vue', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('debe renderizar el formulario correctamente', () => {
    const wrapper = mount(CambiarPasswordView);

    expect(wrapper.find('h2').text()).toBe('Cambiar Contraseña - FleetCheck');
    expect(wrapper.findAll('input[type="text"]').length).toBe(1);
    expect(wrapper.findAll('input[type="password"]').length).toBe(2);
    expect(wrapper.find('button').text()).toBe('Cambiar Contraseña');
  });

  it('debe mostrar error si el código de recuperación está vacío', async () => {
    const wrapper = mount(CambiarPasswordView);

    await wrapper.find('button').trigger('click');

    expect(wrapper.find('.error').text()).toContain('código de recuperación');
  });

  it('debe mostrar error si las contraseñas no coinciden', async () => {
    const wrapper = mount(CambiarPasswordView);

    await wrapper.find('input[type="text"]').setValue('token-valido');
    const passwordInputs = wrapper.findAll('input[type="password"]');
    await passwordInputs[0].setValue('password1');
    await passwordInputs[1].setValue('password2');

    await wrapper.find('button').trigger('click');

    expect(wrapper.find('.error').text()).toContain('no coinciden');
  });

  it('debe mostrar error si la contraseña es muy corta', async () => {
    const wrapper = mount(CambiarPasswordView);

    await wrapper.find('input[type="text"]').setValue('token-valido');
    const passwordInputs = wrapper.findAll('input[type="password"]');
    await passwordInputs[0].setValue('abc');
    await passwordInputs[1].setValue('abc');

    await wrapper.find('button').trigger('click');

    expect(wrapper.find('.error').text()).toContain('al menos 6');
  });

  it('debe mostrar mensaje de éxito cuando el cambio es exitoso', async () => {
    api.post.mockResolvedValue({
      data: { mensaje: 'Contraseña actualizada correctamente.' }
    });

    const wrapper = mount(CambiarPasswordView);

    await wrapper.find('input[type="text"]').setValue('token-valido');
    const passwordInputs = wrapper.findAll('input[type="password"]');
    await passwordInputs[0].setValue('nuevaClave123');
    await passwordInputs[1].setValue('nuevaClave123');

    await wrapper.find('button').trigger('click');
    await flushPromises();

    expect(wrapper.find('.success').text()).toContain('actualizada');
    expect(api.post).toHaveBeenCalledWith('/auth/cambiar-password', {
      token: 'token-valido',
      nuevaPassword: 'nuevaClave123'
    });
  });
});