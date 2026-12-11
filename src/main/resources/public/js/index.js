
// ---------- Drawing ----------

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

// ---------- Errors ----------

// Get the fields from the page
const widthSelect = document.getElementById('width');
const lengthSelect = document.getElementById('length');
const heightSelect = document.getElementById('height');
const shedCheckbox = document.getElementById('hasShed');
const shedWidthSelect = document.getElementById('shedWidth');
const shedLengthSelect = document.getElementById('shedLength');

// Check the shed rules every time something in the form changes
form.addEventListener('change', checkShed);

function checkShed() {
    const width = Number(widthSelect.value);
    const length = Number(lengthSelect.value);
    const height = Number(heightSelect.value);
    const shedWidth = Number(shedWidthSelect.value);
    const shedLength = Number(shedLengthSelect.value);

    // 1. Height under 240 cm with a shed
    if (shedCheckbox.checked && height > 0 && height < 240) {
        heightSelect.setCustomValidity('Med redskabsrum skal højden være mindst 240 cm');
        heightSelect.reportValidity();
    } else {
        heightSelect.setCustomValidity('');
    }

    // 2. Shed wider than the carport
    if (shedCheckbox.checked && width > 0 && shedWidth > width) {
        shedWidthSelect.setCustomValidity('Redskabsrummet må ikke være bredere end carporten');
        shedWidthSelect.reportValidity();
    } else {
        shedWidthSelect.setCustomValidity('');
    }

    // 3. Shed deeper than the carport
    if (shedCheckbox.checked && length > 0 && shedLength > length) {
        shedLengthSelect.setCustomValidity('Redskabsrummet må ikke være dybere end carporten');
        shedLengthSelect.reportValidity();
    } else {
        shedLengthSelect.setCustomValidity('');
    }
}

// 4. "Gentag e-mail" must be the same as "E-mail"
// (these fields are only on the page when the customer is not logged in)
const emailInput = document.getElementById('email');
const email2Input = document.getElementById('email2');

if (email2Input != null) {
    // Check when the customer leaves one of the e-mail fields
    emailInput.addEventListener('blur', checkEmail);
    email2Input.addEventListener('blur', checkEmail);
}

function checkEmail() {
    if (email2Input.value !== '' && emailInput.value !== email2Input.value) {
        email2Input.setCustomValidity('E-mailadresserne er ikke ens');
        email2Input.reportValidity();
    } else {
        email2Input.setCustomValidity('');
    }
}