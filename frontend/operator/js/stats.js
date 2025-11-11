// stats.js - Statistik Dashboard Logic

// Mock-Daten für Top Städte
const topCities = [
    { rank: 1, city: "Zweibrücken", bookings: 342 },
    { rank: 2, city: "Mannheim", bookings: 298 },
    { rank: 3, city: "Kaiserslautern", bookings: 267 },
    { rank: 4, city: "Homburg", bookings: 189 },
    { rank: 5, city: "Saarbrücken", bookings: 151 }
];

// Mock-Daten für Buchungen nach Monat
const monthlyData = [
    { month: 'Jan', bookings: 34 },
    { month: 'Feb', bookings: 56 },
    { month: 'Mär', bookings: 113 },
    { month: 'Apr', bookings: 220 },
    { month: 'Mai', bookings: 143 },
    { month: 'Jun', bookings: 88 },
    { month: 'Jul', bookings: 165 },
    { month: 'Aug', bookings: 103 },
    { month: 'Sep', bookings: 187 },
    { month: 'Okt', bookings: 158 },
    { month: 'Nov', bookings: 214 },
    { month: 'Dez', bookings: 340 }
];

// Tabelle füllen
function populateTable() {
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

// CSV Export Funktionen
function exportTopCities() {
    const csv = convertToCSV(topCities, ['Rang', 'Stadt', 'Buchungen']);
    downloadCSV(csv, 'top_staedte.csv');
}

function exportChart(type) {
    if (type === 'monthly') {
        const csv = convertToCSV(monthlyData, ['Monat', 'Buchungen']);
        downloadCSV(csv, 'buchungen_nach_monat.csv');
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

// Beim Laden der Seite
document.addEventListener('DOMContentLoaded', () => {
    populateTable();
    createBarChart('monthlyChart', monthlyData, 'bookings', 'month');
});