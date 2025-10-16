// pobreza.js - JavaScript corregido para el Dashboard SISE - Pobreza en México

const API_BASE_URL = 'http://localhost:8080/dashboardPobreza/api/sise';

let charts = {};

const COLORS = {
    primary: ['#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7', '#DDA0DD', '#98D8C8', '#F7DC6F'],
    pobreza: {
        hombres: '#4A90E2',
        mujeres: '#E24A4A'
    },
    carencias: {
        conAcceso: '#2ECC71',
        sinAcceso: '#E74C3C'
    },
    educacion: ['#3498DB', '#9B59B6', '#E67E22', '#1ABC9C', '#F39C12', '#E8F4FD'],
    regiones: {
        'Norte': '#3498DB',
        'Centro': '#2ECC71', 
        'Sur-Sureste': '#E74C3C'
    },
    servicios: {
        'Agua potable': '#3498DB',
        'Drenaje': '#E67E22',
        'Electricidad': '#F39C12'
    },
    vivienda: {
        'Buena': '#2ECC71',
        'Regular': '#F39C12',
        'Precaria': '#E74C3C'
    }
};

let currentYear = null;
let availableYears = [];

// Utilidades
function showLoading(show = true) {
    const loadingDiv = document.getElementById('loadingDiv');
    if (loadingDiv) {
        loadingDiv.style.display = show ? 'block' : 'none';
    }
}

function showError(message) {
    const errorDiv = document.getElementById('errorDiv');
    if (errorDiv) {
        errorDiv.innerHTML = `<div class="alert alert-danger">${message}</div>`;
        errorDiv.style.display = 'block';
        setTimeout(() => {
            errorDiv.style.display = 'none';
        }, 5000);
    }
    console.error('Error:', message);
}

async function fetchData(endpoint) {
    try {
        showLoading(true);
        const response = await fetch(`${API_BASE_URL}/${endpoint}`);
        
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        const data = await response.json();
        
        if (data.status === 'error') {
            throw new Error(data.mensaje || 'Error en la API');
        }
        
        return data;
    } catch (error) {
        showError(`Error al cargar ${endpoint}: ${error.message}`);
        throw error;
    } finally {
        showLoading(false);
    }
}

// Cargar años disponibles
async function loadAvailableYears() {
    try {
        const data = await fetchData('anios');
        availableYears = data.anios || [];
        console.log('Años disponibles:', availableYears);
        
        const yearSelect = document.getElementById('yearSelect');
        if (!yearSelect) {
            console.error('Elemento yearSelect no encontrado');
            return;
        }
        
        yearSelect.innerHTML = '<option value="">Seleccionar año...</option>';
        
        availableYears.forEach(year => {
            const option = document.createElement('option');
            option.value = year;
            option.textContent = year;
            yearSelect.appendChild(option);
        });
        
        // Seleccionar el año más reciente por defecto
        if (availableYears.length > 0) {
            const latestYear = Math.max(...availableYears);
            yearSelect.value = latestYear;
            currentYear = latestYear;
            updateYearDisplay(latestYear);
            loadDashboardData(latestYear);
        }
    } catch (error) {
        showError('No se pudieron cargar los años disponibles');
    }
}

// Actualizar display del año
function updateYearDisplay(year) {
    const yearDisplays = document.querySelectorAll('.current-year');
    yearDisplays.forEach(display => {
        display.textContent = year;
    });
}

// Destruir todas las gráficas existentes
function destroyAllCharts() {
    Object.keys(charts).forEach(key => {
        if (charts[key] && typeof charts[key].destroy === 'function') {
            try {
                charts[key].destroy();
            } catch (e) {
                console.warn(`Error destroying chart ${key}:`, e);
            }
            charts[key] = null;
        }
    });
    charts = {};
}

// Helper para crear configuración básica de Chart.js
function getBaseChartConfig(type) {
    return {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                position: 'bottom',
                labels: {
                    padding: 10,
                    usePointStyle: true
                }
            },
            tooltip: {
                backgroundColor: 'rgba(0,0,0,0.8)',
                titleFont: { size: 14 },
                bodyFont: { size: 12 },
                cornerRadius: 5,
                displayColors: true
            }
        }
    };
}

// ========== GRÁFICAS DEL TAB 1: POBREZA GENERAL ==========

async function loadPobrezaGeneral(year) {
    try {
        console.log('Cargando datos de pobreza general para año:', year);
        
        // 1.1 Pobreza por Género
        const generoData = await fetchData(`pobreza/genero/${year}`);
        if (generoData.datos && generoData.datos.length > 0) {
            createPobrezaGeneroChart(generoData.datos);
        } else {
            console.warn('No hay datos de género para el año', year);
        }
        
        // 1.2 Pobreza por Edad  
        const edadData = await fetchData(`pobreza/edad/${year}`);
        if (edadData.datos && edadData.datos.length > 0) {
            createPobrezaEdadChart(edadData.datos);
        }
        
        // 1.3 Pobreza por Educación
        const educacionData = await fetchData(`pobreza/educacion/${year}`);
        if (educacionData.datos && educacionData.datos.length > 0) {
            createPobrezaEducacionChart(educacionData.datos);
        }
        
        // 1.4 Pobreza por Estado
        const estadoData = await fetchData(`pobreza/estado/${year}`);
        if (estadoData.datos && estadoData.datos.length > 0) {
            createPobrezaEstadoChart(estadoData.datos);
        }
        
        console.log('Datos de pobreza general cargados correctamente');
        
    } catch (error) {
        showError('Error cargando datos de pobreza general: ' + error.message);
    }
}

