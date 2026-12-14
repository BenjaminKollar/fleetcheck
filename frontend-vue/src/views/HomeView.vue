<template>
  <div class="panel">
    <header class="encabezado">
      <h1>FleetCheck - Dashboard</h1>
      <button class="logout" @click="logout">
        Cerrar sesión
      </button>
    </header>

    <h2>Resumen de flota</h2>

    <p v-if="errorDashboard" class="error">{{ errorDashboard }}</p>

    <div v-if="dashboard" class="indicadores">
      <div class="tarjeta total">
        <h3>Total de vehículos</h3>
        <span>{{ dashboard.totalVehiculos }}</span>
      </div>

      <div class="tarjeta vigente">
        <h3>Vigentes</h3>
        <span>{{ dashboard.vigentes }}</span>
      </div>

      <div class="tarjeta por-vencer">
        <h3>Por vencer</h3>
        <span>{{ dashboard.porVencer }}</span>
      </div>

      <div class="tarjeta vencido">
        <h3>Vencidos</h3>
        <span>{{ dashboard.vencidos }}</span>
      </div>

      <div class="tarjeta sin-vencimientos">
        <h3>Sin vencimientos</h3>
        <span>{{ dashboard.sinVencimientos }}</span>
      </div>
    </div>

    <div class="encabezado-seccion">
      <h2>Gestión de vehículos</h2>

      <button
        class="registrar"
        :disabled="guardando"
        @click="abrirRegistro"
      >
        + Registrar vehículo
      </button>
    </div>

    <p v-if="mensajeExito" class="exito">
      {{ mensajeExito }}
    </p>

    <form
      v-if="mostrarFormulario"
      class="formulario"
      @submit.prevent="guardarVehiculo"
    >
      <h3>
        {{ idEdicion !== null ? 'Modificar vehículo' : 'Registrar vehículo' }}
      </h3>

      <div class="campos-formulario">
        <div class="campo">
          <label for="patenteRegistro">Patente *</label>
          <input
            id="patenteRegistro"
            v-model.trim="formulario.patente"
            placeholder="Ej: ABCD12"
            required
          />
        </div>

        <div class="campo">
          <label for="tipoRegistro">Tipo *</label>
          <input
            id="tipoRegistro"
            v-model.trim="formulario.tipo"
            placeholder="Ej: Camioneta"
            required
          />
        </div>

        <div class="campo">
          <label for="responsableRegistro">Responsable</label>
          <input
            id="responsableRegistro"
            v-model.trim="formulario.responsable"
            placeholder="Nombre del responsable"
          />
        </div>

        <div class="campo">
          <label for="empresaRegistro">Empresa</label>

          <select
            id="empresaRegistro"
            v-model="formulario.empresaId"
          >
            <option
              value=""
              :disabled="idEdicion !== null && empresaOriginalId !== null"
            >
              Sin empresa
            </option>

            <option
              v-if="formulario.empresaId !== '' &&
                !empresas.some(e => e.id === formulario.empresaId)"
              :value="formulario.empresaId"
            >
              {{ obtenerNombreEmpresa(formulario.empresaId) }}
            </option>

            <option
              v-for="empresa in empresas"
              :key="empresa.id"
              :value="empresa.id"
            >
              {{ empresa.nombre }}
            </option>
          </select>
        </div>
      </div>

      <p v-if="errorFormulario" class="error">
        {{ errorFormulario }}
      </p>

      <div class="acciones">
        <button
          type="submit"
          class="registrar"
          :disabled="guardando"
        >
          {{ guardando ? 'Guardando...' : 'Guardar vehículo' }}
        </button>

        <button
          type="button"
          class="limpiar"
          :disabled="guardando"
          @click="cerrarFormulario"
        >
          Cancelar
        </button>
      </div>
    </form>

    <DetalleVehiculo
      v-if="idDetalle !== null"
      :key="idDetalle"
      :vehiculo-id="idDetalle"
      :empresas="empresas"
      @cerrar="cerrarDetalle"
      @editar="editarDesdeDetalle"
    />

    <h2>Búsqueda y filtros</h2>

    <form class="filtros" @submit.prevent="cargarVehiculos">
      <div class="campo">
        <label>Patente</label>
        <input
          v-model="filtros.patente"
          placeholder="Buscar por patente"
        />
      </div>

      <div class="campo">
        <label>Empresa</label>

        <select v-model="filtros.empresaId">
          <option value="">Todas las empresas</option>

          <option
            v-for="empresa in empresas"
            :key="empresa.id"
            :value="empresa.id"
          >
            {{ empresa.nombre }}
          </option>
        </select>
      </div>

      <div class="campo">
        <label>Estado</label>

        <select v-model="filtros.estado">
          <option value="">Todos los estados</option>
          <option value="VIGENTE">Vigente</option>
          <option value="POR_VENCER">Por vencer</option>
          <option value="VENCIDO">Vencido</option>
        </select>
      </div>

      <div class="acciones">
        <button
          type="submit"
          class="buscar"
          :disabled="cargando || guardando"
        >
          Buscar
        </button>

        <button
          type="button"
          class="limpiar"
          :disabled="cargando || guardando"
          @click="limpiarFiltros"
        >
          Limpiar filtros
        </button>
      </div>
    </form>

    <p v-if="errorEmpresas" class="error">
      {{ errorEmpresas }}
    </p>

    <h2>Vehículos registrados</h2>

    <p v-if="!cargando && !error" class="resultados">
      Resultados encontrados: {{ vehiculos.length }}
    </p>

    <p v-if="cargando">Cargando vehículos...</p>
    <p v-else-if="error" class="error">{{ error }}</p>

    <div v-else-if="vehiculos.length > 0" class="tabla-contenedor">
      <table>
        <thead>
          <tr>
            <th>Patente</th>
            <th>Tipo</th>
            <th>Responsable</th>
            <th>Empresa</th>
            <th>Acciones</th>
          </tr>
        </thead>

        <tbody>
          <tr v-for="vehiculo in vehiculos" :key="vehiculo.id">
            <td>{{ vehiculo.patente }}</td>
            <td>{{ vehiculo.tipo }}</td>
            <td>{{ vehiculo.responsable || 'Sin asignar' }}</td>
            <td>{{ obtenerNombreEmpresa(vehiculo.empresaId) }}</td>
            <td>
              <div class="acciones">
                <button
                  class="ver-detalle"
                  :disabled="guardando"
                  @click="abrirDetalle(vehiculo)"
                >
                  Ver detalle
                </button>

                <button
                  class="editar"
                  :disabled="guardando"
                  @click="abrirEdicion(vehiculo)"
                >
                  Editar
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <p v-else>No se encontraron vehículos.</p>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';
import DetalleVehiculo from '../components/DetalleVehiculo.vue';

