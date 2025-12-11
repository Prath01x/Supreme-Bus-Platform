// Debounce helper
function debounce(fn, wait) {
    let t; return (...args) => { clearTimeout(t); t = setTimeout(() => fn(...args), wait); };
}

// Haltestellen hinzufügen
document.getElementById('addStopBtn').onclick = () => {
    addStopField();
};


// Init map
const map = L.map('map', { zoomControl: true }).setView([52.52, 13.405], 13);
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '© OpenStreetMap contributors'
}).addTo(map);

let routingControl = null;
let startCoord = null;
let endCoord = null;
let waypoints = [];


// Update route
function updateRoute() {
    if (!startCoord || !endCoord) return;

    if (routingControl) {
        map.removeControl(routingControl);
        routingControl = null;
    }

    routingControl = L.Routing.control({
        waypoints: [
            L.latLng(startCoord.lat, startCoord.lon),
            L.latLng(endCoord.lat, endCoord.lon)
        ],
        router: L.Routing.osrmv1({ serviceUrl: 'https://router.project-osrm.org/route/v1' }),
        show: false,
        waypoints: [
            L.latLng(startCoord.lat, startCoord.lon),
            ...waypoints.filter(w => w.coord).map(w => L.latLng(w.coord.lat, w.coord.lon)),
            L.latLng(endCoord.lat, endCoord.lon)
        ],

        fitSelectedRoute: true,
        lineOptions: { styles: [{ color: '#7c3aed', opacity: 0.9, weight: 6 }] }
    }).addTo(map);

    routingControl.on('routesfound', e => {
        const r = e.routes[0].summary;
        const dist = (r.totalDistance / 1000).toFixed(2);
        const time = Math.round(r.totalTime / 60);
        document.getElementById('routeInfo').textContent = `Entfernung: ${dist} km · Dauer: ${time} min`;

        // --- Info-Bubble auf der Route ---
        // Mittelpunkt der Route holen
        const midIndex = Math.floor(e.routes[0].coordinates.length / 2);
        const midPoint = e.routes[0].coordinates[midIndex];

        // Falls alter Marker existiert, entfernen
        if (window.routeLabel) {
            map.removeLayer(window.routeLabel);
        }

        // Neuer Marker
        window.routeLabel = L.marker([midPoint.lat, midPoint.lng], {
            icon: L.divIcon({
                className: 'route-label',
                html: `<div class="bubble">${dist} km<br>${time} min</div>`,
                iconSize: [80, 40],
                iconAnchor: [40, 20]
            })
        }).addTo(map);
    });

    routingControl.on('routingerror', () => {
        document.getElementById('routeInfo').textContent = 'Fehler beim Berechnen der Route';
    });
}

// Nominatim search
async function nominatimSearch(q) {
    if (!q) return [];
    const url = `https://nominatim.openstreetmap.org/search?format=json&limit=6&q=${encodeURIComponent(q)}`;
    try {
        const res = await fetch(url, { headers: { 'Accept': 'application/json' }});
        return await res.json();
    } catch {
        return [];
    }
}

function createSuggestionList(container, items, onSelect) {
    container.innerHTML = '';
    if (!items.length) { container.style.display = 'none'; return; }

    items.forEach(it => {
        const btn = document.createElement('button');
        btn.textContent = it.display_name;
        btn.onclick = () => onSelect(it);
        container.appendChild(btn);
    });

    container.style.display = 'block';
}

// Inputs
const sI = document.getElementById('start');
const eI = document.getElementById('end');
const sS = document.getElementById('start-suggestions');
const eS = document.getElementById('end-suggestions');

sI.addEventListener('input', debounce(async e => {
    const q = e.target.value.trim();
    if (!q) { sS.style.display = 'none'; return; }

    const res = await nominatimSearch(q);
    createSuggestionList(sS, res, sel => {
        sI.value = sel.display_name;
        startCoord = { lat: +sel.lat, lon: +sel.lon };
        sS.style.display = 'none';
        updateRoute();
    });
}, 350));

