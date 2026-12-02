(() => {
  const pinInput = document.querySelector('#pin');
  const pinToggle = document.querySelector('[data-pin-toggle]');
  if (pinInput && pinToggle) {
    pinToggle.addEventListener('click', () => {
      const reveal = pinInput.type === 'password';
      pinInput.type = reveal ? 'text' : 'password';
      pinToggle.setAttribute('aria-label', reveal ? 'Sembunyikan PIN' : 'Tampilkan PIN');
    });
  }

  const sidebar = document.querySelector('#sidebar');
  const scrim = document.querySelector('.sidebar-scrim');
  const openSidebar = () => {
    sidebar?.classList.add('open');
    scrim?.classList.add('show');
  };
  const closeSidebar = () => {
    sidebar?.classList.remove('open');
    scrim?.classList.remove('show');
  };
  document.querySelector('[data-sidebar-toggle]')?.addEventListener('click', openSidebar);
  document.querySelector('[data-sidebar-close]')?.addEventListener('click', closeSidebar);
  sidebar?.querySelectorAll('a').forEach(link => link.addEventListener('click', closeSidebar));
})();
