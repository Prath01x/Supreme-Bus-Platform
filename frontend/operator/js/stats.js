// stats.js - Statistik Dashboard Logic

// Mock-Daten für Top Kunden
const topCustomers = [
    { rank: 1, name: "Max Mustermann", bookings: 24, revenue: 1840 },
    { rank: 2, name: "Anna Schmidt", bookings: 19, revenue: 1520 },
    { rank: 3, name: "Thomas Müller", bookings: 17, revenue: 1340 },
    { rank: 4, name: "Lisa Weber", bookings: 15, revenue: 1180 },
    { rank: 5, name: "Michael Klein", bookings: 13, revenue: 980 }
];

// Mock-Daten für Top Städte
const topCities = [
    { rank: 1, city: "Berlin", bookings: 342 },
    { rank: 2, city: "München", bookings: 298 },
    { rank: 3, city: "Hamburg", bookings: 267 },
    { rank: 4, city: "Köln", bookings: 189 },
    { rank: 5, city: "Frankfurt", bookings: 151 }
];

// Mock-Daten für Buchungen nach Monat
const monthlyData = [
    { month: 'Jan', bookings: 120 },
    { month: 'Feb', bookings: 150 },
    { month: 'Mär', bookings: 180 },
    { month: 'Apr', bookings: 220 },
    { month: 'Mai', bookings: 250 },
    { month: 'Jun', bookings: 300 },
    { month: 'Jul', bookings: 320 },
    { month: 'Aug', bookings: 290 },
    { month: 'Sep', bookings: 270 },
    { month: 'Okt', bookings: 240 },
    { month: 'Nov', bookings: 210 },
    { month: 'Dez', bookings: 190 }
];

// Mock-Daten für Wochentag
const weekdayData = [
    { day: 'Montag', bookings: 145, color: '#e11d48' },
    { day: 'Dienstag', bookings: 132, color: '#7c3aed' },
    { day: 'Mittwoch', bookings: 156, color: '#667eea' },
    { day: 'Donnerstag', bookings: 167, color: '#06b6d4' },
    { day: 'Freitag', bookings: 189, color: '#10b981' },
    { day: 'Samstag', bookings: 98, color: '#f59e0b' },
    { day: 'Sonntag', bookings: 76, color: '#ef4444' }
];

// Mock-Daten für Uhrzeit (gruppiert)
const hourlyData = [
    { time: '0-6 Uhr', bookings: 12 },
    { time: '6-9 Uhr', bookings: 145 },
    { time: '9-12 Uhr', bookings: 234 },
    { time: '12-15 Uhr', bookings: 189 },
    { time: '15-18 Uhr', bookings: 267 },
    { time: '18-21 Uhr', bookings: 198 },
    { time: '21-24 Uhr', bookings: 45 }
];

