// botón "Eliminar" en /admin-registros.
// 1) Al hacer clic se muestra el formulario del motivo.
// 2) Antes de enviar se valida que el motivo tenga entre 5 y 200 caracteres.

document.querySelectorAll('.btn-eliminar').forEach(function (boton) {
    boton.addEventListener('click', function () {
        const form = document.getElementById('form-' + boton.dataset.id);
        form.hidden = false;
        boton.hidden = true;
        form.querySelector('textarea').focus();
    });
});

document.querySelectorAll('.form-motivo').forEach(function (form) {
    const textarea = form.querySelector('textarea');
    const error = form.querySelector('.mensaje-error');
    const botonEliminar = form.parentElement.querySelector('.btn-eliminar');

    form.querySelector('.btn-cancelar-motivo').addEventListener('click', function () {
        form.hidden = true;
        error.hidden = true;
        textarea.value = '';
        botonEliminar.hidden = false;
    });

    form.addEventListener('submit', function (evento) {
        const largo = textarea.value.trim().length;
        if (largo < 5 || largo > 200) {
            evento.preventDefault();
            error.textContent = 'El motivo es obligatorio y debe tener entre 5 y 200 caracteres (tiene ' + largo + ').';
            error.hidden = false;
        }
    });
});