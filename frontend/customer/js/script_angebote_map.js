let offerMap = null;
let offerRouting = null;

// Init map once
export function initOfferMap(mapElementId = "offerMap") {
    const el = document.getElementById(mapElementId);
    if (!el) return;

    // Falls Map schon existiert, aber der Container wurde durch innerHTML ersetzt:
    if (offerMap && offerMap.getContainer() !== el) {
        // alte Map komplett zerstören
        if (offerRouting) {
            try { offerMap.removeControl(offerRouting); } catch {}
            offerRouting = null;
        }
        offerMap.remove();
        offerMap = null;
    }

    // Wenn Map existiert und Container gleich ist -> nur refresh
    if (offerMap) {
        setTimeout(() => offerMap.invalidateSize(), 50);
        return;
    }

    // Neu initialisieren
    offerMap = L.map(el, { zoomControl: true }).setView([51.1657, 10.4515], 6);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: "© OpenStreetMap contributors"
    }).addTo(offerMap);

    setTimeout(() => offerMap.invalidateSize(), 50);
}


export function setOfferRoute(start, end, stops = []) {
    if (!offerMap || !start || !end) return;

    offerMap.invalidateSize();

    if (!offerMap || !start || !end) return;

    if (offerRouting) {
        offerMap.removeControl(offerRouting);
        offerRouting = null;
    }

    const wp = [
        L.latLng(start.lat, start.lon),
        ...stops.map(s => L.latLng(s.lat, s.lon)),
        L.latLng(end.lat, end.lon)
    ];

    offerRouting = L.Routing.control({
        waypoints: wp,
        router: L.Routing.osrmv1({
            serviceUrl: "http://localhost:8083/osrm/route/v1",
            useHints: false
        }),
        addWaypoints: false,
        draggableWaypoints: false,
        fitSelectedRoute: true,
        show: false,
        lineOptions: { styles: [{ color: "#007bff", opacity: 0.9, weight: 6 }] }
    }).addTo(offerMap);

    offerRouting.on("routesfound", e => {
        const r = e.routes[0].summary;
        const dist = (r.totalDistance / 1000).toFixed(2);
        const time = Math.round(r.totalTime / 60);

        const info = document.getElementById("offerRouteInfo");
        if (info) info.textContent = `Entfernung: ${dist} km · Dauer: ${time} min`;
    });

    offerRouting.on("routingerror", () => {
        const info = document.getElementById("offerRouteInfo");
        if (info) info.textContent = "Fehler beim Berechnen der Route";
    });

    setTimeout(() => offerMap.invalidateSize(), 50);
}

// Fallback: Geocode by name (Nominatim)
export async function geocodeOne(query) {
    if (!query) return null;
    const url = `https://nominatim.openstreetmap.org/search?format=json&limit=1&q=${encodeURIComponent(query)}`;
    const res = await fetch(url, { headers: { "Accept": "application/json" } });
    const data = await res.json();
    if (!data?.length) return null;
    return { lat: +data[0].lat, lon: +data[0].lon };
}