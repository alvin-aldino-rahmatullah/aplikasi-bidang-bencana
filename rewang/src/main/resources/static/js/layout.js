document.addEventListener('DOMContentLoaded', function () {
    var layout = document.querySelector('.layout');
    var toggle = document.getElementById('sidebarToggle');
    if (!layout || !toggle) return;
    var arrow = toggle.querySelector('.arr');
    function sync() {
        var open = layout.classList.contains('sidebar-open');
        toggle.setAttribute('aria-expanded', open);
        if (arrow) arrow.textContent = open ? '\u2190' : '\u2192';
    }
    toggle.addEventListener('click', function () {
        layout.classList.toggle('sidebar-open');
        sync();
    });
    sync();
});
