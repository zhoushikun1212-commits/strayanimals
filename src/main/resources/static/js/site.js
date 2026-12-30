// Underline the menu link of the section the user is in.
document.querySelectorAll('.site-nav a.nav-link').forEach(function (link) {
    var path = new URL(link.href).pathname;
    if (window.location.pathname === path || window.location.pathname.startsWith(path + '/')) {
        link.classList.add('active');
        link.setAttribute('aria-current', 'page');
    }
});

// Check the photo size before the form is sent. The server checks it again.
document.querySelectorAll('input[type="file"]').forEach(function (input) {
    input.addEventListener('change', function () {
        var tooLarge = input.files.length > 0 && input.files[0].size > 5 * 1024 * 1024;
        input.setCustomValidity(tooLarge ? 'The photo is too large. The limit is 5 MB.' : '');
        input.reportValidity();
    });
});
