import { mount, flushPromises } from '@vue/test-utils';
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import HomeView from '../views/HomeView.vue';
import DetalleVehiculo from '../components/DetalleVehiculo.vue';
import api from '../services/api';
import { useRouter } from 'vue-router';

vi.mock('../services/api', () => ({
  default: { get: vi.fn(), post: vi.fn(), put: vi.fn() }
}));
vi.mock('vue-router', () => ({ useRouter: vi.fn() }));

const resumen = { totalVehiculos: 2, vigentes: 0, porVencer: 1, vencidos: 0, sinVencimientos: 1 };
const empresas = [{ id: 7, nombre: 'Transportes del Sur' }];
const vehiculos = [
  { id: 1, patente: 'ABCD12', tipo: 'Camioneta', responsable: 'Pablo', empresaId: 7 },
  { id: 2, patente: 'EFGH34', tipo: 'Automovil', responsable: 'Alonso', empresaId: null }
];
const push = vi.fn();
let wrapper;

async function montar() {
  wrapper = mount(HomeView, { global: { stubs: { DetalleVehiculo: true } } });
  await flushPromises();
  return wrapper;
}

async function buscar() {
  await wrapper.get('form.filtros').trigger('submit');
  await flushPromises();
}

async function abrirRegistro(patente = 'DEMO01', tipo = 'Camioneta') {
  await wrapper.get('.encabezado-seccion button').trigger('click');
  await wrapper.get('#patenteRegistro').setValue(patente);
  await wrapper.get('#tipoRegistro').setValue(tipo);
}

async function guardar() {
  await wrapper.get('form.formulario').trigger('submit');
  await flushPromises();
}

beforeEach(() => {
  vi.resetAllMocks();
  localStorage.clear();
  useRouter.mockReturnValue({ push });
  api.get.mockImplementation(async (url, config) => {
    if (url === '/dashboard') return { data: resumen };
    if (url === '/empresas') return { data: empresas };
    if (url === '/vehiculos/buscar') {
      const p = config?.params || {};
      return { data: vehiculos.filter(v =>
        (!p.patente || v.patente.toLowerCase().includes(p.patente.toLowerCase())) &&
        (!p.empresaId || v.empresaId === p.empresaId) &&
        (!p.estado || (v.id === 1 && p.estado === 'POR_VENCER'))
      ) };
    }
    throw new Error(`Endpoint inesperado: ${url}`);
  });
  api.post.mockResolvedValue({ data: {} });
  api.put.mockResolvedValue({ data: {} });
});

afterEach(() => {
  wrapper?.unmount();
  wrapper = undefined;
  localStorage.clear();
});

