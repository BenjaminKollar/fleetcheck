<template>
  <section id="detalle-vehiculo" class="detalle">
    <header class="encabezado-detalle">
      <h2>Detalle del vehículo</h2>
      <button type="button" class="cerrar" @click="$emit('cerrar')">
        Cerrar detalle
      </button>
    </header>

    <p v-if="cargando">Cargando información...</p>
    <p v-if="errorVehiculo" class="error" role="alert">{{ errorVehiculo }}</p>

    <div v-if="vehiculo">
      <div class="datos">
        <div><span class="etiqueta">Patente</span><strong>{{ vehiculo.patente }}</strong></div>
        <div><span class="etiqueta">Tipo</span><strong>{{ vehiculo.tipo }}</strong></div>
        <div><span class="etiqueta">Responsable</span><strong>{{ vehiculo.responsable || 'Sin asignar' }}</strong></div>
        <div><span class="etiqueta">Empresa</span><strong>{{ nombreEmpresa }}</strong></div>
      </div>

      <h3>Documentación y vencimientos</h3>
      <p v-if="errorVencimientos" class="error" role="alert">{{ errorVencimientos }}</p>
      <div v-else-if="vencimientos.length > 0" class="tabla">
        <table>
          <thead>
            <tr>
              <th>Documento</th>
              <th>Última renovación</th>
              <th>Vencimiento</th>
              <th>Días restantes</th>
              <th>Estado</th>
              <th>Observación</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="documento in vencimientos" :key="documento.id">
              <td>{{ formatearTipo(documento.tipo) }}</td>
              <td>{{ formatearFecha(documento.fechaUltimaRenovacion) }}</td>
              <td>{{ formatearFecha(documento.fechaVencimiento) }}</td>
              <td>{{ documento.diasRestantes }}</td>
              <td><span class="estado" :class="documento.estado?.toLowerCase()">{{ formatearEstado(documento.estado) }}</span></td>
              <td>{{ documento.observacion || 'Sin observaciones' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-else-if="!cargando" class="sin-documentos">Este vehículo no tiene vencimientos registrados.</p>

      <button type="button" class="editar" @click="$emit('editar', vehiculo)">Editar vehículo</button>

      <section class="seccion-alertas">
        <header class="encabezado-detalle">
          <h3>Configuración de alertas</h3>
          <button type="button" class="primario" :disabled="ocupado || cargandoAlertas || mostrarFormularioAlerta" @click="abrirFormularioAlerta">
            + Programar alerta
          </button>
        </header>
        <p class="ayuda">Las alertas se aplican a todos los vencimientos de este vehículo. Una anticipación de 0 días corresponde al mismo día del vencimiento.</p>
        <p v-if="mensajeAlerta" class="exito" role="status">{{ mensajeAlerta }}</p>
        <p v-if="errorAlerta" class="error" role="alert">{{ errorAlerta }}</p>

        <form v-if="mostrarFormularioAlerta" class="formulario-alerta" @submit.prevent="guardarAlerta">
          <div class="campos-alerta">
            <div class="campo">
              <label for="correoAlerta">Correo electrónico *</label>
              <input id="correoAlerta" v-model.trim="formularioAlerta.correo" type="email" placeholder="ejemplo@example.com" required :disabled="ocupado" />
            </div>
            <div class="campo">
              <label for="diasAlerta">Días de anticipación *</label>
              <input id="diasAlerta" v-model.number="formularioAlerta.diasAntes" type="number" min="0" max="365" step="1" required :disabled="ocupado" />
            </div>
          </div>
          <div class="acciones-alerta">
            <button type="submit" class="primario" :disabled="ocupado || cargandoAlertas">{{ guardandoAlerta ? 'Guardando...' : 'Guardar alerta' }}</button>
            <button type="button" class="cerrar" :disabled="ocupado" @click="cancelarAlerta">Cancelar</button>
          </div>
        </form>

        <p v-if="cargandoAlertas">Cargando alertas...</p>
        <div v-else-if="errorCargaAlertas">
          <p class="error" role="alert">{{ errorCargaAlertas }}</p>
          <button type="button" class="cerrar" :disabled="ocupado" @click="cargarAlertas">Reintentar consulta</button>
        </div>
        <div v-else-if="alertas.length > 0" class="tabla">
          <table>
            <thead>
              <tr><th>Correo electrónico</th><th>Días de anticipación</th><th>Acciones</th></tr>
            </thead>
            <tbody>
              <tr v-for="alerta in alertas" :key="alerta.id">
                <td>{{ alerta.correo }}</td>
                <td>{{ alerta.diasAntes }}</td>
                <td>
                  <button type="button" class="eliminar" :disabled="ocupado || mostrarFormularioAlerta" @click="eliminarAlerta(alerta)">
                    {{ idEliminando === alerta.id ? 'Eliminando...' : 'Eliminar' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <p v-else class="sin-documentos">Este vehículo no tiene alertas configuradas.</p>
      </section>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api';

const props = defineProps({
  vehiculoId: { type: Number, required: true },
  empresas: { type: Array, default: () => [] }
});

defineEmits(['cerrar', 'editar']);

const vehiculo = ref(null);
const vencimientos = ref([]);
const cargando = ref(true);
const errorVehiculo = ref('');
const errorVencimientos = ref('');

const alertas = ref([]);
const cargandoAlertas = ref(true);
const errorCargaAlertas = ref('');
const errorAlerta = ref('');
const mensajeAlerta = ref('');
const mostrarFormularioAlerta = ref(false);
const guardandoAlerta = ref(false);
const idEliminando = ref(null);
const formularioAlerta = ref({ correo: '', diasAntes: 30 });
const ocupado = computed(() => guardandoAlerta.value || idEliminando.value !== null);

const nombreEmpresa = computed(() => {
  const id = vehiculo.value?.empresaId;
  if (id == null) return 'Sin empresa';
  const empresa = props.empresas.find(e => e.id === id);
  return empresa ? empresa.nombre : `Empresa #${id}`;
});

const formatearFecha = (fecha) => {
  if (!fecha) return 'Sin registro';
  return fecha.split('-').reverse().join('/');
};

const formatearTipo = (tipo) => {
  if (!tipo) return 'Sin información';
  const texto = tipo.replaceAll('_', ' ').toLowerCase();
  return texto.charAt(0).toUpperCase() + texto.slice(1);
};

const formatearEstado = (estado) => {
  const estados = { VIGENTE: 'Vigente', POR_VENCER: 'Por vencer', VENCIDO: 'Vencido' };
  return estados[estado] || 'Sin información';
};

const cargarDetalle = async () => {
  cargando.value = true;
  errorVehiculo.value = '';
  errorVencimientos.value = '';
  const resultados = await Promise.allSettled([
    api.get(`/vehiculos/${props.vehiculoId}`),
    api.get(`/vencimientos/vehiculo/${props.vehiculoId}`)
  ]);

  if (resultados[0].status === 'fulfilled') {
    vehiculo.value = resultados[0].value.data;
  } else {
    errorVehiculo.value = 'No fue posible obtener el vehículo.';
  }

  if (resultados[1].status === 'fulfilled') {
    vencimientos.value = resultados[1].value.data;
  } else {
    errorVencimientos.value = 'No fue posible cargar los vencimientos.';
  }
  cargando.value = false;
};

const cargarAlertas = async () => {
  cargandoAlertas.value = true;
  errorCargaAlertas.value = '';
  try {
    const response = await api.get(`/alertas/vehiculo/${props.vehiculoId}`);
    alertas.value = response.data;
  } catch (err) {
    errorCargaAlertas.value = 'No fue posible consultar las alertas del vehículo.';
  } finally {
    cargandoAlertas.value = false;
  }
};

const abrirFormularioAlerta = () => {
  formularioAlerta.value = { correo: '', diasAntes: 30 };
  errorAlerta.value = '';
  mensajeAlerta.value = '';
  mostrarFormularioAlerta.value = true;
};

const cancelarAlerta = () => {
  mostrarFormularioAlerta.value = false;
  errorAlerta.value = '';
};

const obtenerError = (err, predeterminado) => {
  const respuesta = err.response?.data;
  if (typeof respuesta === 'string' && respuesta.trim()) return respuesta;
  return predeterminado;
};

const guardarAlerta = async () => {
  if (ocupado.value || cargandoAlertas.value) return;
  errorAlerta.value = '';
  mensajeAlerta.value = '';

  const correo = formularioAlerta.value.correo.trim().toLowerCase();
  const diasAntes = formularioAlerta.value.diasAntes;
  if (!correo) {
    errorAlerta.value = 'El correo es obligatorio.';
    return;
  }
  if (!Number.isInteger(diasAntes) || diasAntes < 0 || diasAntes > 365) {
    errorAlerta.value = 'Los días de anticipación deben ser un número entero entre 0 y 365.';
    return;
  }

  guardandoAlerta.value = true;
  try {
    await api.post('/alertas', {
      correo,
      diasAntes,
      vehiculo: { id: props.vehiculoId }
    });
    mensajeAlerta.value = 'Alerta programada correctamente.';
    mostrarFormularioAlerta.value = false;
    formularioAlerta.value = { correo: '', diasAntes: 30 };
    await cargarAlertas();
  } catch (err) {
    const estado = err.response?.status;
    const mensaje = estado === 409
      ? 'Ya existe una alerta para ese correo y esa anticipación.'
      : estado === 400
        ? 'Revisa el correo y los días de anticipación.'
        : 'No fue posible programar la alerta.';
    errorAlerta.value = obtenerError(err, mensaje);
  } finally {
    guardandoAlerta.value = false;
  }
};

const eliminarAlerta = async (alerta) => {
  if (ocupado.value || mostrarFormularioAlerta.value) return;
  if (!window.confirm(`¿Eliminar la alerta de ${alerta.correo} con ${alerta.diasAntes} días de anticipación?`)) return;
  errorAlerta.value = '';
  mensajeAlerta.value = '';
  idEliminando.value = alerta.id;
  try {
    await api.delete(`/alertas/${alerta.id}`);
    mensajeAlerta.value = 'Alerta eliminada correctamente.';
    await cargarAlertas();
  } catch (err) {
    errorAlerta.value = obtenerError(err, 'No fue posible eliminar la alerta.');
  } finally {
    idEliminando.value = null;
  }
};

onMounted(() => {
  cargarDetalle();
  cargarAlertas();
});
</script>

<style scoped>
.detalle {
  background: #f8fafc;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  padding: 25px;
  margin-bottom: 30px;
  scroll-margin-top: 20px;
}
.encabezado-detalle {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}
.encabezado-detalle h2, .encabezado-detalle h3 { margin: 0; }
.datos {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 15px;
  margin-bottom: 30px;
}
.datos div {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 15px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
}
.etiqueta { color: #64748b; font-size: 14px; }
.tabla { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; background: white; margin-bottom: 20px; }
th, td { padding: 12px; text-align: left; border-bottom: 1px solid #e2e8f0; font-size: 14px; }
th { background: #1e293b; color: white; }
.estado { display: inline-block; padding: 6px 10px; border-radius: 6px; font-weight: bold; white-space: nowrap; }
.vigente { color: #166534; background: #dcfce7; }
.por_vencer { color: #92400e; background: #fef3c7; }
.vencido { color: #991b1b; background: #fee2e2; }
button { border: none; border-radius: 6px; padding: 10px 16px; font-weight: bold; cursor: pointer; }
button:disabled { opacity: 0.6; cursor: not-allowed; }
.cerrar { background: #e2e8f0; color: #1e293b; }
.editar { background: #d97706; color: white; }
.primario { background: #2563eb; color: white; }
.eliminar { background: #dc2626; color: white; }
.sin-documentos { color: #64748b; padding: 15px; background: white; border-radius: 6px; }
.error { color: #b91c1c; }
.exito { background: #dcfce7; color: #166534; padding: 12px; border-radius: 6px; }
.seccion-alertas { margin-top: 30px; padding-top: 25px; border-top: 1px solid #cbd5e1; }
.ayuda { font-size: 14px; color: #475569; line-height: 1.5; }
.formulario-alerta { background: white; padding: 20px; border: 1px solid #e2e8f0; border-radius: 8px; margin: 20px 0; }
.campos-alerta { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 15px; margin-bottom: 15px; }
.campo { display: flex; flex-direction: column; gap: 8px; min-width: 0; }
.campo label { font-size: 14px; font-weight: bold; }
.campo input { width: 100%; box-sizing: border-box; padding: 10px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; color: #1e293b; }
.acciones-alerta { display: flex; gap: 8px; flex-wrap: wrap; }
</style>
