// Test Data & Environment Coupling Scenario

(function () {
    'use strict';

    let userCounter = 0;
    let sessionId = null;

    function initEnvironment() {
        const registerBtn = document.getElementById('registerUser');
        const clearBtn = document.getElementById('clearUsers');
        const resetBtn = document.getElementById('resetEnvironment');
        const userList = document.getElementById('userList');
        const sessionIdDisplay = document.getElementById('sessionId');
        const lastActionDisplay = document.getElementById('lastAction');
        const cookieStatusDisplay = document.getElementById('cookieStatus');

        // Try to read session from localStorage (more reliable for file:// than cookies)
        if (!sessionId) {
            sessionId = localStorage.getItem('testSession');
        }

        // Generate session on load if not found in storage
        if (!sessionId) {
            sessionId = 'session-' + Math.random().toString(36).substr(2, 9);
            localStorage.setItem('testSession', sessionId);
        }

        sessionIdDisplay.textContent = sessionId;
        sessionIdDisplay.setAttribute('data-session', sessionId);
        cookieStatusDisplay.textContent = 'true (localStorage)';

        // Register user (shared data problem)
        registerBtn?.addEventListener('click', () => {
            userCounter++;

            // Using predictable/shared data (THIS IS THE PROBLEM!)
            const username = `testuser${Math.floor(userCounter / 2)}`; // Intentionally conflicts
            const email = `test${Math.floor(userCounter / 2)}@example.com`;

            logEvent(`📝 Registering: ${username}`, 'info');

            // Check if user already exists (simulating database)
            const existingUsers = Array.from(userList.children)
                .filter(li => !li.classList.contains('empty-state'))
                .map(li => li.textContent);

            const isDuplicate = existingUsers.some(user => user.includes(username));

            if (isDuplicate) {
                logEvent(`❌ Registration failed: ${username} already exists!`, 'error');
                lastActionDisplay.textContent = `Failed: ${username} duplicate`;
                lastActionDisplay.setAttribute('data-action', 'failed');
                return;
            }

            // Remove empty state
            const emptyState = userList.querySelector('.empty-state');
            if (emptyState) {
                emptyState.remove();
            }

            // Add user to list
            const li = document.createElement('li');
            li.textContent = `${username} - ${email}`;
            li.setAttribute('data-username', username);
            userList.appendChild(li);

            logEvent(`✅ User registered: ${username}`, 'success');
            lastActionDisplay.textContent = `Registered: ${username}`;
            lastActionDisplay.setAttribute('data-action', 'registered');
        });

        // Clear users
        clearBtn?.addEventListener('click', () => {
            userList.innerHTML = '<li class="empty-state">No users registered</li>';
            logEvent('🗑️ All users cleared', 'info');
            lastActionDisplay.textContent = 'Users cleared';
        });

        // Reset environment
        resetBtn?.addEventListener('click', () => {
            // Clear users
            userList.innerHTML = '<li class="empty-state">No users registered</li>';

            // Reset counters
            userCounter = 0;

            // Clear session
            sessionId = 'session-' + Math.random().toString(36).substr(2, 9);
            sessionIdDisplay.textContent = sessionId;
            sessionIdDisplay.setAttribute('data-session', sessionId);

            // Clear storage
            localStorage.removeItem('testSession');
            localStorage.setItem('testSession', sessionId);

            lastActionDisplay.textContent = 'Environment reset';
            lastActionDisplay.setAttribute('data-action', 'reset');

            logEvent('🔄 Environment completely reset', 'success');
        });
    }

    const environmentTab = document.querySelector('[data-tab="environment"]');
    environmentTab?.addEventListener('click', () => {
        setTimeout(initEnvironment, 100);
    });

    if (document.getElementById('environment')?.classList.contains('active')) {
        initEnvironment();
    }
})();
