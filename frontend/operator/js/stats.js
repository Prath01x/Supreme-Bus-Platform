// ============================================
// STATISTIK DASHBOARD - Supreme Bus Travelling
// ============================================
// Diese Datei verwaltet das Statistik-Dashboard mit:
// - Zeitraumfiltern (Gesamt, Monat, Woche, 24h, Custom)
// - KPI-Anzeige (Buchungen, Fuhrpark, Auslastung)
// - Dynamischen Diagrammen
// - CSV/PDF Export
//
// Status: Mock-Daten aktiv - Backend-Anbindung vorbereitet
// TODO: Backend-Controller erstellen und API-Calls aktivieren
// ============================================

// ============================================
// API KONFIGURATION
// ============================================
// Backend-Endpoint für StatistikController (ticket-shop service läuft auf Port 8082)
const API_BASE = "http://localhost:8082/api/statistik";

// API aktivieren/deaktivieren für Entwicklung
const USE_MOCK_DATA = false; // Backend ist fertig - API-Calls aktiviert

// ============================================
// GLOBALE VARIABLEN
// ============================================
let currentFilter = 'month';
let customStartDate = null;
let customEndDate = null;

// ============================================
// MOCK-DATEN (Temporär - wird durch API ersetzt)
// ============================================
// TODO: Diese Daten werden später durch Backend-Calls ersetzt

// Mock: Top Städte
// Backend DTO: { rank: number, city: string, bookings: number }
const topCitiesAll = [
    { rank: 1, city: "Berlin", bookings: 342 },
    { rank: 2, city: "München", bookings: 298 },
    { rank: 3, city: "Hamburg", bookings: 267 },
    { rank: 4, city: "Köln", bookings: 189 },
    { rank: 5, city: "Frankfurt", bookings: 151 }
];

// Mock: Buchungen nach Zeitraum
// Backend DTO: { label: string, bookings: number }
const bookingDataByFilter = {
    all: {
        title: 'Buchungen nach Monat',
        data: [
            { label: 'Jan', bookings: 120 },
            { label: 'Feb', bookings: 150 },
            { label: 'Mär', bookings: 180 },
            { label: 'Apr', bookings: 220 },
            { label: 'Mai', bookings: 250 },
            { label: 'Jun', bookings: 300 },
            { label: 'Jul', bookings: 320 },
            { label: 'Aug', bookings: 290 },
            { label: 'Sep', bookings: 270 },
            { label: 'Okt', bookings: 240 },
            { label: 'Nov', bookings: 210 },
            { label: 'Dez', bookings: 190 }
        ]
    },
    month: {
        title: 'Buchungen nach Woche',
        data: [
            { label: 'Woche 1', bookings: 52 },
            { label: 'Woche 2', bookings: 48 },
            { label: 'Woche 3', bookings: 61 },
            { label: 'Woche 4', bookings: 49 }
        ]
    },
    week: {
        title: 'Buchungen nach Tag',
        data: [
            { label: 'Mo', bookings: 18 },
            { label: 'Di', bookings: 22 },
            { label: 'Mi', bookings: 19 },
            { label: 'Do', bookings: 25 },
            { label: 'Fr', bookings: 28 },
            { label: 'Sa', bookings: 15 },
            { label: 'So', bookings: 12 }
        ]
    }
};

// Mock: KPI Daten nach Filter
// Backend DTO: { totalBookings: number, fleetSize: number, utilization: number }
const kpiDataByFilter = {
    all: { totalBookings: 2740, fleetSize: 18, utilization: 67 },
    month: { totalBookings: 210, fleetSize: 18, utilization: 65 },
    week: { totalBookings: 139, fleetSize: 18, utilization: 71 },
    day: { totalBookings: 47, fleetSize: 18, utilization: 58 }
};

// ============================================
// BACKEND API FUNKTIONEN (Vorbereitet)
// ============================================

/**
 * Holt KPI-Daten vom Backend für einen bestimmten Zeitraum
 * @param {string} filter - Zeitfilter: 'all', 'month', 'week', 'day', 'custom'
 * @param {string} startDate - Start-Datum (nur bei custom)
 * @param {string} endDate - End-Datum (nur bei custom)
 * @returns {Promise<Object>} KPI-Daten
 *
 * TODO: Backend-Endpoint erstellen
 * GET /api/statistik/kpis?filter={filter}&start={startDate}&end={endDate}
 * Response: { totalBookings: number, fleetSize: number, utilization: number }
 */
