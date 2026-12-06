const form = document.getElementById('carportForm');
const container = document.getElementById('svgContainer');

// Runs every time the customer changes a field
form.addEventListener('change', updateDrawing);

// Also when the page loads (e.g. after an error, when the form keeps its values)
updateDrawing();

async function updateDrawing() {
    const width = form.querySelector('[name=width]').value;
    const length = form.querySelector('[name=length]').value;

    // No width or length: no drawing
    if (!width || !length) {
        container.innerHTML = 'Tegningen kommer her';
        return;
    }

    const params = new URLSearchParams({ width, length });

    const hasShed = form.querySelector('[name=hasShed]').checked;
    const shedWidth = form.querySelector('[name=shedWidth]').value;
    const shedLength = form.querySelector('[name=shedLength]').value;
    if (hasShed && shedWidth && shedLength) {
        params.append('shedWidth', shedWidth);
        params.append('shedLength', shedLength);
    }

    const response = await fetch('/drawing?' + params);
    if (!response.ok) {
        container.innerHTML = 'Tegningen kommer her';
        return;
    }

    container.innerHTML = await response.text();

}