function createPobrezaGeneroChart(data) {
    const ctx = document.getElementById('pobrezaGeneroChart');
    if (!ctx) {
        console.error('Canvas pobrezaGeneroChart no encontrado');
        return;
    }
    
    console.log('Datos género:', data);
    
    const processedData = data.map(item => ({
        label: item.genero === 'M' ? 'Hombres' : 'Mujeres',
        value: parseFloat(item.porcentaje_pobreza) || 0,
        total: parseInt(item.total_personas) || 0,
        pobres: parseInt(item.personas_en_pobreza) || 0
    }));
    
    const labels = processedData.map(item => item.label);
    const valores = processedData.map(item => item.value);
    
    if (charts.pobrezaGenero) charts.pobrezaGenero.destroy();
    
    charts.pobrezaGenero = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: valores,
                backgroundColor: [COLORS.pobreza.hombres, COLORS.pobreza.mujeres],
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: {
            ...getBaseChartConfig('doughnut'),
            plugins: {
                ...getBaseChartConfig('doughnut').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const dataPoint = processedData[context.dataIndex];
                            return [
                                `${context.label}: ${context.parsed}%`,
                                `Total: ${dataPoint.total.toLocaleString()}`,
                                `En pobreza: ${dataPoint.pobres.toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createPobrezaEdadChart(data) {
    const ctx = document.getElementById('pobrezaEdadChart');
    if (!ctx) {
        console.error('Canvas pobrezaEdadChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.grupo_edad);
    const valores = data.map(item => parseFloat(item.porcentaje_pobreza) || 0);
    
    if (charts.pobrezaEdad) charts.pobrezaEdad.destroy();
    
    charts.pobrezaEdad = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Porcentaje de Pobreza',
                data: valores,
                backgroundColor: COLORS.primary.slice(0, labels.length),
                borderColor: COLORS.primary.slice(0, labels.length),
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            },
            plugins: {
                ...getBaseChartConfig('bar').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const dataPoint = data[context.dataIndex];
                            return [
                                `Pobreza: ${context.parsed.y}%`,
                                `Total: ${parseInt(dataPoint.total_personas).toLocaleString()}`,
                                `En pobreza: ${parseInt(dataPoint.personas_en_pobreza).toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createPobrezaEducacionChart(data) {
    const ctx = document.getElementById('pobrezaEducacionChart');
    if (!ctx) {
        console.error('Canvas pobrezaEducacionChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.nivel_educativo);
    const valores = data.map(item => parseFloat(item.porcentaje_pobreza) || 0);
    
    if (charts.pobrezaEducacion) charts.pobrezaEducacion.destroy();
    
    charts.pobrezaEducacion = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Porcentaje de Pobreza',
                data: valores,
                backgroundColor: COLORS.educacion.slice(0, labels.length),
                borderColor: COLORS.educacion.slice(0, labels.length),
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            indexAxis: 'y',
            scales: {
                x: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            }
        }
    });
}

function createPobrezaEstadoChart(data) {
    const ctx = document.getElementById('pobrezaEstadoChart');
    if (!ctx) {
        console.error('Canvas pobrezaEstadoChart no encontrado');
        return;
    }
    
    // Tomar solo los primeros 10 estados con mayor pobreza
    const sortedData = [...data].sort((a, b) => parseFloat(b.porcentaje_pobreza) - parseFloat(a.porcentaje_pobreza));
    const topEstados = sortedData.slice(0, 10);
    
    const labels = topEstados.map(item => item.nombre_estado);
    const valores = topEstados.map(item => parseFloat(item.porcentaje_pobreza) || 0);
    const regiones = topEstados.map(item => item.region);
    
    const backgroundColors = regiones.map(region => COLORS.regiones[region] || '#95A5A6');
    
    if (charts.pobrezaEstado) charts.pobrezaEstado.destroy();
    
    charts.pobrezaEstado = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Porcentaje de Pobreza',
                data: valores,
                backgroundColor: backgroundColors,
                borderColor: backgroundColors,
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            },
            plugins: {
                ...getBaseChartConfig('bar').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const index = context.dataIndex;
                            const dataPoint = topEstados[index];
                            return [
                                `Pobreza: ${context.parsed.y}%`,
                                `Región: ${dataPoint.region}`,
                                `Total: ${parseInt(dataPoint.total_personas).toLocaleString()}`,
                                `En pobreza: ${parseInt(dataPoint.personas_en_pobreza).toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

// ========== GRÁFICAS DEL TAB 2: CARENCIAS SOCIALES ==========

async function loadCarenciasSociales(year) {
    try {
        console.log('Cargando datos de carencias sociales para año:', year);
        
        // 2.1 Acceso a Salud
        const saludData = await fetchData(`carencias/salud/${year}`);
        if (saludData.datos && saludData.datos.length > 0) {
            createCarenciasSaludChart(saludData.datos);
        }
        
        // 2.2 Seguridad Social
        const seguridadData = await fetchData(`carencias/seguridad-social/${year}`);
        if (seguridadData.datos && seguridadData.datos.length > 0) {
            createCarenciasSeguridadChart(seguridadData.datos);
        }
        
        // 2.3 Servicios Básicos
        const serviciosData = await fetchData(`carencias/servicios-basicos/${year}`);
        if (serviciosData.datos && serviciosData.datos.length > 0) {
            createCarenciasServiciosChart(serviciosData.datos);
        }
        
        // 2.4 Alimentación
        const alimentacionData = await fetchData(`carencias/alimentacion/${year}`);
        if (alimentacionData.datos && alimentacionData.datos.length > 0) {
            createCarenciasAlimentacionChart(alimentacionData.datos);
        }
        
        console.log('Datos de carencias sociales cargados correctamente');
        
    } catch (error) {
        showError('Error cargando datos de carencias sociales: ' + error.message);
    }
}

function createCarenciasSaludChart(data) {
    const ctx = document.getElementById('carenciasSaludChart');
    if (!ctx) {
        console.error('Canvas carenciasSaludChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.acceso_salud);
    const valores = data.map(item => parseFloat(item.porcentaje) || 0);
    
    if (charts.carenciasSalud) charts.carenciasSalud.destroy();
    
    charts.carenciasSalud = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: labels,
            datasets: [{
                data: valores,
                backgroundColor: [COLORS.carencias.conAcceso, COLORS.carencias.sinAcceso],
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: {
            ...getBaseChartConfig('pie'),
            plugins: {
                ...getBaseChartConfig('pie').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const dataPoint = data[context.dataIndex];
                            return [
                                `${context.label}: ${context.parsed}%`,
                                `Total: ${parseInt(dataPoint.total_personas).toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createCarenciasSeguridadChart(data) {
    const ctx = document.getElementById('carenciasSeguridadChart');
    if (!ctx) {
        console.error('Canvas carenciasSeguridadChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.tipo_empleo);
    const valores = data.map(item => parseFloat(item.porcentaje) || 0);
    
    if (charts.carenciasSeguridad) charts.carenciasSeguridad.destroy();
    
    charts.carenciasSeguridad = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: valores,
                backgroundColor: [COLORS.carencias.conAcceso, COLORS.carencias.sinAcceso],
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: getBaseChartConfig('doughnut')
    });
}

function createCarenciasServiciosChart(data) {
    const ctx = document.getElementById('carenciasServiciosChart');
    if (!ctx) {
        console.error('Canvas carenciasServiciosChart no encontrado');
        return;
    }
    
    const servicios = data.map(item => item.servicio);
    const coberturas = data.map(item => parseFloat(item.porcentaje_cobertura) || 0);
    
    const backgroundColors = servicios.map(servicio => COLORS.servicios[servicio] || COLORS.primary[0]);
    
    if (charts.carenciasServicios) charts.carenciasServicios.destroy();
    
    charts.carenciasServicios = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: servicios,
            datasets: [{
                label: 'Porcentaje de Cobertura',
                data: coberturas,
                backgroundColor: backgroundColors,
                borderColor: backgroundColors,
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            },
            plugins: {
                ...getBaseChartConfig('bar').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const dataPoint = data[context.dataIndex];
                            return [
                                `Cobertura: ${context.parsed.y}%`,
                                `Con servicio: ${parseInt(dataPoint.con_servicio).toLocaleString()}`,
                                `Sin servicio: ${parseInt(dataPoint.sin_servicio).toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createCarenciasAlimentacionChart(data) {
    const ctx = document.getElementById('carenciasAlimentacionChart');
    if (!ctx) {
        console.error('Canvas carenciasAlimentacionChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.situacion_alimentaria);
    const valores = data.map(item => parseFloat(item.porcentaje) || 0);
    
    if (charts.carenciasAlimentacion) charts.carenciasAlimentacion.destroy();
    
    charts.carenciasAlimentacion = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: labels,
            datasets: [{
                data: valores,
                backgroundColor: [COLORS.carencias.conAcceso, COLORS.carencias.sinAcceso],
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: getBaseChartConfig('pie')
    });
}

// ========== GRÁFICAS DEL TAB 3: MEDICIÓN MULTIDIMENSIONAL ==========

async function loadMultidimensional(year) {
    try {
        console.log('Cargando datos multidimensionales para año:', year);
        
        // 3.1 Rezago Educativo
        const rezagoData = await fetchData(`multidimensional/rezago-educativo/${year}`);
        if (rezagoData.datos && rezagoData.datos.length > 0) {
            createRezagoEducativoChart(rezagoData.datos);
        }
        
        // 3.2 Calidad Vivienda
        const viviendaData = await fetchData(`multidimensional/calidad-vivienda/${year}`);
        if (viviendaData.datos && viviendaData.datos.length > 0) {
            createCalidadViviendaChart(viviendaData.datos);
        }
        
        // 3.3 Tipos de Pobreza
        const tiposData = await fetchData(`multidimensional/tipos-pobreza/${year}`);
        if (tiposData.datos && tiposData.datos.length > 0) {
            createTiposPobrezaChart(tiposData.datos);
        }
        
        // 3.4 Concentración Geográfica
        const concentracionData = await fetchData(`multidimensional/concentracion-geografica/${year}`);
        if (concentracionData.datos && concentracionData.datos.length > 0) {
            createConcentracionChart(concentracionData.datos);
        }
        
        console.log('Datos multidimensionales cargados correctamente');
        
    } catch (error) {
        showError('Error cargando datos multidimensionales: ' + error.message);
    }
}

function createRezagoEducativoChart(data) {
    const ctx = document.getElementById('rezagoEducativoChart');
    if (!ctx) {
        console.error('Canvas rezagoEducativoChart no encontrado');
        return;
    }
    
    // Ordenar por porcentaje de rezago y tomar los primeros 15 estados
    const sortedData = [...data].sort((a, b) => parseFloat(b.porcentaje_rezago) - parseFloat(a.porcentaje_rezago));
    const topEstados = sortedData.slice(0, 15);
    
    const labels = topEstados.map(item => item.nombre_estado);
    const valores = topEstados.map(item => parseFloat(item.porcentaje_rezago) || 0);
    
    if (charts.rezagoEducativo) charts.rezagoEducativo.destroy();
    
    charts.rezagoEducativo = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Porcentaje de Rezago',
                data: valores,
                backgroundColor: '#E74C3C',
                borderColor: '#C0392B',
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            indexAxis: 'y',
            scales: {
                x: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            }
        }
    });
}

function createCalidadViviendaChart(data) {
    const ctx = document.getElementById('calidadViviendaChart');
    if (!ctx) {
        console.error('Canvas calidadViviendaChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.calidad_vivienda);
    const valores = data.map(item => parseFloat(item.porcentaje) || 0);
    
    const backgroundColors = labels.map(label => COLORS.vivienda[label] || '#95A5A6');
    
    if (charts.calidadVivienda) charts.calidadVivienda.destroy();
    
    charts.calidadVivienda = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: valores,
                backgroundColor: backgroundColors,
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: getBaseChartConfig('doughnut')
    });
}

function createTiposPobrezaChart(data) {
    const ctx = document.getElementById('tiposPobrezaChart');
    if (!ctx) {
        console.error('Canvas tiposPobrezaChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.tipo_pobreza);
    const valores = data.map(item => parseFloat(item.porcentaje) || 0);
    
    const backgroundColors = ['#E74C3C', '#F39C12', '#2ECC71']; // Extrema, Moderada, No pobre
    
    if (charts.tiposPobreza) charts.tiposPobreza.destroy();
    
    charts.tiposPobreza = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: labels,
            datasets: [{
                data: valores,
                backgroundColor: backgroundColors.slice(0, labels.length),
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: getBaseChartConfig('pie')
    });
}

function createConcentracionChart(data) {
    const ctx = document.getElementById('concentracionChart');
    if (!ctx) {
        console.error('Canvas concentracionChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.zona);
    const valores = data.map(item => parseFloat(item.porcentaje_pobreza) || 0);
    
    if (charts.concentracion) charts.concentracion.destroy();
    
    charts.concentracion = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Porcentaje de Pobreza',
                data: valores,
                backgroundColor: ['#E74C3C', '#3498DB'],
                borderColor: ['#C0392B', '#2980B9'],
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            }
        }
    });
}

// ========== GRÁFICAS DEL TAB 4: INGRESOS Y GASTOS ==========

async function loadIngresosGastos(year) {
    try {
        console.log('Cargando datos de ingresos y gastos para año:', year);
        
        // 4.1 Distribución por Deciles
        const decilesData = await fetchData(`ingresos/deciles/${year}`);
        if (decilesData.datos && decilesData.datos.length > 0) {
            createDistribucionDecilesChart(decilesData.datos);
        }
        
        // 4.2 Fuentes de Ingreso
        const fuentesData = await fetchData(`ingresos/fuentes/${year}`);
        if (fuentesData.datos && fuentesData.datos.length > 0) {
            createFuentesIngresoChart(fuentesData.datos);
        }
        
        // 4.3 Gasto Familiar
        const gastoData = await fetchData(`ingresos/gasto-familiar/${year}`);
        if (gastoData.datos) {
            createGastoFamiliarChart(gastoData.datos);
        }
        
        // 4.4 Ingreso Per Cápita por Estado
        const perCapitaData = await fetchData(`ingresos/per-capita-estado/${year}`);
        if (perCapitaData.datos && perCapitaData.datos.length > 0) {
            createIngresoPerCapitaChart(perCapitaData.datos);
        }
        
        console.log('Datos de ingresos y gastos cargados correctamente');
        
    } catch (error) {
        showError('Error cargando datos de ingresos y gastos: ' + error.message);
    }
}

function createDistribucionDecilesChart(data) {
    const ctx = document.getElementById('distribucionDecilesChart');
    if (!ctx) {
        console.error('Canvas distribucionDecilesChart no encontrado');
        return;
    }
    
    const labels = data.map(item => `Decil ${item.decil_ingreso}`);
    const ingresos = data.map(item => parseFloat(item.promedio_ingreso) || 0);
    const percapita = data.map(item => parseFloat(item.promedio_per_capita) || 0);
    
    if (charts.distribucionDeciles) charts.distribucionDeciles.destroy();
    
    charts.distribucionDeciles = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Ingreso Total (MXN)',
                    data: ingresos,
                    backgroundColor: '#3498DB',
                    borderColor: '#2980B9',
                    borderWidth: 1,
                    yAxisID: 'y'
                },
                {
                    label: 'Ingreso Per Cápita (MXN)',
                    data: percapita,
                    backgroundColor: '#E74C3C',
                    borderColor: '#C0392B',
                    borderWidth: 1,
                    yAxisID: 'y1'
                }
            ]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    type: 'linear',
                    display: true,
                    position: 'left',
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return  value.toLocaleString();
                        }
                    }
                },
                y1: {
                    type: 'linear',
                    display: true,
                    position: 'right',
                    beginAtZero: true,
                    grid: {
                        drawOnChartArea: false,
                    },
                    ticks: {
                        callback: function(value) {
                            return value.toLocaleString();
                        }
                    }
                }
            }
        }
    });
}

function createFuentesIngresoChart(data) {
    const ctx = document.getElementById('fuentesIngresoChart');
    if (!ctx) {
        console.error('Canvas fuentesIngresoChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.fuente_ingreso);
    const montos = data.map(item => parseFloat(item.promedio_monto) || 0);
    const porcentajes = data.map(item => parseFloat(item.porcentaje_del_total) || 0);
    
    if (charts.fuentesIngreso) charts.fuentesIngreso.destroy();
    
    charts.fuentesIngreso = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: porcentajes,
                backgroundColor: COLORS.primary.slice(0, labels.length),
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: {
            ...getBaseChartConfig('doughnut'),
            plugins: {
                ...getBaseChartConfig('doughnut').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const index = context.dataIndex;
                            return [
                                `${context.label}: ${context.parsed}%`,
                                `Monto promedio: ${montos[index].toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createGastoFamiliarChart(data) {
    const ctx = document.getElementById('gastoFamiliarChart');
    if (!ctx) {
        console.error('Canvas gastoFamiliarChart no encontrado');
        return;
    }
    
    const gastos = [
        { label: 'Alimentación', valor: parseFloat(data.promedio_gasto_alimentacion) || 0 },
        { label: 'Vivienda', valor: parseFloat(data.promedio_gasto_vivienda) || 0 },
        { label: 'Salud', valor: parseFloat(data.promedio_gasto_salud) || 0 },
        { label: 'Educación', valor: parseFloat(data.promedio_gasto_educacion) || 0 }
    ];
    
    const labels = gastos.map(item => item.label);
    const valores = gastos.map(item => item.valor);
    
    if (charts.gastoFamiliar) charts.gastoFamiliar.destroy();
    
    charts.gastoFamiliar = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Gasto Promedio (MXN)',
                data: valores,
                backgroundColor: COLORS.primary.slice(0, labels.length),
                borderColor: COLORS.primary.slice(0, labels.length),
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return value.toLocaleString();
                        }
                    }
                }
            },
            plugins: {
                ...getBaseChartConfig('bar').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const total = parseFloat(data.promedio_gasto_total) || 0;
                            const porcentaje = total > 0 ? ((context.parsed.y / total) * 100).toFixed(1) : 0;
                            return [
                                `${context.label}: ${context.parsed.y.toLocaleString()}`,
                                `Porcentaje del total: ${porcentaje}%`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createIngresoPerCapitaChart(data) {
    const ctx = document.getElementById('ingresoPerCapitaChart');
    if (!ctx) {
        console.error('Canvas ingresoPerCapitaChart no encontrado');
        return;
    }
    
    // Ordenar por ingreso per cápita y tomar los primeros 15 estados
    const sortedData = [...data].sort((a, b) => parseFloat(b.promedio_ingreso_per_capita) - parseFloat(a.promedio_ingreso_per_capita));
    const topEstados = sortedData.slice(0, 15);
    
    const labels = topEstados.map(item => item.nombre_estado);
    const valores = topEstados.map(item => parseFloat(item.promedio_ingreso_per_capita) || 0);
    const regiones = topEstados.map(item => item.region);
    
    const backgroundColors = regiones.map(region => COLORS.regiones[region] || '#95A5A6');
    
    if (charts.ingresoPerCapita) charts.ingresoPerCapita.destroy();
    
    charts.ingresoPerCapita = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Ingreso Per Cápita (MXN)',
                data: valores,
                backgroundColor: backgroundColors,
                borderColor: backgroundColors,
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            indexAxis: 'y',
            scales: {
                x: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return   value.toLocaleString();
                        }
                    }
                }
            },
            plugins: {
                ...getBaseChartConfig('bar').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const index = context.dataIndex;
                            const dataPoint = topEstados[index];
                            return [
                                `Per cápita: ${context.parsed.x.toLocaleString()}`,
                                `Región: ${dataPoint.region}`,
                                `Hogares: ${parseInt(dataPoint.total_hogares).toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

// ========== GRÁFICAS DEL TAB 5: POBREZA LABORAL ==========

async function loadPobrezaLaboral(year) {
    try {
        console.log('Cargando datos de pobreza laboral para año:', year);
        
        // 5.1 Ingreso Laboral Insuficiente
        const ingresoData = await fetchData(`laboral/ingreso-insuficiente/${year}`);
        if (ingresoData.datos) {
            createIngresoInsuficienteChart(ingresoData.datos);
        }
        
        // 5.2 Empleo Formal vs Informal
        const empleoData = await fetchData(`laboral/formal-informal/${year}`);
        if (empleoData.datos && empleoData.datos.length > 0) {
            createEmpleoFormalInformalChart(empleoData.datos);
        }
        
        // 5.3 Evolución Bajo Línea de Pobreza
        const evolucionData = await fetchData(`laboral/evolucion-linea-pobreza/${year}`);
        if (evolucionData.datos) {
            createEvolucionLineaPobrezaChart(evolucionData.datos);
        }
        
        // 5.4 Rural vs Urbana
        const ruralUrbanaData = await fetchData(`laboral/rural-urbana/${year}`);
        if (ruralUrbanaData.datos && ruralUrbanaData.datos.length > 0) {
            createRuralUrbanaChart(ruralUrbanaData.datos);
        }
        
        console.log('Datos de pobreza laboral cargados correctamente');
        
    } catch (error) {
        showError('Error cargando datos de pobreza laboral: ' + error.message);
    }
}

function createIngresoInsuficienteChart(data) {
    const ctx = document.getElementById('ingresoInsuficienteChart');
    if (!ctx) {
        console.error('Canvas ingresoInsuficienteChart no encontrado');
        return;
    }
    
    const total = parseInt(data.total_personas) || 0;
    const bajoLinea = parseInt(data.bajo_linea_pobreza) || 0;
    const sobreLinea = total - bajoLinea;
    const porcentajeBajo = parseFloat(data.porcentaje_bajo_linea) || 0;
    
    if (charts.ingresoInsuficiente) charts.ingresoInsuficiente.destroy();
    
    charts.ingresoInsuficiente = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Bajo línea de pobreza', 'Sobre línea de pobreza'],
            datasets: [{
                data: [porcentajeBajo, 100 - porcentajeBajo],
                backgroundColor: ['#E74C3C', '#2ECC71'],
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: {
            ...getBaseChartConfig('doughnut'),
            plugins: {
                ...getBaseChartConfig('doughnut').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const personas = context.dataIndex === 0 ? bajoLinea : sobreLinea;
                            return [
                                `${context.label}: ${context.parsed}%`,
                                `Personas: ${personas.toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createEmpleoFormalInformalChart(data) {
    const ctx = document.getElementById('empleoFormalInformalChart');
    if (!ctx) {
        console.error('Canvas empleoFormalInformalChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.tipo_empleo);
    const porcentajes = data.map(item => parseFloat(item.porcentaje) || 0);
    const ingresos = data.map(item => parseFloat(item.promedio_ingreso_laboral) || 0);
    
    if (charts.empleoFormalInformal) charts.empleoFormalInformal.destroy();
    
    charts.empleoFormalInformal = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Porcentaje de Población (%)',
                    data: porcentajes,
                    backgroundColor: '#3498DB',
                    borderColor: '#2980B9',
                    borderWidth: 1,
                    yAxisID: 'y'
                },
                {
                    label: 'Ingreso Promedio (MXN)',
                    data: ingresos,
                    backgroundColor: '#E74C3C',
                    borderColor: '#C0392B',
                    borderWidth: 1,
                    yAxisID: 'y1'
                }
            ]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    type: 'linear',
                    display: true,
                    position: 'left',
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                },
                y1: {
                    type: 'linear',
                    display: true,
                    position: 'right',
                    beginAtZero: true,
                    grid: {
                        drawOnChartArea: false,
                    },
                    ticks: {
                        callback: function(value) {
                            return value.toLocaleString();
                        }
                    }
                }
            }
        }
    });
}

function createEvolucionLineaPobrezaChart(data) {
    const ctx = document.getElementById('evolucionLineaPobrezaChart');
    if (!ctx) {
        console.error('Canvas evolucionLineaPobrezaChart no encontrado');
        return;
    }
    
    const ingresosBajo = parseFloat(data.promedio_ingreso_bajo_linea) || 0;
    const ingresosSobre = parseFloat(data.promedio_ingreso_sobre_linea) || 0;
    const porcentajeBajo = parseFloat(data.porcentaje_bajo_linea) || 0;
    
    if (charts.evolucionLineaPobreza) charts.evolucionLineaPobreza.destroy();
    
    charts.evolucionLineaPobreza = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: ['Bajo línea de pobreza', 'Sobre línea de pobreza'],
            datasets: [{
                label: 'Ingreso Laboral Promedio (MXN)',
                data: [ingresosBajo, ingresosSobre],
                backgroundColor: ['#E74C3C', '#2ECC71'],
                borderColor: ['#C0392B', '#27AE60'],
                borderWidth: 1
            }]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return  value.toLocaleString();
                        }
                    }
                }
            },
            plugins: {
                ...getBaseChartConfig('bar').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const personas = parseInt(data.personas_bajo_linea) || 0;
                            const total = parseInt(data.poblacion_total) || 0;
                            const count = context.dataIndex === 0 ? personas : total - personas;
                            return [
                                `Ingreso promedio: ${context.parsed.y.toLocaleString()}`,
                                `Personas: ${count.toLocaleString()}`,
                                `Porcentaje: ${context.dataIndex === 0 ? porcentajeBajo : (100 - porcentajeBajo).toFixed(1)}%`
                            ];
                        }
                    }
                }
            }
        }
    });
}

