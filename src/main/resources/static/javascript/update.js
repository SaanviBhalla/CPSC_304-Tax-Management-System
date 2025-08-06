import {displayTable, getColumns} from "./selectionQuery.js";
const taxPayerTableAPI = `/api/displayTable/Canada?tableName=TAXPAYER_HAS_RESIDEIN_GOVERNS3`;

window.onload = async () => {
    const initTable = await fetchTableData(taxPayerTableAPI);
    displayTable(initTable);
    populateDropdown(initTable);
}

function populateDropdown(data) {
    const columnNames = getColumns(data);
    const dropdown = document.getElementById('filter-options');

    const filteredColumns = columnNames.filter(column => column.toLowerCase() !== "tpid");

    filteredColumns.forEach(column => {
        const option = document.createElement('option');
        option.value = column;
        option.textContent = column;
        dropdown.appendChild(option);
    });
}

function fetchTableData(api) {
    return fetch(api)
        .then(response => {
            if (!response.ok) {
                throw new Error('Network response was not ok ' + response.statusText);
            }
            return response.json();
        })
        .then(data => {
            console.log('Table Data:', data);
            return data;
        })
        .catch(error => {
            console.error('There was a problem with the fetch operation:', error);
            return null;
        });
}

function notify(message) {
    const errorDiv = document.getElementById('error-message');
    errorDiv.textContent = message;
    errorDiv.style.color = 'green';
    errorDiv.style.backgroundColor = '#d4edda';
    errorDiv.style.border = '1px solid #c3e6cb';
    errorDiv.style.padding = '10px';
    errorDiv.style.borderRadius = '4px';
    errorDiv.style.margin = '10px 0';
    errorDiv.style.display = 'block';

    setTimeout(() => {
        errorDiv.style.display = 'none';
    }, 3000);
}

async function handleUpdate() {
    const dropdown = document.getElementById('filter-options');
    const selectedColumn = dropdown.value;

    console.log('Selected column:', selectedColumn);

    const tpIdInput = document.getElementById('tpid-input');
    const valueInput = document.getElementById('value-input');

    const tpId = tpIdInput.value.trim();
    const newValue = valueInput.value.trim();

    if (!selectedColumn || !tpId || !newValue) {
        showError('Please fill all fields');
        return;
    }

    if (!country) {
        country = "Canada";
    }
    fetch(`api/update/${country}/${tpId}/${selectedColumn}/${newValue}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        },
    }).then(response => {
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            return response.text();
        })
        .then(text => {
            if (text.trim() === "{status: SQL-ERROR}") {
                throw new Error('Failed to update the record: SQL Error');
            } else if (text.trim() === "{status: FkNotPresentAsPkException}") {
                notify(`${newValue} does not exist for ${selectedColumn}`);
                return;
            }
            return JSON.parse(text);
        })
        .then(data => {
            if (data) {
                if (!data.success) {
                    console.log("No update");
                    if (data.message === `No records found for country: ${country}`) {
                        showError(`This user for ${country} does not exist`);
                    }
                    return;
                }
                console.log('Update successful:', data);
                notify('Update successful');
            }
        }).then(() => {
            fetchTableData(taxPayerTableAPI).then((data) => displayTable(data));
        })
        .catch(error => {
            console.error('Error during update:', error);
            showError('Failed to update the record');
        });


    console.log('Column:', selectedColumn);
    console.log('Taxpayer ID:', tpId);
    console.log('New Value:', newValue);
}

function showError(message) {
    const errorMessageDiv = document.getElementById('error-message');
    errorMessageDiv.textContent = message;
    errorMessageDiv.style.color = '#db081d';
    errorMessageDiv.style.display = 'block';
    errorMessageDiv.style.position = 'fixed';
    errorMessageDiv.style.top = '10px';
    errorMessageDiv.style.left = '50%';
    errorMessageDiv.style.transform = 'translateX(-50%)';
    errorMessageDiv.style.backgroundColor = '#f8d7da';
    errorMessageDiv.style.padding = '10px';
    errorMessageDiv.style.border = '1px solid #f5c6cb';
    errorMessageDiv.style.borderRadius = '5px';
    errorMessageDiv.style.zIndex = '1000';

    setTimeout(() => {
        errorMessageDiv.style.display = 'none';
    }, 3000);
}

let country = localStorage.getItem("loggedInCountry")

window.handleUpdate = handleUpdate;