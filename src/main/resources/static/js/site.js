// Underline the menu link of the section the user is in.
document.querySelectorAll('.site-nav .nav-link').forEach(function (link) {
    var path = new URL(link.href).pathname;
    if (window.location.pathname === path || window.location.pathname.startsWith(path + '/')) {
        link.classList.add('active');
        link.setAttribute('aria-current', 'page');
    }
});