// Tabellen füllen
function populateTables() {
    // Top Kunden
    const customersBody = document.getElementById('topCustomersBody');
    topCustomers.forEach(customer => {
        const row = `
            <tr>
                <td><span class="top-badge">#${customer.rank}</span></td>
                <td><strong>${customer.name}</strong></td>
                <td>${customer.bookings}</td>
                <td>€ ${customer.revenue.toLocaleString()}</td>
            </tr>
        `;
        customersBody.innerHTML += row;
    });

    // Top Städte
    const citiesBody = document.getElementById('topCitiesBody');
    topCities.forEach(city => {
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

// Balkendiagramm erstellen
function createBarChart(containerId, data, dataKey, labelKey) {
    const chartContainer = document.getElementById(containerId);
    const maxValue = Math.max(...data.map(d => d[dataKey]));

    data.forEach(item => {
        const barContainer = document.createElement('div');
        barContainer.className = 'bar-container';

        const bar = document.createElement('div');
        bar.className = 'bar';
        const height = (item[dataKey] / maxValue) * 100;
        bar.style.height = height + '%';

        const barValue = document.createElement('span');
        barValue.className = 'bar-value';
        barValue.textContent = item[dataKey];
        bar.appendChild(barValue);

        const label = document.createElement('div');
        label.className = 'bar-label';
        label.textContent = item[labelKey];

        barContainer.appendChild(bar);
        barContainer.appendChild(label);
        chartContainer.appendChild(barContainer);
    });
}

// SVG Kuchendiagramm erstellen
function createPieChart() {
    const svg = document.getElementById('weekdayPieChart');
    const legend = document.getElementById('weekdayLegend');
    const centerX = 150;
    const centerY = 150;
    const radius = 120;

    const total = weekdayData.reduce((sum, item) => sum + item.bookings, 0);
    let currentAngle = 0;

    weekdayData.forEach((item, index) => {
        const percentage = (item.bookings / total) * 100;
        const sliceAngle = (item.bookings / total) * 360;

        // Slice erstellen
        const slice = createPieSlice(centerX, centerY, radius, currentAngle, sliceAngle, item.color);
        svg.appendChild(slice);

        currentAngle += sliceAngle;

        // Legende erstellen
        const legendItem = document.createElement('div');
        legendItem.className = 'legend-item';
        legendItem.innerHTML = `
            <div class="legend-color" style="background: ${item.color}"></div>
            <span class="legend-label">${item.day}</span>
            <span class="legend-value">${item.bookings} (${percentage.toFixed(1)}%)</span>
        `;
        legend.appendChild(legendItem);
    });
}

// Hilfsfunktion für Pie Slice
function createPieSlice(cx, cy, radius, startAngle, angle, color) {
    const startRad = (startAngle - 90) * Math.PI / 180;
    const endRad = (startAngle + angle - 90) * Math.PI / 180;

    const x1 = cx + radius * Math.cos(startRad);
    const y1 = cy + radius * Math.sin(startRad);
    const x2 = cx + radius * Math.cos(endRad);
    const y2 = cy + radius * Math.sin(endRad);

    const largeArc = angle > 180 ? 1 : 0;

    const path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
    const d = [
        `M ${cx} ${cy}`,
        `L ${x1} ${y1}`,
        `A ${radius} ${radius} 0 ${largeArc} 1 ${x2} ${y2}`,
        'Z'
    ].join(' ');

    path.setAttribute('d', d);
    path.setAttribute('fill', color);
    path.setAttribute('class', 'pie-slice');

    return path;
}

// CSV Export Funktionen
function exportTopCustomers() {
    const csv = convertToCSV(topCustomers, ['Rang', 'Name', 'Buchungen', 'Gesamtumsatz']);
    downloadCSV(csv, 'top_kunden.csv');
}

function exportTopCities() {
    const csv = convertToCSV(topCities, ['Rang', 'Stadt', 'Buchungen']);
    downloadCSV(csv, 'top_staedte.csv');
}

function exportChart(type) {
    let csv, filename;

    switch(type) {
        case 'monthly':
            csv = convertToCSV(monthlyData, ['Monat', 'Buchungen']);
            filename = 'buchungen_nach_monat.csv';
            break;
        case 'weekday':
            csv = convertToCSV(weekdayData, ['Wochentag', 'Buchungen']);
            filename = 'buchungen_nach_wochentag.csv';
            break;
        case 'hourly':
            csv = convertToCSV(hourlyData, ['Uhrzeit', 'Buchungen']);
            filename = 'buchungen_nach_uhrzeit.csv';
            break;
    }

    if (csv && filename) {
        downloadCSV(csv, filename);
    }
}

function convertToCSV(data, headers) {
    let csv = headers.join(',') + '\n';
    data.forEach(row => {
        const values = [];
        for (let key in row) {
            if (key !== 'color') {
                values.push(row[key]);
            }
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

// Export & Filter Funktionen

let currentTimeRange = 'lastMonth';
let selectedCities = [];

function toggleExportPanel() {
    const content = document.getElementById('exportPanelContent');
    const icon = document.getElementById('panelToggleIcon');

    if (content.classList.contains('collapsed')) {
        content.classList.remove('collapsed');
        icon.textContent = '▼';
    } else {
        content.classList.add('collapsed');
        icon.textContent = '▶';
    }
}

function setTimeRange(range) {
    currentTimeRange = range;

    // Alle Buttons deaktivieren
    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    // Aktiven Button markieren
    event.target.classList.add('active');

    // Custom Date Range anzeigen/verstecken
    const customRange = document.getElementById('customDateRange');
    if (range === 'custom') {
        customRange.style.display = 'block';
    } else {
        customRange.style.display = 'none';
    }

    updateFilterSummary();
}

function addCityTag(city) {
    city = city.trim();

    // Prüfen ob Stadt schon existiert oder leer ist
    if (!city || selectedCities.includes(city)) {
        return;
    }

    selectedCities.push(city);
    renderCityTags();
    updateFilterSummary();

    // Input leeren
    document.getElementById('cityInput').value = '';
}

function removeCityTag(city) {
    selectedCities = selectedCities.filter(c => c !== city);
    renderCityTags();
    updateFilterSummary();
}

function renderCityTags() {
    const container = document.getElementById('cityTags');
    container.innerHTML = '';

    selectedCities.forEach(city => {
        const tag = document.createElement('div');
        tag.className = 'city-tag';
        tag.innerHTML = `
            <span>${city}</span>
            <button class="city-tag-remove" onclick="removeCityTag('${city}')" title="Entfernen">×</button>
        `;
        container.appendChild(tag);
    });
}

function setupCityInput() {
    const input = document.getElementById('cityInput');

    // Enter-Taste
    input.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            addCityTag(input.value);
        }
    });

    // Auswahl aus Datalist
    input.addEventListener('change', () => {
        if (input.value) {
            addCityTag(input.value);
        }
    });
}

function updateFilterSummary() {
    const summaryText = document.getElementById('filterSummaryText');
    let parts = [];

    // Zeitraum
    const timeRangeNames = {
        'lastWeek': 'Letzte Woche',
        'lastMonth': 'Letzter Monat',
        'last3Months': 'Letzte 3 Monate',
        'lastYear': 'Letztes Jahr',
        'custom': 'Benutzerdefiniert'
    };
    parts.push(timeRangeNames[currentTimeRange]);

    // Datentypen
    const dataTypes = [];
    if (document.getElementById('exportBookings').checked) dataTypes.push('Buchungen');
    if (document.getElementById('exportCustomers').checked) dataTypes.push('Kunden');
    if (document.getElementById('exportRevenue').checked) dataTypes.push('Umsatz');

    if (dataTypes.length > 0) {
        parts.push(dataTypes.join(', '));
    }

    // Städte
    if (selectedCities.length > 0) {
        parts.push('Städte: ' + selectedCities.join(', '));
    }

    // Status Filter
    const status = document.getElementById('statusFilter').value;
    if (status) {
        const statusNames = {
            'confirmed': 'Bestätigt',
            'cancelled': 'Storniert',
            'pending': 'Ausstehend'
        };
        parts.push('Status: ' + statusNames[status]);
    }

    // Mindestumsatz
    const minRevenue = document.getElementById('minRevenueFilter').value;
    if (minRevenue) {
        parts.push('Min. ' + minRevenue + ' Euro');
    }

    summaryText.textContent = parts.join(' | ');
}

function exportFilteredData() {
    const filters = getActiveFilters();

    // Daten sammeln
    let exportData = [];

    if (filters.exportBookings) {
        exportData.push(['=== BUCHUNGEN ===']);
        exportData.push(['Buchungs-ID', 'Kunde', 'Datum', 'Betrag', 'Status', 'Stadt']);

        // Mock-Daten - hier würden echte gefilterte Daten kommen
        if (selectedCities.length === 0 || selectedCities.includes('Berlin')) {
            exportData.push(['B001', 'Max Mustermann', '2024-11-01', '45.50', 'Bestätigt', 'Berlin']);
        }
        if (selectedCities.length === 0 || selectedCities.includes('München')) {
            exportData.push(['B002', 'Anna Schmidt', '2024-11-02', '38.20', 'Bestätigt', 'München']);
        }
    }

    if (filters.exportCustomers) {
        exportData.push(['']);
        exportData.push(['=== KUNDEN ===']);
        exportData.push(['Kunden-ID', 'Name', 'Stadt', 'Registriert', 'Anzahl Buchungen']);

        if (selectedCities.length === 0 || selectedCities.includes('Berlin')) {
            exportData.push(['K001', 'Max Mustermann', 'Berlin', '2024-01-15', '24']);
        }
        if (selectedCities.length === 0 || selectedCities.includes('München')) {
            exportData.push(['K002', 'Anna Schmidt', 'München', '2024-02-20', '19']);
        }
    }

    if (filters.exportRevenue) {
        exportData.push(['']);
        exportData.push(['=== UMSATZDATEN ===']);
        exportData.push(['Zeitraum', 'Gesamtumsatz', 'Anzahl Buchungen', 'Durchschnitt']);
        exportData.push([filters.timeRangeName, '45230', '1247', '36.28']);
    }

    // CSV erstellen
    const csv = exportData.map(row => row.join(',')).join('\n');
    const timestamp = new Date().toISOString().slice(0, 10);
    const filename = `export_${filters.timeRange}_${timestamp}.csv`;

    downloadCSV(csv, filename);
}

function getActiveFilters() {
    return {
        timeRange: currentTimeRange,
        timeRangeName: {
            'lastWeek': 'Letzte Woche',
            'lastMonth': 'Letzter Monat',
            'last3Months': 'Letzte 3 Monate',
            'lastYear': 'Letztes Jahr',
            'custom': 'Benutzerdefiniert'
        }[currentTimeRange],
        dateFrom: document.getElementById('dateFrom')?.value,
        dateTo: document.getElementById('dateTo')?.value,
        cities: selectedCities,
        status: document.getElementById('statusFilter').value,
        minRevenue: document.getElementById('minRevenueFilter').value,
        exportBookings: document.getElementById('exportBookings').checked,
        exportCustomers: document.getElementById('exportCustomers').checked,
        exportRevenue: document.getElementById('exportRevenue').checked
    };
}

function resetFilters() {
    // Zeitraum zurücksetzen
    currentTimeRange = 'lastMonth';
    document.querySelectorAll('.filter-btn').forEach(btn => btn.classList.remove('active'));
    document.querySelectorAll('.filter-btn')[1].classList.add('active');

    // Städte zurücksetzen
    selectedCities = [];
    renderCityTags();

    // Checkboxen zurücksetzen
    document.getElementById('exportBookings').checked = true;
    document.getElementById('exportCustomers').checked = false;
    document.getElementById('exportRevenue').checked = false;

    // Dropdowns zurücksetzen
    document.getElementById('statusFilter').value = '';
    document.getElementById('minRevenueFilter').value = '';
    document.getElementById('cityInput').value = '';

    // Custom Dates verstecken
    document.getElementById('customDateRange').style.display = 'none';
    document.getElementById('dateFrom').value = '';
    document.getElementById('dateTo').value = '';

    updateFilterSummary();
}

// Event Listener für Filter-Updates
document.addEventListener('DOMContentLoaded', () => {
    // Bestehende Initialisierung...
    populateTables();
    createBarChart('monthlyChart', monthlyData, 'bookings', 'month');
    createBarChart('hourlyChart', hourlyData, 'bookings', 'time');
    createPieChart();

    // City Input Setup
    setupCityInput();

    // Filter Event Listener
    document.getElementById('statusFilter')?.addEventListener('change', updateFilterSummary);
    document.getElementById('minRevenueFilter')?.addEventListener('input', updateFilterSummary);
    document.getElementById('exportBookings')?.addEventListener('change', updateFilterSummary);
    document.getElementById('exportCustomers')?.addEventListener('change', updateFilterSummary);
    document.getElementById('exportRevenue')?.addEventListener('change', updateFilterSummary);

    // Initial Summary
    updateFilterSummary();
});