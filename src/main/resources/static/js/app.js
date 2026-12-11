// 1. Toast messages (hide themselves after 4 seconds)
document.querySelectorAll('.toast').forEach(function (toastEl) {
    new bootstrap.Toast(toastEl, { delay: 4000 }).show();
});

// 2. Light / dark theme
var themeIcon = document.getElementById('themeIcon');

function updateThemeIcon() {
    var dark = document.documentElement.getAttribute('data-bs-theme') === 'dark';
    if (themeIcon) { themeIcon.className = dark ? 'bi bi-sun' : 'bi bi-moon-stars'; }
}
updateThemeIcon();

var themeToggle = document.getElementById('themeToggle');
if (themeToggle) {
    themeToggle.addEventListener('click', function () {
        var dark = document.documentElement.getAttribute('data-bs-theme') === 'dark';
        var next = dark ? 'light' : 'dark';
        document.documentElement.setAttribute('data-bs-theme', next);
        try { localStorage.setItem('theme', next); } catch (e) { }
        updateThemeIcon();
        document.dispatchEvent(new Event('themechange'));
    });
}

// 3. Sidebar drawer on small screens
var backdrop = document.createElement('div');
backdrop.className = 'sidebar-backdrop';
document.body.appendChild(backdrop);

function closeDrawer() { document.body.classList.remove('sidebar-open'); }

var menuToggle = document.getElementById('menuToggle');
if (menuToggle) {
    menuToggle.addEventListener('click', function () { document.body.classList.add('sidebar-open'); });
}
var drawerClose = document.getElementById('drawerClose');
if (drawerClose) { drawerClose.addEventListener('click', closeDrawer); }
backdrop.addEventListener('click', closeDrawer);
document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { closeDrawer(); } });
document.querySelectorAll('.side-link').forEach(function (link) {
    link.addEventListener('click', closeDrawer);
});

// 4. Live search: <input data-filter-table="tableId">
document.querySelectorAll('[data-filter-table]').forEach(function (input) {
    input.addEventListener('input', function () {
        var text = input.value.toLowerCase();
        document.querySelectorAll('#' + input.dataset.filterTable + ' tbody tr').forEach(function (row) {
            row.style.display = row.textContent.toLowerCase().includes(text) ? '' : 'none';
        });
    });
});

// 5. Delete confirmation dialog: <form data-confirm="Delete this item?">
var confirmModalEl = document.getElementById('confirmModal');
if (confirmModalEl) {
    var confirmModal = new bootstrap.Modal(confirmModalEl);
    var pendingForm = null;

    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            pendingForm = form;
            document.getElementById('confirmText').textContent = form.dataset.confirm;
            confirmModal.show();
        });
    });

    document.getElementById('confirmYes').addEventListener('click', function () {
        if (pendingForm) { pendingForm.submit(); }
    });
}

// 6. Show / hide password: <button data-toggle-password="inputId">
document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
    btn.addEventListener('click', function () {
        var input = document.getElementById(btn.dataset.togglePassword);
        var icon = btn.querySelector('i');
        var show = input.type === 'password';
        input.type = show ? 'text' : 'password';
        icon.className = show ? 'bi bi-eye-slash' : 'bi bi-eye';
    });
});

// 7. Stop double submits: the button shows a spinner after the form is sent
document.querySelectorAll('form:not([data-confirm])').forEach(function (form) {
    form.addEventListener('submit', function () {
        var button = form.querySelector('button[type="submit"]');
        if (button) {
            setTimeout(function () { button.classList.add('is-loading'); button.disabled = true; }, 0);
        }
    });
});
// Reset buttons when the user comes back with the browser Back button
window.addEventListener('pageshow', function () {
    document.querySelectorAll('button.is-loading').forEach(function (b) {
        b.classList.remove('is-loading'); b.disabled = false;
    });
});