// Animation & Debounce Delays Scenario

(function () {
    'use strict';

    let clickCount = 0;
    let debounceTimer = null;
    let inputDebounceTimer = null;

    function initAnimations() {
        const animDurationSlider = document.getElementById('animDuration');
        const animDurationValue = document.getElementById('animDurationValue');
        const debounceDelaySlider = document.getElementById('debounceDelay');
        const debounceDelayValue = document.getElementById('debounceDelayValue');
        const animatedButton = document.getElementById('animatedButton');
        const clickCountDisplay = document.getElementById('clickCount');
        const debouncedInput = document.getElementById('debouncedInput');
        const processedValue = document.getElementById('processedValue');

        let animDuration = 2000;
        let debounceDelay = 1500;

        animDurationSlider?.addEventListener('input', (e) => {
            animDuration = parseInt(e.target.value);
            animDurationValue.textContent = animDuration;
        });

        debounceDelaySlider?.addEventListener('input', (e) => {
            debounceDelay = parseInt(e.target.value);
            debounceDelayValue.textContent = debounceDelay;
        });

        // Animated button with debounce
        animatedButton?.addEventListener('click', (e) => {
            // Button is clickable but animation makes it unreliable
            animatedButton.classList.add('animating');

            // Update CSS animation duration dynamically
            animatedButton.style.animationDuration = `${animDuration}ms`;

            logEvent('🖱️ Button clicked (starting animation)', 'info');

            // Clear previous debounce
            if (debounceTimer) {
                clearTimeout(debounceTimer);
                logEvent('⏱️ Previous click debounced away!', 'warning');
            }

            // Debounced action
            debounceTimer = setTimeout(() => {
                clickCount++;
                clickCountDisplay.textContent = clickCount;
                clickCountDisplay.setAttribute('data-count', clickCount);
                logEvent(`✅ Click registered after debounce (Count: ${clickCount})`, 'success');
            }, debounceDelay);

            // Remove animation class after duration
            setTimeout(() => {
                animatedButton.classList.remove('animating');
                logEvent('🎭 Animation complete', 'info');
            }, animDuration);
        });

        // Debounced input
        debouncedInput?.addEventListener('input', (e) => {
            const value = e.target.value;

            logEvent(`⌨️ Input changed: "${value}"`, 'info');

            // Clear previous timer
            if (inputDebounceTimer) {
                clearTimeout(inputDebounceTimer);
            }

            // Debounced processing
            inputDebounceTimer = setTimeout(() => {
                processedValue.textContent = value || 'none';
                processedValue.setAttribute('data-processed', 'true');
                logEvent(`✅ Input processed: "${value}"`, 'success');
            }, debounceDelay);
        });
    }

    const animationTab = document.querySelector('[data-tab="animation"]');
    animationTab?.addEventListener('click', () => {
        setTimeout(initAnimations, 100);
    });

    if (document.getElementById('animation')?.classList.contains('active')) {
        initAnimations();
    }
})();