async function fetchKPIData(filter, startDate = null, endDate = null) {
    if (USE_MOCK_DATA) {
        return kpiDataByFilter[filter] || kpiDataByFilter.month;
    }

    try {
        let url = `${API_BASE}/kpis?filter=${filter}`;
        if (startDate && endDate) {
            url += `&start=${startDate}&end=${endDate}`;
        }

        const res = await fetch(url, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            throw new Error(`HTTP ${res.status}: ${res.statusText}`);
        }

        const data = await res.json();
        // Map backend field names to frontend format
        return {
            totalBookings: data.gesamtBuchungen || 0,
            fleetSize: data.fuhrparkGroesse || 0,
            utilization: data.durchschnittlicheAuslastung ? Math.round(data.durchschnittlicheAuslastung) : 0
        };
    } catch (err) {
        console.error("Fehler beim Laden der KPI-Daten:", err);
        alert("KPI-Daten konnten nicht geladen werden!");
        return kpiDataByFilter.month; // Fallback auf Mock
    }
}

/**
 * Holt Buchungsdaten für Diagramm vom Backend
 * @param {string} filter - Zeitfilter
 * @param {string} startDate - Start-Datum (nur bei custom)
 * @param {string} endDate - End-Datum (nur bei custom)
 * @returns {Promise<Object>} Chart-Daten mit title und data array
 *
 * TODO: Backend-Endpoint erstellen
 * GET /api/statistik/buchungen?filter={filter}&start={startDate}&end={endDate}
 * Response: { title: string, data: [{ label: string, bookings: number }] }
 */
async function fetchBookingData(filter, startDate = null, endDate = null) {
    if (USE_MOCK_DATA) {
        return bookingDataByFilter[filter] || bookingDataByFilter.month;
    }

    try {
        let url = `${API_BASE}/buchungen?filter=${filter}`;
        if (startDate && endDate) {
            url += `&start=${startDate}&end=${endDate}`;
        }

        const res = await fetch(url, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            throw new Error(`HTTP ${res.status}: ${res.statusText}`);
        }

        const data = await res.json();
        // Map backend format to frontend format
        return {
            title: getTitleForFilter(filter),
            data: data.labels.map((label, i) => ({
                label: label,
                bookings: data.data[i] || 0
            }))
        };
    } catch (err) {
        console.error("Fehler beim Laden der Buchungsdaten:", err);
        alert("Buchungsdaten konnten nicht geladen werden!");
        return bookingDataByFilter.month; // Fallback
    }
}

function getTitleForFilter(filter) {
    switch(filter) {
        case 'all': return 'Buchungen nach Monat';
        case 'month': return 'Buchungen nach Woche';
        case 'week': return 'Buchungen nach Tag';
        default: return 'Buchungen';
    }
}

/**
 * Holt Top 5 Städte vom Backend
 * @param {string} filter - Zeitfilter
 * @param {string} startDate - Start-Datum (nur bei custom)
 * @param {string} endDate - End-Datum (nur bei custom)
 * @returns {Promise<Array>} Top Städte
 *
 * TODO: Backend-Endpoint erstellen
 * GET /api/statistik/top-staedte?filter={filter}&start={startDate}&end={endDate}
 * Response: [{ rank: number, city: string, bookings: number }]
 */
async function fetchTopCities(filter, startDate = null, endDate = null) {
    if (USE_MOCK_DATA) {
        return topCitiesAll;
    }

    try {
        let url = `${API_BASE}/top-staedte?filter=${filter}`;
        if (startDate && endDate) {
            url += `&start=${startDate}&end=${endDate}`;
        }

        const res = await fetch(url, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            throw new Error(`HTTP ${res.status}: ${res.statusText}`);
        }

        const data = await res.json();
        // Map backend format to frontend format
        return data.map((item, index) => ({
            rank: index + 1,
            city: item.stadt || 'Unbekannt',
            bookings: item.anzahlBuchungen || 0
        }));
    } catch (err) {
        console.error("Fehler beim Laden der Top Städte:", err);
        alert("Top Städte konnten nicht geladen werden!");
        return topCitiesAll; // Fallback
    }
}

