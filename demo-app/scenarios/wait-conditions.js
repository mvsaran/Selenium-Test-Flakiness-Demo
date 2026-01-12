// Improper Wait Conditions Scenario

(function () {
    'use strict';

    function initWaitConditions() {
        const showHiddenBtn = document.getElementById('showHiddenElement');
        const showOverlayBtn = document.getElementById('showOverlayElement');
        const resetBtn = document.getElementById('resetWaitScenario');
        const causeStaleBtn = document.getElementById('causeStaleElement');

        const hiddenElement = document.getElementById('hiddenElement');
        const overlay = document.getElementById('overlay');
        const staleContainer = document.getElementById('staleContainer');

        let staleVersion = 1;

        // Show hidden element (present but not visible)
        showHiddenBtn?.addEventListener('click', () => {
            logEvent('👁️ Showing hidden element', 'info');

            setTimeout(() => {
                hiddenElement.style.display = 'block';
                hiddenElement.setAttribute('data-visible', 'true');
                logEvent('✅ Element now visible', 'success');
            }, 1500); // Delay to simulate async operation
        });

        // Show element with overlay (visible but not clickable)
        showOverlayBtn?.addEventListener('click', () => {
            logEvent('🎭 Removing overlay', 'info');

            // Element is visible but covered
            document.getElementById('coveredButton').setAttribute('data-visible', 'true');

            setTimeout(() => {
                overlay.classList.add('hidden');
                document.getElementById('coveredButton').setAttribute('data-clickable', 'true');
                logEvent('✅ Element now clickable', 'success');
            }, 2000);
        });

        // Reset scenario
        resetBtn?.addEventListener('click', () => {
            hiddenElement.style.display = 'none';
            hiddenElement.removeAttribute('data-visible');
            overlay.classList.remove('hidden');
            document.getElementById('coveredButton').removeAttribute('data-visible');
            document.getElementById('coveredButton').removeAttribute('data-clickable');
            logEvent('🔄 Scenario reset', 'info');
        });

        // Cause stale element
        causeStaleBtn?.addEventListener('click', () => {
            staleVersion++;

            logEvent('⚠️ Replacing element (will cause staleness)', 'warning');

            setTimeout(() => {
                const newElement = document.createElement('div');
                newElement.className = 'stale-element';
                newElement.setAttribute('data-version', staleVersion);
                newElement.textContent = `New Element (v${staleVersion})`;

                const oldElement = staleContainer.querySelector('.stale-element');
                staleContainer.replaceChild(newElement, oldElement);

                logEvent(`✅ Element replaced (v${staleVersion})`, 'success');
                logEvent('⚠️ Old element reference is now STALE', 'error');
            }, 1000);
        });

        // Add click handlers to demonstrate clickability
        document.getElementById('hiddenButton')?.addEventListener('click', () => {
            logEvent('✅ Hidden button clicked!', 'success');
        });

        document.getElementById('coveredButton')?.addEventListener('click', () => {
            logEvent('✅ Covered button clicked!', 'success');
        });
    }

    const waitsTab = document.querySelector('[data-tab="waits"]');
    waitsTab?.addEventListener('click', () => {
        setTimeout(initWaitConditions, 100);
    });

    if (document.getElementById('waits')?.classList.contains('active')) {
        initWaitConditions();
    }
})();