function createRuralUrbanaChart(data) {
    const ctx = document.getElementById('ruralUrbanaChart');
    if (!ctx) {
        console.error('Canvas ruralUrbanaChart no encontrado');
        return;
    }
    
    const labels = data.map(item => item.tipo_zona);
    const porcentajeBajo = data.map(item => parseFloat(item.porcentaje_bajo_linea) || 0);
    const porcentajeInformal = data.map(item => parseFloat(item.porcentaje_informal) || 0);
    const ingresos = data.map(item => parseFloat(item.promedio_ingreso_laboral) || 0);
    
    if (charts.ruralUrbana) charts.ruralUrbana.destroy();
    
    charts.ruralUrbana = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Bajo línea pobreza (%)',
                    data: porcentajeBajo,
                    backgroundColor: '#E74C3C',
                    borderColor: '#C0392B',
                    borderWidth: 1
                },
                {
                    label: 'Empleo informal (%)',
                    data: porcentajeInformal,
                    backgroundColor: '#F39C12',
                    borderColor: '#E67E22',
                    borderWidth: 1
                }
            ]
        },
        options: {
            ...getBaseChartConfig('bar'),
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        }
                    }
                }
            },
            plugins: {
                ...getBaseChartConfig('bar').plugins,
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const index = context.dataIndex;
                            const dataPoint = data[index];
                            return [
                                `${context.dataset.label}: ${context.parsed.y}%`,
                                `Ingreso promedio: ${ingresos[index].toLocaleString()}`,
                                `Total personas: ${parseInt(dataPoint.total_personas).toLocaleString()}`
                            ];
                        }
                    }
                }
            }
        }
    });
}

