// stats.js - Statistik Dashboard Logic

let currentFilter = 'month';
let customStartDate = null;
let customEndDate = null;

// Mock-Daten für Top Städte
const topCitiesAll = [
    { rank: 1, city: "Berlin", bookings: 342 },
    { rank: 2, city: "München", bookings: 298 },
    { rank: 3, city: "Hamburg", bookings: 267 },
    { rank: 4, city: "Köln", bookings: 189 },
    { rank: 5, city: "Frankfurt", bookings: 151 }
];

// Mock-Daten für Buchungen (verschiedene Zeiträume)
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

// KPI Daten nach Filter
const kpiDataByFilter = {
    all: { totalBookings: 2740, fleetSize: 18, utilization: 67 },
    month: { totalBookings: 210, fleetSize: 18, utilization: 65 },
    week: { totalBookings: 139, fleetSize: 18, utilization: 71 },
    day: { totalBookings: 47, fleetSize: 18, utilization: 58 }
};

// Event Listener
document.addEventListener('DOMContentLoaded', () => {
    // Click Handler für Zeit-Buttons
    document.querySelectorAll('.time-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const filter = this.getAttribute('data-filter');
            setTimeFilter(filter, this);
        });
    });

    // Auto-Update bei Datum-Änderung
    document.getElementById('startDate').addEventListener('change', handleCustomDateChange);
    document.getElementById('endDate').addEventListener('change', handleCustomDateChange);

    // Initial laden
    updateDashboard();
});

// Custom Date Change Handler
function handleCustomDateChange() {
    const startDate = document.getElementById('startDate').value;
    const endDate = document.getElementById('endDate').value;

    if (startDate && endDate) {
        customStartDate = startDate;
        customEndDate = endDate;
        updateDashboard();
    }
}

// Zeitraum Filter setzen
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

// Dashboard aktualisieren
function updateDashboard() {
    updatePeriodDisplay();
    updateKPIs();

    // Diagramm bei 24h verstecken
    const chartSection = document.getElementById('bookingsChartSection');
    if (currentFilter === 'day') {
        chartSection.style.display = 'none';
    } else {
        chartSection.style.display = 'block';
        renderBookingsChart();
    }

    renderTopCities();
}

// Zeitraum-Anzeige aktualisieren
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

// KPIs aktualisieren
function updateKPIs() {
    const kpiData = kpiDataByFilter[currentFilter] || kpiDataByFilter.month;

    document.getElementById('totalBookings').textContent = kpiData.totalBookings.toLocaleString();
    document.getElementById('fleetSize').textContent = kpiData.fleetSize;
    document.getElementById('busUtilization').textContent = kpiData.utilization + '%';
    document.getElementById('utilizationBar').style.width = kpiData.utilization + '%';
}

// Buchungs-Diagramm rendern
function renderBookingsChart() {
    const chartContainer = document.getElementById('bookingsChart');
    const titleElement = document.getElementById('chartTitle');
    chartContainer.innerHTML = '';

    const chartData = bookingDataByFilter[currentFilter] || bookingDataByFilter.month;
    const data = chartData.data;

    // Titel aktualisieren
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
}

// Top Städte rendern
function renderTopCities() {
    const citiesBody = document.getElementById('topCitiesBody');
    citiesBody.innerHTML = '';

    topCitiesAll.forEach(city => {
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

// PDF Export
function exportToPDF() {
    window.print();
}

// CSV Export Funktionen
function exportTopCities() {
    const csv = convertToCSV(topCitiesAll, ['Rang', 'Stadt', 'Buchungen']);
    downloadCSV(csv, `top_staedte_${currentFilter}.csv`);
}

function exportChart(type) {
    if (type === 'bookings') {
        const chartData = bookingDataByFilter[currentFilter] || bookingDataByFilter.month;
        const csvData = chartData.data.map(item => ({
            Zeitraum: item.label,
            Buchungen: item.bookings
        }));
        const csv = convertToCSV(csvData, ['Zeitraum', 'Buchungen']);
        downloadCSV(csv, `buchungen_${currentFilter}.csv`);
    }
}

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

function downloadCSV(csv, filename) {
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    window.URL.revokeObjectURL(url);
}