// Network Latency vs DOM Readiness Scenario

(function() {
    'use strict';

    function initNetworkLatency() {
        const apiDelaySlider = document.getElementById('apiDelay');
        const apiDelayValue = document.getElementById('apiDelayValue');
        const loadDataBtn = document.getElementById('loadData');
        const userCard = document.getElementById('userCard');
        const domStatus = document.getElementById('domStatus');
        const networkStatus = document.getElementById('networkStatus');

        let currentDelay = 2000;

        // Update delay value display
        apiDelaySlider?.addEventListener('input', (e) => {
            currentDelay = parseInt(e.target.value);
            apiDelayValue.textContent = currentDelay;
        });

        // Simulate API call with delay
        loadDataBtn?.addEventListener('click', async () => {
            logEvent('🌐 Load button clicked', 'info');
            
            // DOM is ready immediately (this is the problem!)
            userCard.classList.remove('hidden');
            document.getElementById('userName').textContent = 'Loading...';
            document.getElementById('userName').setAttribute('data-loaded', 'false');
            document.getElementById('userEmail').textContent = 'Loading email...';
            document.getElementById('userEmail').setAttribute('data-loaded', 'false');
            document.getElementById('userRole').textContent = 'Loading role...';
            document.getElementById('userRole').setAttribute('data-loaded', 'false');
            document.getElementById('timestamp').textContent = 'Loading...';
            
            domStatus.textContent = '✅ DOM Ready';
            domStatus.style.background = 'hsl(142, 76%, 20%)';
            
            networkStatus.textContent = '⏳ Network Pending';
            networkStatus.style.background = 'hsl(38, 92%, 20%)';
            
            logEvent(`⏱️ DOM ready but data still loading (${currentDelay}ms delay)`, 'warning');

            // Simulate network delay
            await new Promise(resolve => setTimeout(resolve, currentDelay));

            // Simulate API response
            const userData = {
                name: 'John Selenium',
                email: 'john.selenium@test.com',
                role: 'QA Engineer'
            };

            // Update with real data
            document.getElementById('userName').textContent = userData.name;
            document.getElementById('userName').setAttribute('data-loaded', 'true');
            document.getElementById('userEmail').textContent = userData.email;
            document.getElementById('userEmail').setAttribute('data-loaded', 'true');
            document.getElementById('userRole').textContent = userData.role;
            document.getElementById('userRole').setAttribute('data-loaded', 'true');
            document.getElementById('timestamp').textContent = new Date().toLocaleTimeString();
            
            networkStatus.textContent = '✅ Network Complete';
            networkStatus.style.background = 'hsl(142, 76%, 20%)';
            
            logEvent('✅ Data loaded successfully', 'success');
        });
    }

    // Initialize when tab is active
    const networkTab = document.querySelector('[data-tab="network"]');
    networkTab?.addEventListener('click', () => {
        setTimeout(initNetworkLatency, 100);
    });

    // Initialize on page load if it's the default tab
    if (document.getElementById('network')?.classList.contains('active')) {
        initNetworkLatency();
    }
})();