eI.addEventListener('input', debounce(async e => {
    const q = e.target.value.trim();
    if (!q) { eS.style.display = 'none'; return; }

    const res = await nominatimSearch(q);
    createSuggestionList(eS, res, sel => {
        eI.value = sel.display_name;
        endCoord = { lat: +sel.lat, lon: +sel.lon };
        eS.style.display = 'none';
        updateRoute();
    });
}, 350));

// Close suggestions when clicking outside
document.addEventListener('click', ev => {
    if (!ev.target.closest('#start')) sS.style.display = 'none';
    if (!ev.target.closest('#end')) eS.style.display = 'none';
});

// Swap button
document.getElementById('swapBtn').onclick = () => {
    const sv = sI.value, ev = eI.value;
    const sc = startCoord, ec = endCoord;

    sI.value = ev; eI.value = sv;
    startCoord = ec; endCoord = sc;
    updateRoute();
};

// Locate button
document.getElementById('locateBtn').onclick = () => {
    if (!navigator.geolocation) return alert('Geolocation nicht unterstützt.');

    navigator.geolocation.getCurrentPosition(async pos => {
        const lat = pos.coords.latitude;
        const lon = pos.coords.longitude;

        const rev = await fetch(`https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lon}`);
        const data = await rev.json();

        sI.value = data.display_name || `${lat.toFixed(5)}, ${lon.toFixed(5)}`;
        startCoord = { lat, lon };
        updateRoute();
    }, () => alert('Standort konnte nicht ermittelt werden.'));
};

// Right-click to set start/end
let clickMode = 'start';
map.on('contextmenu', e => {
    const { lat, lng } = e.latlng;

    if (clickMode === 'start') {
        startCoord = { lat, lon: lng };
        sI.value = `${lat.toFixed(5)}, ${lng.toFixed(5)}`;
        clickMode = 'end';
    } else {
        endCoord = { lat, lon: lng };
        eI.value = `${lat.toFixed(5)}, ${lng.toFixed(5)}`;
        clickMode = 'start';
    }
    updateRoute();
});


function addStopField() {
    const stopsList = document.getElementById('stopsList');

    const div = document.createElement('div');
    div.className = 'stop-item';

    const input = document.createElement('input');
    input.className = 'input';
    input.placeholder = 'Haltestelle suchen...';

    const rm = document.createElement('button');
    rm.className = 'remove-stop';
    rm.innerHTML = '×';

    const sug = document.createElement('div');
    sug.className = 'suggestions';
    sug.style.display = 'none';

    div.appendChild(input);
    div.appendChild(rm);
    div.appendChild(sug);
    stopsList.appendChild(div);

    // Suche
    input.addEventListener('input', debounce(async e => {
        const q = e.target.value.trim();
        if (!q) { sug.style.display = 'none'; return; }

        const res = await nominatimSearch(q);
        sug.innerHTML = '';

        res.forEach(r => {
            const btn = document.createElement('button');
            btn.textContent = r.display_name;
            btn.onclick = () => {
                input.value = r.display_name;
                const coord = { lat: +r.lat, lon: +r.lon };

                // Speichern im Waypoints-Array
                updateStopCoordinate(div, coord);

                sug.style.display = 'none';
                updateRoute();
            };
            sug.appendChild(btn);
        });

        sug.style.display = 'block';
    }, 350));

    // Entfernen
    rm.onclick = () => {
        stopsList.removeChild(div);
        waypoints = waypoints.filter(w => w.element !== div);
        updateRoute();
    };
}

function updateStopCoordinate(el, coord) {
    // Prüfen ob schon vorhanden
    const existing = waypoints.find(w => w.element === el);

    if (existing) {
        existing.coord = coord;
    } else {
        waypoints.push({ element: el, coord });
    }
}


document.getElementById('routeInfo').textContent = 'Gib Start und Ziel ein oder nutze Rechtsklick auf die Karte.';