// ========== TAB NAVIGATION ==========

function initTabNavigation() {
    const tabButtons = document.querySelectorAll('.tab-button');
    const tabContents = document.querySelectorAll('.tab-content');
    
    tabButtons.forEach(button => {
        button.addEventListener('click', () => {
            const tabName = button.getAttribute('data-tab');
            
            // Remover active de todos los tabs
            tabButtons.forEach(btn => btn.classList.remove('active'));
            tabContents.forEach(content => content.classList.remove('active'));
            
            // Activar tab seleccionado
            button.classList.add('active');
            const targetContent = document.getElementById(`${tabName}-content`);
            if (targetContent) {
                targetContent.classList.add('active');
            }
            
            // Cargar datos del tab si hay un año seleccionado
            if (currentYear) {
                loadTabData(tabName, currentYear);
            }
        });
    });
    
    // Activar el primer tab por defecto
    const firstTab = tabButtons[0];
    if (firstTab) {
        firstTab.click();
    }
}

async function loadTabData(tabName, year) {
    try {
        // Destruir gráficas anteriores del tab
        destroyTabCharts(tabName);
        
        switch(tabName) {
            case 'pobreza':
                await loadPobrezaGeneral(year);
                break;
            case 'carencias':
                await loadCarenciasSociales(year);
                break;
            case 'multidimensional':
                await loadMultidimensional(year);
                break;
            case 'ingresos':
                await loadIngresosGastos(year);
                break;
            case 'laboral':
                await loadPobrezaLaboral(year);
                break;
            default:
                console.warn('Tab no reconocido:', tabName);
        }
    } catch (error) {
        showError(`Error cargando datos del tab ${tabName}: ${error.message}`);
    }
}

