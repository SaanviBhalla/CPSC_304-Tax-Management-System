export async function insertTaxpayer(formData) {
    const countryInput = formData.get('country');
    const localCountry = localStorage.getItem('loggedInCountry');

    if (!localCountry) {
        alert("Please log in again");
        return {
            success: false,
            error: "Please log in again."
        };
    }

    if (localCountry.trim() !== countryInput.trim()) {
        return {
            success: false,
            error: "Country mismatch. Please use the logged in country."
        };
    }

    const params = new URLSearchParams(formData).toString();

    try {
        const response = await fetch(`/insertTaxPayer/${localCountry}?${params}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        });

        const data = await response.json();

        if (response.ok && data.success) {
            return {
                success: true,
                message: data.message || "Insert successful!"
            };
        } else {
            return {
                success: false,
                error: data.error || "Insert failed!"
            };
        }
    } catch (error) {
        console.error('Insert error:', error);
        return {
            success: false,
            error: "Error inserting data. Please try again."
        };
    }
}

function displayResult(result) {
    const resultDiv = document.getElementById('insertResult');
    resultDiv.innerText = result.success ? result.message : result.error;
    resultDiv.style.color = result.success ? "green" : "black";
}

document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('insertForm');

    form.addEventListener('submit', async function(e) {
        e.preventDefault();

        const formData = new FormData(this);
        const result = await insertTaxpayer(formData);

        displayResult(result);

        if (result.success) {
            form.reset();
        }
    });
});