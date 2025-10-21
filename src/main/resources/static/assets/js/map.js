(function ($) {
    "use strict";

    mapboxgl.accessToken = "pk.eyJ1IjoiaG9hbmdoYW5kbiIsImEiOiJjbTdsbTkydm8wZGpiMmxxcTdvdzVqbHd3In0.HUUli-jvI1ALTBuzSeKTpw";

    let map;
    let currentPopup;

    // Default properties for fallback
    const defaultProperties = [
        {
            id: 1,
            address: "245 Elm Street, San Francisco, CA 94102",
            title: "Sunset Heights Estate",
            beds: 3,
            baths: 2,
            sqft: 1600,
            coordinates: [-122.4194, 37.7749],
            image: "/assets/images/home/home-1.jpg",
        },
        {
            id: 2,
            address: "72 Sunset Avenue, Los Angeles, California",
            title: "Villa del Mar Retreat, Malibu",
            beds: 4,
            baths: 2,
            sqft: 2400,
            coordinates: [-122.4094, 37.7849],
            image: "/assets/images/home/home-2.jpg",
        },
        {
            id: 3,
            address: "245 Elm Street, San Francisco, CA 94102",
            title: "Sunset Heights Estate",
            beds: 3,
            baths: 2,
            sqft: 1600,
            coordinates: [-122.4294, 37.7649],
            image: "/assets/images/home/home-3.jpg",
        },
        {
            id: 4,
            address: "918 Maple Avenue, Brooklyn, NY 11215",
            title: "Coastal Serenity Cottage",
            beds: 4,
            baths: 2,
            sqft: 1900,
            coordinates: [-122.4394, 37.7549],
            image: "/assets/images/home/home-4.jpg",
        }
    ];

    function initializeMap() {
        if (!document.getElementById('map')) {
            return;
        }

        map = new mapboxgl.Map({
            container: "map",
            style: "mapbox://styles/mapbox/streets-v12",
            center: [-122.4194, 37.7749],
            zoom: 1,
            cooperativeGestures: true,
        });

        map.on('load', function() {
            // Use properties from template if available, otherwise use default
            const properties = window.mapProperties || defaultProperties;
            addMarkersToMap(properties);
            setupPropertyInteractions(properties);
            
        });

        // Add controls
        map.addControl(new mapboxgl.NavigationControl(), "top-right");
        map.addControl(new mapboxgl.FullscreenControl(), "top-right");
        map.addControl(
            new mapboxgl.GeolocateControl({
                positionOptions: { enableHighAccuracy: true },
                trackUserLocation: true,
                showUserHeading: true,
            }),
            "top-right"
        );
    }

    function addMarkersToMap(properties) {
        properties.forEach(function(property) {
            // Format price for display
            let priceDisplay = '$';
            if (property.price) {
                if (property.price >= 1000000) {
                    priceDisplay = '$' + (property.price / 1000000).toFixed(1) + 'M';
                } else if (property.price >= 1000) {
                    priceDisplay = '$' + (property.price / 1000).toFixed(0) + 'K';
                } else {
                    priceDisplay = '$' + property.price;
                }
            }

            // Create marker element with proper styling
            const markerEl = document.createElement('div');
            markerEl.className = 'office-marker';
            markerEl.setAttribute('data-id', property.id);
            markerEl.innerHTML = priceDisplay;
            markerEl.style.cssText = `
                background: #fff;
                border: 2px solid #007bff;
                border-radius: 20px;
                padding: 5px 10px;
                font-weight: 600;
                font-size: 12px;
                color: #007bff;
                cursor: pointer;
                box-shadow: 0 2px 4px rgba(0,0,0,0.2);
                white-space: nowrap;
                transform: translate(-50%, -100%);
            `;

            // Add marker to map
            new mapboxgl.Marker(markerEl)
                .setLngLat(property.coordinates)
                .addTo(map);

            // Add click event to marker
            markerEl.addEventListener('click', function() {
                jumpToProperty(property);
                createPopup(property);
            });
        });
    }

    function setupPropertyInteractions(properties) {
        $(".card-house").on("mouseover", function () {
            const dataId = $(this).attr("data-id");
            const property = properties.find(p => p.id == dataId);
            
            if (property) {
                jumpToProperty(property);
                createPopup(property);
            }
        });

        $(".card-house").on("mouseout", function () {
            if (currentPopup) {
                setTimeout(function() {
                    if (currentPopup) {
                        currentPopup.remove();
                        currentPopup = null;
                    }
                }, 1000);
            }
        });
    }

    function jumpToProperty(property) {
        if (map && property.coordinates) {
            map.flyTo({ 
                center: property.coordinates, 
                zoom: 15, 
                speed: 1.2 
            });
        }
    }

    function createPopup(property) {
        if (currentPopup) {
            currentPopup.remove();
        }

        // Format price for display
        let priceDisplay = 'Contact for Price';
        if (property.price) {
            priceDisplay = new Intl.NumberFormat('en-US', {
                style: 'currency',
                currency: 'USD',
                minimumFractionDigits: 0,
                maximumFractionDigits: 0
            }).format(property.price);
            
            // Add listing type suffix
            if (property.listingType === 'RENT') {
                priceDisplay += '/month';
            } else if (property.listingType === 'RENT_YEARLY') {
                priceDisplay += '/year';
            }
        }

        const popupContent = `
            <div class="popup-property">
                <div class="img-style">
                    <img src="${property.image || '/assets/images/home/home-1.jpg'}" 
                         width="120" height="120" alt="popup-property" 
                         style="object-fit: cover; border-radius: 8px;">
                </div>
                <div class="content">
                    <p class="text-caption-1 mb_4">${property.address || 'Address not available'}</p>
                    <h6 class="mb_12">${property.title || 'Property Title'}</h6>
                    <p class="price text-primary fw-bold mb_8">${priceDisplay}</p>
                    <ul class="info d-flex">
                        <li class="d-flex align-items-center gap_8 text_primary-color fw-6">
                            <i class="icon-Bed"></i>${property.beds || property.bedrooms || 0} Bed
                        </li>
                        <li class="d-flex align-items-center gap_8 text_primary-color fw-6">
                            <i class="icon-Bathstub"></i>${property.baths || property.bathrooms || 0} Baths
                        </li>
                        <li class="d-flex align-items-center gap_8 text_primary-color fw-6">
                            <i class="icon-Ruler"></i>${property.sqft || property.area || 0} sqft
                        </li>
                    </ul>
                </div>
            </div>`;

        currentPopup = new mapboxgl.Popup({
            closeButton: false,
            closeOnClick: false,
            anchor: "bottom",
            offset: [0, -50],
        })
            .setLngLat(property.coordinates)
            .setHTML(popupContent)
            .addTo(map);
    }

    // Close popup when clicking on map
    $(document).on('click', function(e) {
        if (!$(e.target).closest('.office-marker, .popup-property').length) {
            if (currentPopup) {
                currentPopup.remove();
                currentPopup = null;
            }
        }
    });

    // Function to initialize map with properties data from backend
    window.initializeMapWithProperties = function(properties) {
        if (properties && properties.length > 0) {
            window.mapProperties = properties;
            
            if (map) {
                // Clear existing markers
                const existingMarkers = document.querySelectorAll('.office-marker');
                existingMarkers.forEach(marker => {
                    marker.remove();
                });
                
                // Clear existing popup
                if (currentPopup) {
                    currentPopup.remove();
                    currentPopup = null;
                }
                
                // Add new markers
                addMarkersToMap(properties);
                setupPropertyInteractions(properties);
                
                // Fit map to show all properties
                if (properties.length > 1) {
                    const bounds = new mapboxgl.LngLatBounds();
                    properties.forEach(property => {
                        if (property.coordinates && property.coordinates.length === 2) {
                            bounds.extend(property.coordinates);
                        }
                    });
                    map.fitBounds(bounds, { padding: 50, maxZoom: 15 });
                } else if (properties.length === 1 && properties[0].coordinates) {
                    map.flyTo({
                        center: properties[0].coordinates,
                        zoom: 14
                    });
                }
            }
        }
    };

    // Initialize map when page loads
    $(document).ready(function() {
        if (document.getElementById('map')) {
            initializeMap();
        }
    });

})(jQuery);