describe('HomeView - Dashboard y gestión de vehículos', () => {
  it('muestra los cinco indicadores y los vehículos registrados', async () => {
    await montar();
    expect(wrapper.findAll('.tarjeta span').map(e => e.text())).toEqual(['2', '0', '1', '0', '1']);
    expect(wrapper.findAll('tbody tr')).toHaveLength(2);
    expect(wrapper.text()).toContain('Transportes del Sur');
    expect(wrapper.text()).toContain('Sin empresa');
  });

  it('envía el filtro por patente y muestra los resultados', async () => {
    await montar();
    await wrapper.get('.filtros input').setValue('abcd');
    await buscar();
    expect(api.get).toHaveBeenLastCalledWith('/vehiculos/buscar', { params: { patente: 'abcd' } });
    expect(wrapper.findAll('tbody tr')).toHaveLength(1);
    expect(wrapper.get('tbody').text()).toContain('ABCD12');
  });

  it('envía el filtro por empresa', async () => {
    await montar();
    await wrapper.findAll('.filtros select')[0].setValue('7');
    await buscar();
    expect(api.get).toHaveBeenLastCalledWith('/vehiculos/buscar', { params: { empresaId: 7 } });
    expect(wrapper.findAll('tbody tr')).toHaveLength(1);
  });

  it('envía el filtro por estado', async () => {
    await montar();
    await wrapper.findAll('.filtros select')[1].setValue('POR_VENCER');
    await buscar();
    expect(api.get).toHaveBeenLastCalledWith('/vehiculos/buscar', { params: { estado: 'POR_VENCER' } });
    expect(wrapper.findAll('tbody tr')).toHaveLength(1);
  });

  it('combina filtros y permite limpiarlos', async () => {
    await montar();
    await wrapper.get('.filtros input').setValue('ABCD');
    await wrapper.findAll('.filtros select')[0].setValue('7');
    await wrapper.findAll('.filtros select')[1].setValue('POR_VENCER');
    await buscar();
    expect(api.get).toHaveBeenLastCalledWith('/vehiculos/buscar', { params: { patente: 'ABCD', empresaId: 7, estado: 'POR_VENCER' } });
    await wrapper.get('.filtros .limpiar').trigger('click');
    await flushPromises();
    expect(api.get).toHaveBeenLastCalledWith('/vehiculos/buscar', { params: {} });
    expect(wrapper.findAll('tbody tr')).toHaveLength(2);
  });

  it('muestra un mensaje cuando no hay resultados', async () => {
    await montar();
    await wrapper.get('.filtros input').setValue('ZZZZ99');
    await buscar();
    expect(wrapper.text()).toContain('No se encontraron vehículos.');
  });

  it('registra un vehículo y vuelve a consultar el dashboard', async () => {
    await montar();
    await abrirRegistro();
    await wrapper.get('#responsableRegistro').setValue('Pablo');
    await wrapper.get('#empresaRegistro').setValue('7');
    await guardar();
    expect(api.post).toHaveBeenCalledWith('/vehiculos', { patente: 'DEMO01', tipo: 'Camioneta', responsable: 'Pablo', empresa: { id: 7 } });
    expect(wrapper.text()).toContain('Vehículo registrado correctamente.');
    expect(wrapper.find('form.formulario').exists()).toBe(false);
    expect(api.get.mock.calls.filter(([url]) => url === '/dashboard')).toHaveLength(2);
  });

  it('rechaza campos obligatorios vacíos sin llamar al backend', async () => {
    await montar();
    await abrirRegistro('', 'Camioneta');
    await guardar();
    expect(api.post).not.toHaveBeenCalled();
    expect(wrapper.text()).toContain('La patente y el tipo son obligatorios.');
  });

  it('muestra el conflicto de patente duplicada', async () => {
    await montar();
    api.post.mockRejectedValueOnce({ response: { status: 409, data: 'La patente ya está registrada.' } });
    await abrirRegistro('ABCD12');
    await guardar();
    expect(wrapper.text()).toContain('La patente ya está registrada.');
    expect(wrapper.find('form.formulario').exists()).toBe(true);
  });

  it('precarga los datos y modifica un vehículo', async () => {
    await montar();
    await wrapper.get('tbody .editar').trigger('click');
    expect(wrapper.get('#patenteRegistro').element.value).toBe('ABCD12');
    await wrapper.get('#responsableRegistro').setValue('Pablo Actualizado');
    await guardar();
    expect(api.put).toHaveBeenCalledWith('/vehiculos/1', { patente: 'ABCD12', tipo: 'Camioneta', responsable: 'Pablo Actualizado', empresa: { id: 7 } });
    expect(wrapper.text()).toContain('Vehículo modificado correctamente.');
  });

  it('cancela el formulario sin guardar cambios', async () => {
    await montar();
    await abrirRegistro();
    await wrapper.get('.formulario .limpiar').trigger('click');
    expect(wrapper.find('form.formulario').exists()).toBe(false);
    expect(api.post).not.toHaveBeenCalled();
    expect(api.put).not.toHaveBeenCalled();
  });

  it('abre el detalle del vehículo seleccionado y permite cerrarlo', async () => {
    await montar();
    await wrapper.get('tbody .ver-detalle').trigger('click');
    const detalle = wrapper.getComponent(DetalleVehiculo);
    expect(detalle.props('vehiculoId')).toBe(1);
    detalle.vm.$emit('cerrar');
    await flushPromises();
    expect(wrapper.findComponent(DetalleVehiculo).exists()).toBe(false);
  });

  it('cierra sesión y redirige al login', async () => {
    localStorage.setItem('token', 'token-de-prueba');
    await montar();
    await wrapper.get('.logout').trigger('click');
    expect(localStorage.getItem('token')).toBeNull();
    expect(push).toHaveBeenCalledWith('/login');
  });
});
