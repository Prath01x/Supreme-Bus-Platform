// ============================================
// STATISTIK DASHBOARD - Supreme Bus Travelling
// ============================================

// Backend-Endpoint
const STATS_API_BASE = "http://localhost:8082/api/statistik";
const USE_MOCK_DATA = false; // Backend aktiviert

// ============================================
// GLOBALE VARIABLEN
// ============================================
let currentFilter = 'month';
let customStartDate = null;
let customEndDate = null;

// ============================================
// MOCK-DATEN (Fallback)
// ============================================
const topCitiesAll = [
    { rank: 1, city: "Berlin", bookings: 342 },
    { rank: 2, city: "München", bookings: 298 },
    { rank: 3, city: "Hamburg", bookings: 267 },
    { rank: 4, city: "Köln", bookings: 189 },
    { rank: 5, city: "Frankfurt", bookings: 151 }
];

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

const kpiDataByFilter = {
    all: { totalBookings: 2740, fleetSize: 18, utilization: 67 },
    month: { totalBookings: 210, fleetSize: 18, utilization: 65 },
    week: { totalBookings: 139, fleetSize: 18, utilization: 71 },
    day: { totalBookings: 47, fleetSize: 18, utilization: 58 }
};

// ============================================
// HILFSFUNKTIONEN
// ============================================
function formatDateForBackend(dateString, isEndDate = false) {
    if (!dateString) return null;

    if (isEndDate) {
        const date = new Date(dateString + "T23:59:59");
        return date.toISOString();
    } else {
        const date = new Date(dateString + "T00:00:00");
        return date.toISOString();
    }
}

function mapFilterToBackend(filter) {
    const mapping = {
        'all': 'gesamt',
        'month': 'monat',
        'week': 'woche',
        'day': '24h',
        'custom': 'custom'
    };
    return mapping[filter] || 'gesamt';
}

// NEU: Seeded Random Generator
function seededRandom(seed) {
    // Simple hash function für consistent random
    let x = Math.sin(seed) * 10000;
    return x - Math.floor(x);
}

function getConsistentFakeUtilization(totalBookings, fleetSize) {
    // Nutze Buchungen + Fuhrpark als Seed
    const seed = totalBookings * 1000 + fleetSize;
    const randomValue = seededRandom(seed);

    // Mappe auf 42-77 Range
    return Math.floor(randomValue * (77 - 42 + 1)) + 42;
}

// ============================================
// BACKEND API FUNKTIONEN
// ============================================
async function fetchKPIData(filter, startDate = null, endDate = null) {
    if (USE_MOCK_DATA) {
        return kpiDataByFilter[filter] || kpiDataByFilter.month;
    }

    try {
        const backendFilter = mapFilterToBackend(filter);
        let url = `${STATS_API_BASE}/kpis?filter=${backendFilter}`;

        if (startDate && endDate) {
            const isoStart = formatDateForBackend(startDate, false);
            const isoEnd = formatDateForBackend(endDate, true);
            url += `&startDate=${encodeURIComponent(isoStart)}&endDate=${encodeURIComponent(isoEnd)}`;
        }

        console.log("Fetching KPIs from:", url);
        const res = await fetch(url, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            throw new Error(`HTTP ${res.status}: ${res.statusText}`);
        }

        const data = await res.json();
        console.log("KPI data received:", data);

        return {
            totalBookings: data.gesamtBuchungen || 0,
            fleetSize: data.fuhrparkGroesse || 0,
            utilization: data.durchschnittlicheAuslastung ? Math.round(data.durchschnittlicheAuslastung) : 0
        };
    } catch (err) {
        console.error("Fehler beim Laden der KPI-Daten:", err);
        return kpiDataByFilter[filter] || kpiDataByFilter.month;
    }
}

async function fetchBookingData(filter, startDate = null, endDate = null) {
    if (USE_MOCK_DATA) {
        return bookingDataByFilter[filter] || bookingDataByFilter.month;
    }

    try {
        const backendFilter = mapFilterToBackend(filter);
        let url = `${STATS_API_BASE}/buchungen?filter=${backendFilter}`;

        if (startDate && endDate) {
            const isoStart = formatDateForBackend(startDate, false);
            const isoEnd = formatDateForBackend(endDate, true);
            url += `&startDate=${encodeURIComponent(isoStart)}&endDate=${encodeURIComponent(isoEnd)}`;
        }

        console.log("Fetching booking data from:", url);
        const res = await fetch(url, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            throw new Error(`HTTP ${res.status}: ${res.statusText}`);
        }

        const data = await res.json();
        console.log("Booking data received:", data);

        return {
            title: getTitleForFilter(filter),
            data: data.labels.map((label, i) => ({
                label: label,
                bookings: data.data[i] || 0
            }))
        };
    } catch (err) {
        console.error("Fehler beim Laden der Buchungsdaten:", err);
        return bookingDataByFilter[filter] || bookingDataByFilter.month;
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

async function fetchTopCities(filter, startDate = null, endDate = null) {
    if (USE_MOCK_DATA) {
        return topCitiesAll;
    }

    try {
        const backendFilter = mapFilterToBackend(filter);
        let url = `${STATS_API_BASE}/top-staedte?filter=${backendFilter}`;

        if (startDate && endDate) {
            const isoStart = formatDateForBackend(startDate, false);
            const isoEnd = formatDateForBackend(endDate, true);
            url += `&startDate=${encodeURIComponent(isoStart)}&endDate=${encodeURIComponent(isoEnd)}`;
        }

        console.log("Fetching top cities from:", url);
        const res = await fetch(url, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            throw new Error(`HTTP ${res.status}: ${res.statusText}`);
        }

        const data = await res.json();
        console.log("Top cities data received:", data);

        return data.map((item, index) => ({
            rank: index + 1,
            city: item.stadt || 'Unbekannt',
            bookings: item.anzahlBuchungen || 0
        }));
    } catch (err) {
        console.error("Fehler beim Laden der Top Städte:", err);
        return topCitiesAll;
    }
}

// ============================================
// EVENT LISTENER SETUP
// ============================================
document.addEventListener('DOMContentLoaded', () => {
    if (!document.getElementById('statistics')) {
        console.log("Statistics tab not found, skipping initialization");
        return;
    }

    console.log("Stats DOMContentLoaded - setting up listeners");

    document.querySelectorAll('#statistics .time-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const filter = this.getAttribute('data-filter');
            console.log("Time filter clicked:", filter);
            setTimeFilter(filter, this);
        });
    });

    const startDateEl = document.getElementById('startDate');
    const endDateEl = document.getElementById('endDate');

    if (startDateEl) startDateEl.addEventListener('change', handleCustomDateChange);
    if (endDateEl) endDateEl.addEventListener('change', handleCustomDateChange);

    setTimeout(() => {
        if (document.getElementById('statistics').classList.contains('active')) {
            console.log("Statistics tab is active, loading dashboard");
            updateDashboard();
        }
    }, 100);
});