function destroyTabCharts(tabName) {
    const tabChartMappings = {
        'pobreza': ['pobrezaGenero', 'pobrezaEdad', 'pobrezaEducacion', 'pobrezaEstado'],
        'carencias': ['carenciasSalud', 'carenciasSeguridad', 'carenciasServicios', 'carenciasAlimentacion'],
        'multidimensional': ['rezagoEducativo', 'calidadVivienda', 'tiposPobreza', 'concentracion'],
        'ingresos': ['distribucionDeciles', 'fuentesIngreso', 'gastoFamiliar', 'ingresoPerCapita'],
        'laboral': ['ingresoInsuficiente', 'empleoFormalInformal', 'evolucionLineaPobreza', 'ruralUrbana']
    };
    
    const chartsToDestroy = tabChartMappings[tabName] || [];
    
    chartsToDestroy.forEach(chartKey => {
        if (charts[chartKey] && typeof charts[chartKey].destroy === 'function') {
            try {
                charts[chartKey].destroy();
                charts[chartKey] = null;
            } catch (e) {
                console.warn(`Error destroying chart ${chartKey}:`, e);
            }
        }
    });
}

// ========== LOAD DASHBOARD DATA ==========

async function loadDashboardData(year) {
    currentYear = year;
    updateYearDisplay(year);
    
    try {
        showLoading(true);
        
        // Cargar datos del tab activo
        const activeTab = document.querySelector('.tab-button.active');
        if (activeTab) {
            const tabName = activeTab.getAttribute('data-tab');
            await loadTabData(tabName, year);
        } else {
            // Por defecto cargar tab de pobreza
            await loadPobrezaGeneral(year);
        }
        
        console.log(`Dashboard cargado correctamente para el año ${year}`);
        
    } catch (error) {
        showError(`Error cargando datos para el año ${year}: ${error.message}`);
    } finally {
        showLoading(false);
    }
}

