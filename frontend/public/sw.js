const CACHE_NAME = 'emotion-particles-v1'
const STATIC_ASSETS = [
    '/',
    '/index.html',
    '/manifest.json'
]

// Install event - cache static assets
self.addEventListener('install', (event) => {
    event.waitUntil(
        caches.open(CACHE_NAME).then((cache) => {
            console.log('Caching static assets')
            return cache.addAll(STATIC_ASSETS)
        })
    )
    self.skipWaiting()
})

// Activate event - cleanup old caches
self.addEventListener('activate', (event) => {
    event.waitUntil(
        caches.keys().then((cacheNames) => {
            return Promise.all(
                cacheNames
                    .filter((name) => name !== CACHE_NAME)
                    .map((name) => caches.delete(name))
            )
        })
    )
    self.clients.claim()
})

// Fetch event - network first, cache fallback
self.addEventListener('fetch', (event) => {
    // Skip non-GET requests
    if (event.request.method !== 'GET') return

    // Skip API requests (they should go to network)
    if (event.request.url.includes('/api/')) {
        return
    }

    event.respondWith(
        fetch(event.request)
            .then((response) => {
                // Clone and cache successful responses
                if (response && response.status === 200) {
                    const responseClone = response.clone()
                    caches.open(CACHE_NAME).then((cache) => {
                        cache.put(event.request, responseClone)
                    })
                }
                return response
            })
            .catch(() => {
                // Fallback to cache
                return caches.match(event.request)
            })
    )
})

// Background sync for offline mood logs
self.addEventListener('sync', (event) => {
    if (event.tag === 'sync-mood-logs') {
        event.waitUntil(syncMoodLogs())
    }
})

async function syncMoodLogs() {
    try {
        const cache = await caches.open('mood-logs')
        const requests = await cache.keys()

        for (const request of requests) {
            const response = await cache.match(request)
            const data = await response.json()

            try {
                await fetch('/api/emotion-logs', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(data)
                })
                await cache.delete(request)
            } catch (e) {
                console.log('Sync failed, will retry later')
            }
        }
    } catch (e) {
        console.log('Background sync error:', e)
    }
}

// Push notifications (future feature)
self.addEventListener('push', (event) => {
    if (event.data) {
        const data = event.data.json()
        event.waitUntil(
            self.registration.showNotification(data.title || 'Emotion Particles', {
                body: data.body || 'Time to log your mood!',
                icon: '/icons/icon-192.png',
                badge: '/icons/badge-72.png'
            })
        )
    }
})
