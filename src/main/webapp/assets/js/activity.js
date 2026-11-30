const feed = document.getElementById('activity-feed');
async function refreshActivity() {
    try {
        const response = await fetch(feed.dataset.url, { redirect: 'error', cache: 'no-store' });
        if (response.ok) {
            const fragment = new DOMParser().parseFromString(await response.text(), 'text/html');
            const table = fragment.querySelector('.progress-table');
            if (table) feed.replaceChildren(table);
        }
    } catch {
        // Keep the last successful snapshot until the next refresh.
    }
}
setInterval(refreshActivity, 10_000);
