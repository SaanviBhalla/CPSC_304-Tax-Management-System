function fetchTableData() {
    return fetch('/api/displayTable?tableName=ProjectReport_Manages_Has')
        .then(response => {
            if (!response.ok) {
                throw new Error('Network response was not ok ' + response.statusText);
            }
            return response.json();
        })
        .then(data => {
            console.log('Table Data:', data);
            return data; // Return the data for further use
        })
        .catch(error => {
            console.error('There was a problem with the fetch operation:', error);
            return null; // Return null in case of an error
        });
}

export function displayTable(data) {
    if (data === null || data === undefined || !data.columnNames || !Array.isArray(data.columnNames)
            || !data.rows || !Array.isArray(data.rows)) {
            console.log("Error, data is null and can't be displayed");
            return;
        }

        const tableContainer = document.getElementById('tableContainer');
        const existingTable = tableContainer.querySelector('table');
        if (existingTable) {
            tableContainer.removeChild(existingTable);
        }

        const table = document.createElement('table');
        const columns = getColumns(data);

        const headerRow = document.createElement('tr');

        columns.forEach(column => {
            const th = document.createElement('th');
            th.textContent = column;
            headerRow.appendChild(th);
        });
        table.appendChild(headerRow);

        data.rows.forEach(row => {
            const rowElement = document.createElement('tr');
            columns.forEach(column => {
                const td = document.createElement('td');
                td.textContent = row[column] !== undefined ? row[column] : 'N/A'; // Handle undefined values
                rowElement.appendChild(td);
            });
            table.appendChild(rowElement);
        });
        tableContainer.appendChild(table);
        tableContainer.style.display = 'block'; // Show the table container
        console.log("Table displayed successfully");
}

export function getColumns(data) {
    if (!data || !data.columnNames || !Array.isArray(data.columnNames)) {
        console.error("Error: Data does not contain valid columns.");
        return null;
    }
    return data.columnNames;
}


window.onload = async function() {
    data = await fetchTableData();
    if (data) {
        populateDropdown(data);
        displayTable(data);
    }
};

export function populateDropdown(data) {
    const columnNames = getColumns(data);
    const optionsDiv = document.querySelector('.options');

    const wrapperDiv = document.createElement('div');
    wrapperDiv.className = 'option-wrapper';

    const andOrSelect = document.createElement('select');
    const options = ['None', 'AND', 'OR'];
    options.forEach(opt => {
        const option = document.createElement('option');
        option.value = opt.toLowerCase();
        option.textContent = opt;
        andOrSelect.appendChild(option);
    });
    wrapperDiv.appendChild(andOrSelect);

    const dropdown = document.createElement('select');
    columnNames.forEach(column => {
        const option = document.createElement('option');
        option.value = column;
        option.textContent = column;
        dropdown.appendChild(option);
    });
    wrapperDiv.appendChild(dropdown);

    const textbox = document.createElement('input');
    textbox.type = 'text';
    textbox.id = 'textbox';
    textbox.placeholder = 'Enter comparator and the value';
    wrapperDiv.appendChild(textbox);

    const addButton = document.createElement('button');
    addButton.textContent = 'Add';
    addButton.addEventListener('click', () => {
        const newWrapper = wrapperDiv.cloneNode(true);
        const newTextbox = newWrapper.querySelector('input[type="text"]');
        if (newTextbox) {
            newTextbox.value = ''; // Clear the value for the new textbox
            newTextbox.placeholder = 'Enter comparator and the value, specify clause if this is not the first filter';
        }
        optionsDiv.appendChild(newWrapper);
    });

    optionsDiv.appendChild(addButton);

    optionsDiv.appendChild(wrapperDiv);
}

async function executeQuery() {
    const optionsWrapper = document.getElementsByClassName('option-wrapper');
    if (!optionsWrapper || optionsWrapper.length === 0) {
        console.error("No options found to execute query.");
        return;
    }

    const filters = [];

    Array.from(optionsWrapper).forEach(wrapper => {
        const andOrSelect = wrapper.querySelector('select');
        const dropdown = wrapper.querySelector('select:nth-of-type(2)');
        const textbox = wrapper.querySelector('input[type="text"]');

        if (andOrSelect && dropdown && textbox) {
            if (andOrSelect.value === 'none') {
                andOrSelect.value = '';
            }
            const filter = {
                column: dropdown.value,
                value: textbox.value,
                condition: andOrSelect.value
            }
            filters.push(filter);
        } else {
            console.error("One or more elements are missing in the options wrapper.");
            showError("One or more elements are missing in your selection query.");
        }
    });
    console.log(JSON.stringify(filters));
    const results = await fetch('api/selectQuery', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(filters)
    });

    if (!results.ok) {
        console.error('Error executing query:', results.statusText);
        showError('Error executing query: ' + results.statusText);
        return;
    }
    const data = await results.json();
    displayTable(data);
}

export function showError(message) {
    const errorMessageDiv = document.getElementById('error-message');
    errorMessageDiv.textContent = message;
    errorMessageDiv.style.display = 'block'; // Show the error message
    errorMessageDiv.style.position = 'fixed';
    errorMessageDiv.style.top = '10px';
    errorMessageDiv.style.left = '50%';
    errorMessageDiv.style.transform = 'translateX(-50%)';
    errorMessageDiv.style.backgroundColor = '#f8d7da';
    errorMessageDiv.style.color = '#db081d';
    errorMessageDiv.style.padding = '10px';
    errorMessageDiv.style.border = '1px solid #f5c6cb';
    errorMessageDiv.style.borderRadius = '5px';
    errorMessageDiv.style.zIndex = '1000';

    // Automatically hide the error message after 3 seconds
    setTimeout(() => {
        errorMessageDiv.style.display = 'none';
    }, 3000);
}


let data = null;
window.executeQuery = executeQuery;