const router = useRouter();

const dashboard = ref(null);
const vehiculos = ref([]);
const empresas = ref([]);

const error = ref('');
const errorDashboard = ref('');
const errorEmpresas = ref('');
const errorFormulario = ref('');
const mensajeExito = ref('');

const cargando = ref(true);
const guardando = ref(false);
const mostrarFormulario = ref(false);
const idEdicion = ref(null);
const empresaOriginalId = ref(null);
const idDetalle = ref(null);

const filtros = ref({
  patente: '',
  empresaId: '',
  estado: ''
});

const formulario = ref({
  patente: '',
  tipo: '',
  responsable: '',
  empresaId: ''
});

const cargarDashboard = async () => {
  errorDashboard.value = '';

  try {
    const response = await api.get('/dashboard');
    dashboard.value = response.data;
  } catch (err) {
    errorDashboard.value = 'Error al cargar el dashboard.';
  }
};

const cargarEmpresas = async () => {
  errorEmpresas.value = '';

  try {
    const response = await api.get('/empresas');
    empresas.value = response.data;
  } catch (err) {
    errorEmpresas.value = 'Error al cargar las empresas.';
  }
};

const cargarVehiculos = async () => {
  cargando.value = true;
  error.value = '';

  try {
    const params = {};

    if (filtros.value.patente.trim()) {
      params.patente = filtros.value.patente.trim();
    }

    if (filtros.value.empresaId !== '') {
      params.empresaId = filtros.value.empresaId;
    }

    if (filtros.value.estado) {
      params.estado = filtros.value.estado;
    }

    const response = await api.get('/vehiculos/buscar', {
      params
    });

    vehiculos.value = response.data;
  } catch (err) {
    error.value = 'Error al buscar los vehículos.';
  } finally {
    cargando.value = false;
  }
};

const obtenerNombreEmpresa = (empresaId) => {
  if (empresaId == null) {
    return 'Sin empresa';
  }

  const empresa = empresas.value.find(
    e => e.id === empresaId
  );

  return empresa ? empresa.nombre : `Empresa #${empresaId}`;
};

const limpiarFiltros = () => {
  filtros.value = {
    patente: '',
    empresaId: '',
    estado: ''
  };

  return cargarVehiculos();
};

const abrirRegistro = () => {
  idEdicion.value = null;
  empresaOriginalId.value = null;

  formulario.value = {
    patente: '',
    tipo: '',
    responsable: '',
    empresaId: ''
  };

  errorFormulario.value = '';
  mensajeExito.value = '';
  mostrarFormulario.value = true;
};

const abrirEdicion = (vehiculo) => {
  idEdicion.value = vehiculo.id;
  empresaOriginalId.value = vehiculo.empresaId ?? null;

  formulario.value = {
    patente: vehiculo.patente,
    tipo: vehiculo.tipo,
    responsable: vehiculo.responsable ?? '',
    empresaId: vehiculo.empresaId ?? ''
  };

  errorFormulario.value = '';
  mensajeExito.value = '';
  mostrarFormulario.value = true;
};

