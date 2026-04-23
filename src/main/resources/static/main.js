/* =============================================
   RESUME SKILL ANALYZER — main.js
   Shared JavaScript across all pages
   ============================================= */

// ===== TOAST NOTIFICATION =====
function showToast(icon, msg) {
    const toast   = document.getElementById('toast');
    if (!toast) return;
    document.getElementById('toast-icon').textContent = icon;
    document.getElementById('toast-msg').textContent  = msg;
    toast.classList.add('show');
    setTimeout(() => toast.classList.remove('show'), 3500);
}

// ===== ACTIVE NAV LINK (auto-detect current page) =====
document.addEventListener('DOMContentLoaded', () => {
    const path  = window.location.pathname;
    const links = document.querySelectorAll('.nav-links a');
    links.forEach(link => {
        link.classList.remove('active');
        const href = link.getAttribute('href');
        if (href === path || (path.startsWith(href) && href !== '/')) {
            link.classList.add('active');
        }
        if (path === '/' && href === '/') {
            link.classList.add('active');
        }
    });
});

// ===== ANIMATE ELEMENTS ON SCROLL =====
document.addEventListener('DOMContentLoaded', () => {
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity  = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, { threshold: 0.1 });

    document.querySelectorAll('.card, .feature-card, .step-item').forEach(el => {
        el.style.opacity    = '0';
        el.style.transform  = 'translateY(12px)';
        el.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
        observer.observe(el);
    });
});