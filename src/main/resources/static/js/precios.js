// Validación del formulario de precios antes de enviar
document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('form[action*="agregar"]');
    if (!form) return;

    form.addEventListener('submit', (e) => {
        const inicio = document.getElementById('fechaInicioVigencia')?.value
                    || form.querySelector('[name="fechaInicioVigencia"]').value;
        const fin    = form.querySelector('[name="fechaFinVigencia"]').value;

        if (fin && fin < inicio) {
            e.preventDefault();
            alert('La fecha de fin de vigencia no puede ser anterior a la fecha de inicio.');
            return false;
        }
    });
});

// PATCH: editar solo el monto de un precio existente (inline)
function editarMonto(idPrecio, idProducto) {
    const span   = document.getElementById('monto-' + idPrecio);
    const actual = span.textContent.replace('$', '').trim();
    const nuevo  = prompt('Nuevo monto para este precio:', actual);

    if (nuevo === null || nuevo.trim() === '') return;

    const monto = parseFloat(nuevo);
    if (isNaN(monto) || monto <= 0) {
        alert('Ingresa un monto válido mayor a 0.');
        return;
    }

    fetch(`/productos/${idProducto}/precios/${idPrecio}/monto?monto=${monto}`,
          { method: 'PATCH' })
        .then(r => r.json())
        .then(data => {
            if (data.error) { alert('Error: ' + data.error); return; }
            span.textContent = '$' + data.monto;
        })
        .catch(() => alert('No se pudo actualizar el monto.'));
}