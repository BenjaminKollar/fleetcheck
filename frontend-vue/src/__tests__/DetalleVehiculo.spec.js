import { mount, flushPromises } from '@vue/test-utils';
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import DetalleVehiculo from '../components/DetalleVehiculo.vue';
import api from '../services/api';

vi.mock('../services/api', () => ({
  default: { get: vi.fn(), post: vi.fn(), delete: vi.fn() }
}));

const vehiculo = { id: 1, patente: 'ABCD12', tipo: 'Camioneta', responsable: 'Pablo', empresaId: 7 };
const empresas = [{ id: 7, nombre: 'Transportes del Sur' }];
const documentos = [
  { id: 1, tipo: 'REVISION_TECNICA', fechaVencimiento: '2026-12-01', fechaUltimaRenovacion: '2025-12-01', diasRestantes: -13, estado: 'VENCIDO', observacion: 'Renovar' },
  { id: 2, tipo: 'PERMISO_CIRCULACION', fechaVencimiento: '2026-12-20', diasRestantes: 6, estado: 'POR_VENCER' },
  { id: 3, tipo: 'SEGURO', fechaVencimiento: '2027-03-01', diasRestantes: 77, estado: 'VIGENTE' }
];
const alerta = { id: 10, correo: 'prueba@example.com', diasAntes: 30 };
let wrapper;
let listaAlertas;
let listaDocumentos;

async function montar() {
  wrapper = mount(DetalleVehiculo, { props: { vehiculoId: 1, empresas } });
  await flushPromises();
  return wrapper;
}

async function abrirFormulario(correo = 'prueba@example.com', dias = '30') {
  await wrapper.get('.seccion-alertas header button').trigger('click');
  await wrapper.get('#correoAlerta').setValue(correo);
  await wrapper.get('#diasAlerta').setValue(dias);
}

async function guardar() {
  await wrapper.get('form.formulario-alerta').trigger('submit');
  await flushPromises();
}

beforeEach(() => {
  vi.resetAllMocks();
  listaAlertas = [];
  listaDocumentos = documentos;
  api.get.mockImplementation(async (url) => {
    if (url === '/vehiculos/1') return { data: vehiculo };
    if (url === '/vencimientos/vehiculo/1') return { data: listaDocumentos };
    if (url === '/alertas/vehiculo/1') return { data: listaAlertas };
    throw new Error(`Endpoint inesperado: ${url}`);
  });
  api.post.mockResolvedValue({ data: alerta });
  api.delete.mockResolvedValue({ status: 204 });
});

afterEach(() => {
  wrapper?.unmount();
  wrapper = undefined;
  vi.restoreAllMocks();
});

describe('DetalleVehiculo - Documentos y alertas', () => {
  it('consulta el vehículo, sus documentos y sus alertas', async () => {
    await montar();
    expect(api.get).toHaveBeenCalledWith('/vehiculos/1');
    expect(api.get).toHaveBeenCalledWith('/vencimientos/vehiculo/1');
    expect(api.get).toHaveBeenCalledWith('/alertas/vehiculo/1');
    expect(wrapper.text()).toContain('ABCD12');
    expect(wrapper.text()).toContain('Transportes del Sur');
  });

  it('muestra fechas y los tres estados entregados por el backend', async () => {
    await montar();
    expect(wrapper.text()).toContain('01/12/2026');
    expect(wrapper.text()).toContain('-13');
    expect(wrapper.findAll('.estado').map(e => e.text())).toEqual(['Vencido', 'Por vencer', 'Vigente']);
  });

  it('informa cuando no existen vencimientos ni alertas', async () => {
    listaDocumentos = [];
    await montar();
    expect(wrapper.text()).toContain('Este vehículo no tiene vencimientos registrados.');
    expect(wrapper.text()).toContain('Este vehículo no tiene alertas configuradas.');
  });

  it('emite los eventos de cerrar y editar', async () => {
    await montar();
    await wrapper.get('header .cerrar').trigger('click');
    await wrapper.get('.editar').trigger('click');
    expect(wrapper.emitted('cerrar')).toHaveLength(1);
    expect(wrapper.emitted('editar')[0]).toEqual([vehiculo]);
  });

  it('muestra alertas previamente configuradas', async () => {
    listaAlertas = [alerta];
    await montar();
    expect(wrapper.get('.seccion-alertas').text()).toContain(alerta.correo);
  });

  it('programa una alerta y actualiza la lista', async () => {
    await montar();
    api.post.mockImplementationOnce(async () => {
      listaAlertas = [alerta];
      return { data: alerta };
    });
    await abrirFormulario('PRUEBA@EXAMPLE.COM');
    await guardar();
    expect(api.post).toHaveBeenCalledWith('/alertas', { correo: 'prueba@example.com', diasAntes: 30, vehiculo: { id: 1 } });
    expect(wrapper.text()).toContain('Alerta programada correctamente.');
    expect(wrapper.get('.seccion-alertas tbody').text()).toContain(alerta.correo);
  });

  it('rechaza correo vacío sin enviar una solicitud', async () => {
    await montar();
    await abrirFormulario('');
    await guardar();
    expect(api.post).not.toHaveBeenCalled();
    expect(wrapper.text()).toContain('El correo es obligatorio.');
  });

  it.each(['-1', '366', '1.5'])('rechaza anticipación inválida: %s', async (dias) => {
    await montar();
    await abrirFormulario('prueba@example.com', dias);
    await guardar();
    expect(api.post).not.toHaveBeenCalled();
    expect(wrapper.text()).toContain('entre 0 y 365');
  });

  it('muestra el error cuando el backend rechaza una alerta duplicada', async () => {
    listaAlertas = [alerta];
    await montar();
    api.post.mockRejectedValueOnce({ response: { status: 409, data: 'Ya existe una alerta.' } });
    await abrirFormulario();
    await guardar();
    expect(wrapper.text()).toContain('Ya existe una alerta.');
    expect(wrapper.find('form.formulario-alerta').exists()).toBe(true);
  });

  it('elimina una alerta si el usuario confirma', async () => {
    listaAlertas = [alerta];
    await montar();
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    api.delete.mockImplementationOnce(async () => {
      listaAlertas = [];
      return { status: 204 };
    });
    await wrapper.get('.eliminar').trigger('click');
    await flushPromises();
    expect(api.delete).toHaveBeenCalledWith('/alertas/10');
    expect(wrapper.text()).toContain('Alerta eliminada correctamente.');
    expect(wrapper.text()).toContain('Este vehículo no tiene alertas configuradas.');
  });

  it('no elimina la alerta cuando se cancela la confirmación', async () => {
    listaAlertas = [alerta];
    await montar();
    vi.spyOn(window, 'confirm').mockReturnValue(false);
    await wrapper.get('.eliminar').trigger('click');
    expect(api.delete).not.toHaveBeenCalled();
    expect(wrapper.get('.seccion-alertas tbody').text()).toContain(alerta.correo);
  });

  it('mantiene visible el vehículo cuando falla la consulta de documentos', async () => {
    api.get.mockImplementation(async (url) => {
      if (url === '/vehiculos/1') return { data: vehiculo };
      if (url === '/alertas/vehiculo/1') return { data: [] };
      throw new Error('Error de conexión');
    });
    await montar();
    expect(wrapper.text()).toContain('ABCD12');
    expect(wrapper.text()).toContain('No fue posible cargar los vencimientos.');
  });
});
