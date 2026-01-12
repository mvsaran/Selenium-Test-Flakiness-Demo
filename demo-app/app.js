// Main application logic - tabs and event logging

// Global event logger
window.logEvent = function (message, type = 'info') {
    const logContent = document.getElementById('logContent');
    if (!logContent) return;

    const entry = document.createElement('div');
    entry.className = `log-entry ${type}`;

    const timestamp = new Date().toLocaleTimeString();
    entry.textContent = `[${timestamp}] ${message}`;

    logContent.insertBefore(entry, logContent.firstChild);

    // Limit log entries
    while (logContent.children.length > 50) {
        logContent.removeChild(logContent.lastChild);
    }
};

// Tab switching
document.addEventListener('DOMContentLoaded', () => {
    const tabButtons = document.querySelectorAll('.tab-btn');
    const tabContents = document.querySelectorAll('.tab-content');

    tabButtons.forEach(button => {
        button.addEventListener('click', () => {
            const tabName = button.getAttribute('data-tab');

            // Remove active class from all buttons and contents
            tabButtons.forEach(btn => btn.classList.remove('active'));
            tabContents.forEach(content => content.classList.remove('active'));

            // Add active class to clicked button and corresponding content
            button.classList.add('active');
            document.getElementById(tabName)?.classList.add('active');

            logEvent(`📑 Switched to ${button.textContent} tab`, 'info');
        });
    });

    // Clear log button
    document.getElementById('clearLog')?.addEventListener('click', () => {
        document.getElementById('logContent').innerHTML = '';
        logEvent('🗑️ Log cleared', 'info');
    });

    // Initial log
    logEvent('🚀 Demo application loaded', 'success');
    logEvent('📖 Select a tab to explore flakiness scenarios', 'info');
});
