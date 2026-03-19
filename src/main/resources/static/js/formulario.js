// Sincroniza el select de categorías con el input de texto
function sincronizarCategoria(select) {
  const input = document.getElementById('inputCategoria');
  if (select.value === '__nueva__') {
    input.value = '';
    input.focus();
  } else {
    input.value = select.value;
  }
}

// Al cargar: si el input ya tiene valor (modo edición), selecciónalo en el select
window.addEventListener('DOMContentLoaded', () => {
  const input  = document.getElementById('inputCategoria');
  const select = document.getElementById('selectCategoria');
  if (input.value) {
    const opt = [...select.options].find(o => o.value === input.value);
    if (opt) select.value = input.value;
  }
});