const cerrarFormulario = () => {
  mostrarFormulario.value = false;
  idEdicion.value = null;
  empresaOriginalId.value = null;
  errorFormulario.value = '';
};

const guardarVehiculo = async () => {
  if (guardando.value) {
    return;
  }

  errorFormulario.value = '';
  mensajeExito.value = '';

  if (
    !formulario.value.patente.trim() ||
    !formulario.value.tipo.trim()
  ) {
    errorFormulario.value = 'La patente y el tipo son obligatorios.';
    return;
  }

  const datos = {
    patente: formulario.value.patente.trim(),
    tipo: formulario.value.tipo.trim(),
    responsable: formulario.value.responsable.trim(),
    empresa: formulario.value.empresaId === ''
      ? null
      : { id: Number(formulario.value.empresaId) }
  };

  guardando.value = true;

  try {
    if (idEdicion.value === null) {
      await api.post('/vehiculos', datos);

      mensajeExito.value = 'Vehículo registrado correctamente.';
    } else {
      await api.put(`/vehiculos/${idEdicion.value}`, datos);

      mensajeExito.value = 'Vehículo modificado correctamente.';
    }

    cerrarFormulario();
    cerrarDetalle();

    await Promise.all([
      limpiarFiltros(),
      cargarDashboard()
    ]);

  } catch (err) {
    const respuesta = err.response?.data;
    const estado = err.response?.status;

    if (typeof respuesta === 'string' && respuesta.trim()) {
      errorFormulario.value = respuesta;
    } else if (estado === 409) {
      errorFormulario.value = 'La patente ya está registrada.';
    } else if (estado === 400) {
      errorFormulario.value = 'Revisa los datos ingresados y la empresa seleccionada.';
    } else if (estado === 404) {
      errorFormulario.value = 'El vehículo no existe.';
    } else {
      errorFormulario.value = 'No fue posible guardar el vehículo.';
    }
  } finally {
    guardando.value = false;
  }
};

const abrirDetalle = async (vehiculo) => {
  idDetalle.value = vehiculo.id;

  await nextTick();

  document.getElementById('detalle-vehiculo')
    ?.scrollIntoView({ behavior: 'smooth' });
};

const cerrarDetalle = () => {
  idDetalle.value = null;
};

const editarDesdeDetalle = async (vehiculo) => {
  cerrarDetalle();
  abrirEdicion(vehiculo);

  await nextTick();

  document.getElementById('patenteRegistro')?.focus();
};


const logout = () => {
  localStorage.removeItem('token');
  router.push('/login');
};

onMounted(() => {
  cargarDashboard();
  cargarEmpresas();
  cargarVehiculos();
});
</script>

<style scoped>
.panel {
  max-width: 1200px;
  margin: auto;
  padding: 30px;
  font-family: Arial, sans-serif;
  color: #1e293b;
}

.encabezado,
.encabezado-seccion {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
  margin-bottom: 20px;
}

button {
  border: none;
  padding: 10px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: bold;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.logout {
  background: #dc2626;
  color: white;
}

.indicadores {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 15px;
  margin-bottom: 40px;
}

.tarjeta {
  padding: 20px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-top: 5px solid;
  text-align: center;
}

.tarjeta h3 {
  font-size: 15px;
  margin-bottom: 15px;
}

.tarjeta span {
  font-size: 36px;
  font-weight: bold;
}

.total {
  border-top-color: #2563eb;
  color: #2563eb;
}

.vigente {
  border-top-color: #16a34a;
  color: #16a34a;
}

.por-vencer {
  border-top-color: #d97706;
  color: #d97706;
}

.vencido {
  border-top-color: #dc2626;
  color: #dc2626;
}

.sin-vencimientos {
  border-top-color: #64748b;
  color: #64748b;
}

.formulario,
.filtros {
  background: #f8fafc;
  padding: 20px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  margin-bottom: 30px;
}

.formulario h3 {
  margin-top: 0;
}

.campos-formulario {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.filtros {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 15px;
}

.campo {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 180px;
  gap: 8px;
}

.campo label {
  font-size: 14px;
  font-weight: bold;
}

.campo input,
.campo select {
  padding: 10px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: white;
  font-size: 14px;
  color: #1e293b;
  box-sizing: border-box;
  width: 100%;
}

.acciones {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.buscar,
.registrar {
  background: #2563eb;
  color: white;
}

.editar {
  background: #d97706;
  color: white;
}

.limpiar {
  background: #e2e8f0;
  color: #1e293b;
}

.resultados {
  color: #64748b;
  font-size: 14px;
}

.tabla-contenedor {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th {
  background: #1e293b;
  color: white;
  text-align: left;
}

th, td {
  padding: 14px;
  border-bottom: 1px solid #e2e8f0;
}

tbody tr:hover {
  background: #f1f5f9;
}

.error {
  color: #dc2626;
}

.exito {
  background: #dcfce7;
  color: #166534;
  padding: 15px;
  border-radius: 6px;
}

.ver-detalle {
  background: #2563eb;
  color: white;
}
</style>
