/* Header Avatar Dropdown JavaScript */
document.addEventListener('DOMContentLoaded', function() {
    // Initialize avatar dropdown
    const avatarDropdown = document.querySelector('.box-avatar');
    const dropdownMenu = document.querySelector('.header-account .dropdown-menu');
    
    if (avatarDropdown && dropdownMenu) {
        // Handle click on avatar
        avatarDropdown.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            
            const isExpanded = this.getAttribute('aria-expanded') === 'true';
            
            if (isExpanded) {
                this.setAttribute('aria-expanded', 'false');
                dropdownMenu.style.display = 'none';
            } else {
                this.setAttribute('aria-expanded', 'true');
                dropdownMenu.style.display = 'block';
            }
        });
        
        // Close dropdown when clicking outside
        document.addEventListener('click', function(e) {
            if (!avatarDropdown.contains(e.target)) {
                avatarDropdown.setAttribute('aria-expanded', 'false');
                dropdownMenu.style.display = 'none';
            }
        });
        
        // Close dropdown when pressing escape
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                avatarDropdown.setAttribute('aria-expanded', 'false');
                dropdownMenu.style.display = 'none';
            }
        });
        
        // Handle dropdown item clicks
        const dropdownItems = dropdownMenu.querySelectorAll('.dropdown-item');
        dropdownItems.forEach(item => {
            item.addEventListener('click', function() {
                // Close dropdown after clicking item
                avatarDropdown.setAttribute('aria-expanded', 'false');
                dropdownMenu.style.display = 'none';
            });
        });
    }
    
    // Handle sticky header background change
    const header = document.querySelector('.header');
    if (header) {
        window.addEventListener('scroll', function() {
            if (window.scrollY > 100) {
                header.classList.add('header-sticky');
            } else {
                header.classList.remove('header-sticky');
            }
        });
    }
});