// ========== UTILITY FUNCTIONS ==========

function formatNumber(number) {
    return new Intl.NumberFormat('es-MX').format(number);
}

function formatCurrency(number) {
    return new Intl.NumberFormat('es-MX', {
        style: 'currency',
        currency: 'MXN',
        minimumFractionDigits: 0,
        maximumFractionDigits: 0
    }).format(number);
}

function formatPercentage(number) {
    return new Intl.NumberFormat('es-MX', {
        style: 'percent',
        minimumFractionDigits: 1,
        maximumFractionDigits: 1
    }).format(number / 100);
}

// ========== EXPORT FUNCTIONS ==========

function exportChartAsImage(chartId, filename) {
    const chart = charts[chartId];
    if (!chart) {
        showError('Gráfica no encontrada para exportar');
        return;
    }
    
    const url = chart.toBase64Image();
    const link = document.createElement('a');
    link.download = filename || `${chartId}_${currentYear}.png`;
    link.href = url;
    link.click();
}

function exportAllChartsInTab() {
    const activeTab = document.querySelector('.tab-button.active');
    if (!activeTab) return;
    
    const tabName = activeTab.getAttribute('data-tab');
    const tabCharts = Object.keys(charts).filter(key => charts[key] !== null);
    
    tabCharts.forEach(chartKey => {
        setTimeout(() => {
            exportChartAsImage(chartKey, `${tabName}_${chartKey}_${currentYear}.png`);
        }, 100 * tabCharts.indexOf(chartKey));
    });
}