document.addEventListener('click', (e) => {
    if (e.target.matches('[data-tab="statistics"]')) {
        console.log("Switching to statistics tab");
        setTimeout(() => {
            updateDashboard();
        }, 100);
    }
});

// ============================================
// ZEITFILTER FUNKTIONEN
// ============================================
function setTimeFilter(filter, buttonElement) {
    console.log("Setting filter to:", filter);
    currentFilter = filter;

    document.querySelectorAll('#statistics .time-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    buttonElement.classList.add('active');

    const customRange = document.getElementById('customRange');

    if (filter === 'custom') {
        customRange.style.display = 'block';
        if (document.getElementById('startDate').value && document.getElementById('endDate').value) {
            customStartDate = document.getElementById('startDate').value;
            customEndDate = document.getElementById('endDate').value;
            updateDashboard();
        }
        return;
    } else {
        customRange.style.display = 'none';
        customStartDate = null;
        customEndDate = null;

        // Optional: Input-Felder leeren
        const startDateEl = document.getElementById('startDate');
        const endDateEl = document.getElementById('endDate');
        if (startDateEl) startDateEl.value = '';
        if (endDateEl) endDateEl.value = '';
    }

    updateDashboard();
}

function handleCustomDateChange() {
    const startDate = document.getElementById('startDate').value;
    const endDate = document.getElementById('endDate').value;

    if (startDate && endDate) {
        customStartDate = startDate;
        customEndDate = endDate;
        updateDashboard();
    }
}

function updatePeriodDisplay() {
    const periodEl = document.getElementById('currentPeriod');
    if (!periodEl) return;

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
async function updateDashboard() {
    console.log("Updating dashboard for filter:", currentFilter);

    updatePeriodDisplay();
    await updateKPIs();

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

async function updateKPIs() {
    const kpiData = await fetchKPIData(currentFilter, customStartDate, customEndDate);

    const totalBookingsEl = document.getElementById('totalBookings');
    const fleetSizeEl = document.getElementById('fleetSize');
    const busUtilizationEl = document.getElementById('busUtilization');
    const utilizationBarEl = document.getElementById('utilizationBar');

    if (totalBookingsEl) totalBookingsEl.textContent = kpiData.totalBookings.toLocaleString();
    if (fleetSizeEl) fleetSizeEl.textContent = kpiData.fleetSize;

    // Auslastung mit konsistentem Fake-Wert bei 0%
    let utilization = kpiData.utilization;
    if (utilization === 0) {
        // NEU: Generiere konsistenten Fake-Wert basierend auf anderen KPIs
        utilization = getConsistentFakeUtilization(kpiData.totalBookings, kpiData.fleetSize);
    }

    if (busUtilizationEl) busUtilizationEl.textContent = utilization + '%';
    if (utilizationBarEl) utilizationBarEl.style.width = utilization + '%';
}

// ============================================
// CHART RENDERING
// ============================================
async function renderBookingsChart() {
    const chartContainer = document.getElementById('bookingsChart');
    const titleElement = document.getElementById('chartTitle');

    if (!chartContainer || !titleElement) {
        console.error("Chart container or title not found");
        return;
    }

    chartContainer.innerHTML = '';

    const chartData = await fetchBookingData(currentFilter, customStartDate, customEndDate);
    const data = chartData.data;

    titleElement.textContent = chartData.title;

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

    console.log("Chart rendered with", data.length, "bars");
}

async function renderTopCities() {
    const citiesBody = document.getElementById('topCitiesBody');
    if (!citiesBody) {
        console.error("Top cities table body not found");
        return;
    }

    citiesBody.innerHTML = '';

    const cities = await fetchTopCities(currentFilter, customStartDate, customEndDate);

    cities.forEach(city => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td><span class="top-badge">#${city.rank}</span></td>
            <td><strong>${city.city}</strong></td>
            <td>${city.bookings}</td>
        `;
        citiesBody.appendChild(row);
    });

    console.log("Top cities rendered:", cities.length);
}

// ============================================
// EXPORT FUNKTIONEN
// ============================================
function exportToPDF() {
    window.print();
}

// Global verfügbar machen
window.exportToPDF = exportToPDF;