// ============================================
// EVENT LISTENER SETUP
// ============================================
document.addEventListener('DOMContentLoaded', () => {
    // Click Handler für Zeit-Buttons
    document.querySelectorAll('.time-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const filter = this.getAttribute('data-filter');
            setTimeFilter(filter, this);
        });
    });

    // Auto-Update bei Datum-Änderung (Custom Range)
    document.getElementById('startDate').addEventListener('change', handleCustomDateChange);
    document.getElementById('endDate').addEventListener('change', handleCustomDateChange);

    // Initial Dashboard laden
    updateDashboard();
});

// ============================================
// ZEITFILTER FUNKTIONEN
// ============================================

/**
 * Setzt den aktiven Zeitfilter und aktualisiert das Dashboard
 * @param {string} filter - Zeitfilter-Wert
 * @param {HTMLElement} buttonElement - Geklickter Button
 */
function setTimeFilter(filter, buttonElement) {
    currentFilter = filter;

    // Alle Buttons deaktivieren
    document.querySelectorAll('.time-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    // Aktuellen Button aktivieren
    buttonElement.classList.add('active');

    // Custom Range anzeigen/verstecken
    const customRange = document.getElementById('customRange');
    if (filter === 'custom') {
        customRange.style.display = 'block';
        // Wenn Daten schon ausgefüllt, direkt updaten
        if (document.getElementById('startDate').value && document.getElementById('endDate').value) {
            customStartDate = document.getElementById('startDate').value;
            customEndDate = document.getElementById('endDate').value;
            updateDashboard();
        }
        return;
    } else {
        customRange.style.display = 'none';
    }

    updateDashboard();
}

/**
 * Handler für Custom Date Änderungen
 * Aktualisiert Dashboard automatisch wenn beide Daten gesetzt sind
 */
function handleCustomDateChange() {
    const startDate = document.getElementById('startDate').value;
    const endDate = document.getElementById('endDate').value;

    if (startDate && endDate) {
        customStartDate = startDate;
        customEndDate = endDate;
        updateDashboard();
    }
}

/**
 * Aktualisiert Zeitraum-Anzeige
 */
function updatePeriodDisplay() {
    const periodEl = document.getElementById('currentPeriod');
    let text = 'Aktueller Zeitraum: ';

    switch(currentFilter) {
        case 'all':
            text += 'Gesamter Zeitraum';
            break;
        case 'month':
            text += 'Letzter Monat';
            break;
        case 'week':
            text += 'Letzte 7 Tage';
            break;
        case 'day':
            text += 'Letzte 24 Stunden';
            break;
        case 'custom':
            text += `${customStartDate} bis ${customEndDate}`;
            break;
    }

    periodEl.textContent = text;
}

// ============================================
// DASHBOARD UPDATE FUNKTIONEN
// ============================================

/**
 * Hauptfunktion zum Aktualisieren des gesamten Dashboards
 * Lädt alle Daten neu basierend auf aktuellem Filter
 *
 * TODO: Wenn Backend fertig, hier async/await nutzen
 */
async function updateDashboard() {
    updatePeriodDisplay();

    // TODO: Alle Funktionen async machen wenn Backend angebunden
    await updateKPIs();

    // Diagramm bei 24h verstecken
    const chartSection = document.getElementById('bookingsChartSection');
    const statsGrid = document.getElementById('statsGrid');

    if (currentFilter === 'day') {
        chartSection.style.display = 'none';
        statsGrid.style.display = 'grid';
    } else {
        chartSection.style.display = 'block';
        statsGrid.style.display = 'grid';
        await renderBookingsChart();
    }

    await renderTopCities();
}

/**
 * Aktualisiert KPI Cards (Buchungen, Fuhrpark, Auslastung)
 *
 * TODO: Backend-Call aktivieren wenn API fertig
 */
async function updateKPIs() {
    // Backend-Call (vorbereitet)
    const kpiData = await fetchKPIData(currentFilter, customStartDate, customEndDate);

    // UI aktualisieren
    document.getElementById('totalBookings').textContent = kpiData.totalBookings.toLocaleString();
    document.getElementById('fleetSize').textContent = kpiData.fleetSize;
    document.getElementById('busUtilization').textContent = kpiData.utilization + '%';
    document.getElementById('utilizationBar').style.width = kpiData.utilization + '%';
}

// ============================================
// CHART RENDERING FUNKTIONEN
// ============================================

/**
 * Rendert Buchungs-Balkendiagramm
 *
 * TODO: Backend-Call aktivieren wenn API fertig
 */
async function renderBookingsChart() {
    const chartContainer = document.getElementById('bookingsChart');
    const titleElement = document.getElementById('chartTitle');
    chartContainer.innerHTML = '';

    // Backend-Call (vorbereitet)
    const chartData = await fetchBookingData(currentFilter, customStartDate, customEndDate);
    const data = chartData.data;

    // Titel aktualisieren
    titleElement.textContent = chartData.title;

    // Diagramm zeichnen
    const maxValue = Math.max(...data.map(d => d.bookings));

    data.forEach(item => {
        const barContainer = document.createElement('div');
        barContainer.className = 'bar-container';

        const bar = document.createElement('div');
        bar.className = 'bar';
        const height = (item.bookings / maxValue) * 100;
        bar.style.height = height + '%';

        const barValue = document.createElement('span');
        barValue.className = 'bar-value';
        barValue.textContent = item.bookings;
        bar.appendChild(barValue);

        const label = document.createElement('div');
        label.className = 'bar-label';
        label.textContent = item.label;

        barContainer.appendChild(bar);
        barContainer.appendChild(label);
        chartContainer.appendChild(barContainer);
    });
}

/**
 * Rendert Top 5 Städte Tabelle
 *
 * TODO: Backend-Call aktivieren wenn API fertig
 */
async function renderTopCities() {
    const citiesBody = document.getElementById('topCitiesBody');
    citiesBody.innerHTML = '';

    // Backend-Call (vorbereitet)
    const cities = await fetchTopCities(currentFilter, customStartDate, customEndDate);

    // Tabelle füllen
    cities.forEach(city => {
        const row = `
            <tr>
                <td><span class="top-badge">#${city.rank}</span></td>
                <td><strong>${city.city}</strong></td>
                <td>${city.bookings}</td>
            </tr>
        `;
        citiesBody.innerHTML += row;
    });
}

// ============================================
// EXPORT FUNKTIONEN
// ============================================

/**
 * Exportiert aktuelle Seite als PDF via Browser-Druckfunktion
 */
function exportToPDF() {
    window.print();
}

/**
 * Exportiert Top Städte als CSV
 */
async function exportTopCities() {
    const cities = await fetchTopCities(currentFilter, customStartDate, customEndDate);
    const csv = convertToCSV(cities, ['Rang', 'Stadt', 'Buchungen']);
    downloadCSV(csv, `top_staedte_${currentFilter}.csv`);
}

/**
 * Exportiert Chart-Daten als CSV
 * @param {string} type - Chart-Typ ('bookings')
 */
async function exportChart(type) {
    if (type === 'bookings') {
        const chartData = await fetchBookingData(currentFilter, customStartDate, customEndDate);
        const csvData = chartData.data.map(item => ({
            Zeitraum: item.label,
            Buchungen: item.bookings
        }));
        const csv = convertToCSV(csvData, ['Zeitraum', 'Buchungen']);
        downloadCSV(csv, `buchungen_${currentFilter}.csv`);
    }
}

/**
 * Konvertiert Daten-Array zu CSV-String
 * @param {Array} data - Daten
 * @param {Array} headers - Spalten-Header
 * @returns {string} CSV-String
 */
function convertToCSV(data, headers) {
    let csv = headers.join(',') + '\n';
    data.forEach(row => {
        const values = [];
        for (let key in row) {
            values.push(row[key]);
        }
        csv += values.join(',') + '\n';
    });
    return csv;
}

/**
 * Triggert CSV-Download im Browser
 * @param {string} csv - CSV-Inhalt
 * @param {string} filename - Dateiname
 */
function downloadCSV(csv, filename) {
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    window.URL.revokeObjectURL(url);
}

// ============================================
// BACKEND INTEGRATION CHECKLIST
// ============================================
/*
TODO für Backend-Entwickler:

1. StatistikController erstellen in kunden-management Service

2. Endpoints implementieren:

3. CORS-Konfiguration anpassen
4. In dieser Datei ändern:
   - USE_MOCK_DATA = false setzen (Zeile 19)
   - API_BASE Port anpassen falls nötig (Zeile 16)

5. Testen mit verschiedenen Zeitfiltern

6. Mock-Daten entfernen (Zeilen 27-94) wenn alles funktioniert
*/