// Async Rendering & JS Event Loop Scenario

(function () {
    'use strict';

    let renderCount = 0;

    function initAsyncRendering() {
        const renderDelaySlider = document.getElementById('renderDelay');
        const renderDelayValue = document.getElementById('renderDelayValue');
        const triggerBtn = document.getElementById('triggerRerender');
        const dynamicContent = document.getElementById('dynamicContent');
        const renderCountDisplay = document.getElementById('renderCount');

        let currentDelay = 1000;

        renderDelaySlider?.addEventListener('input', (e) => {
            currentDelay = parseInt(e.target.value);
            renderDelayValue.textContent = currentDelay;
        });

        triggerBtn?.addEventListener('click', async () => {
            logEvent('⚡ Re-render triggered', 'info');

            // Simulate multiple async operations in event loop
            Promise.resolve().then(() => {
                logEvent('📋 Microtask 1: Updating virtual DOM', 'info');
            });

            setTimeout(() => {
                logEvent('⏱️ Macrotask 1: Preparing changes', 'info');
            }, 0);

            // Wait for simulated processing
            await new Promise(resolve => setTimeout(resolve, currentDelay));

            // This is where elements become stale!
            renderCount++;
            renderCountDisplay.textContent = renderCount;

            // Create completely new DOM elements (old references are now stale)
            const newContent = document.createElement('div');
            newContent.id = 'dynamicContent';
            newContent.setAttribute('data-render-id', renderCount);

            for (let i = 1; i <= 3; i++) {
                const item = document.createElement('div');
                item.className = 'item';
                item.setAttribute('data-item-id', i);
                item.innerHTML = `Item ${i} - Render #<span class="render-num">${renderCount}</span>`;
                newContent.appendChild(item);
            }

            // Replace entire content (causes StaleElementReferenceException!)
            dynamicContent.parentNode.replaceChild(newContent, dynamicContent);

            logEvent(`✅ Re-render complete (Render #${renderCount})`, 'success');
            logEvent('⚠️ Previous element references are now STALE', 'warning');

            // Simulate additional async update
            setTimeout(() => {
                logEvent('🔄 Post-render effect executed', 'info');
            }, 100);
        });
    }

    const asyncTab = document.querySelector('[data-tab="async"]');
    asyncTab?.addEventListener('click', () => {
        setTimeout(initAsyncRendering, 100);
    });

    if (document.getElementById('async')?.classList.contains('active')) {
        initAsyncRendering();
    }
})();