// ========== INITIALIZATION ==========

document.addEventListener('DOMContentLoaded', async () => {
    try {
        console.log('Inicializando dashboard SISE...');
        
        // Verificar que Chart.js esté disponible
        if (typeof Chart === 'undefined') {
            throw new Error('Chart.js no está cargado. Verifique que la librería esté incluida.');
        }
        
        // Configurar Chart.js globalmente
        Chart.defaults.font.family = 'Arial, sans-serif';
        Chart.defaults.font.size = 12;
        Chart.defaults.color = '#333';
        
        // Inicializar navegación de tabs
        initTabNavigation();
        
        // Cargar años disponibles
        await loadAvailableYears();
        
        // Event listener para cambio de año
        const yearSelect = document.getElementById('yearSelect');
        if (yearSelect) {
            yearSelect.addEventListener('change', (e) => {
                if (e.target.value) {
                    loadDashboardData(parseInt(e.target.value));
                }
            });
        }
        
        // Event listeners para botones de exportación
        const exportButton = document.getElementById('exportButton');
        if (exportButton) {
            exportButton.addEventListener('click', exportAllChartsInTab);
        }
        
        console.log('Dashboard SISE inicializado correctamente');
        
    } catch (error) {
        showError('Error inicializando dashboard: ' + error.message);
        console.error('Error de inicialización:', error);
    }
});