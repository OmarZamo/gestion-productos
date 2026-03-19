// PATCH: Toggle estado activo/inactivo sin recargar la página
function toggleEstado(btn) {
  const id     = btn.dataset.id;
  const actual = btn.dataset.estado === 'true';
  const nuevo  = !actual;

  fetch(`/productos/${id}/estado?estado=${nuevo}`, { method: 'PATCH' })
    .then(r => r.json())
    .then(data => {
      if (data.error) { alert('Error: ' + data.error); return; }
      btn.dataset.estado = String(data.estado);
      btn.title = data.estado ? 'Clic para desactivar' : 'Clic para activar';
      btn.innerHTML = data.estado
        ? '<span class="badge badge-activo">Activo</span>'
        : '<span class="badge badge-inactivo">Inactivo</span>';
    })
    .catch(() => alert('No se pudo actualizar el estado.'));
}