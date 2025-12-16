import { getAllOffers } from "./script_api.js";

export async function initBanner() {
    const bannerContainer = document.querySelector(".banner-offers");
    if (!bannerContainer) return;

    try {
        const allOffers = await getAllOffers();
        
        // Filter for active offers (not expired)
        const today = new Date();
        const activeOffers = allOffers.filter(offer => {
            if (!offer.gueltigBis) return true;
            const validUntil = new Date(offer.gueltigBis);
            return validUntil >= today;
        });

        // Sort: Last-Minute first, then by discount percentage
        const sortedOffers = activeOffers.sort((a, b) => {
            if (a.istLastMinute && !b.istLastMinute) return -1;
            if (!a.istLastMinute && b.istLastMinute) return 1;
            return (b.rabattProzent || 0) - (a.rabattProzent || 0);
        });

        // Take top 5 offers for banner
        const bannerOffers = sortedOffers.slice(0, 5);

        if (bannerOffers.length === 0) {
            bannerContainer.innerHTML = '<div class="banner-empty">Aktuell keine Sonderangebote verfügbar.</div>';
            return;
        }

        bannerContainer.innerHTML = bannerOffers.map(offer => {
            const lastMinuteClass = offer.istLastMinute ? 'last-minute' : '';
            const formattedDate = formatDate(offer.gueltigBis);
            
            return `
                <div class="banner-offer-card ${lastMinuteClass}" data-offer-id="${offer.id}">
                    <div class="offer-name">${offer.name || 'Angebot'}</div>
                    <div class="offer-rabatt">${offer.rabattProzent || 0}% Rabatt</div>
                    <div class="offer-gueltig">Gültig bis: ${formattedDate}</div>
                </div>
            `;
        }).join('');

    } catch (error) {
        console.error('Error loading banner offers:', error);
        bannerContainer.innerHTML = '<div class="banner-empty">Fehler beim Laden der Angebote.</div>';
    }
}

function formatDate(dateString) {
    if (!dateString) return '-';
    
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return dateString;
    
    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();
    
    return `${day}.${month}.${year}`;
}
