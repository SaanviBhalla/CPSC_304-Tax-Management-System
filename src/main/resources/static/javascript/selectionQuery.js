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

function displayTable() {
    const data = fetchTableData();
    if (data === null || data === undefined) {
        console.log("Error, data is null and can't be displayed");
        return;
    }
}

function getColumns(data) {
    if (!data || !data.columnNames || !Array.isArray(data.columnNames)) {
        console.error("Error: Data does not contain valid columns.");
        return null;
    }
    return data.columnNames;
}


window.onload = async function() {
    data = await fetchTableData();
    if (data) {
        populateDropdown();
    }
};

function populateDropdown() {
    const columnNames = getColumns(data);
    const optionsDiv = document.querySelector('.options');

    const wrapperDiv = document.createElement('div');
    wrapperDiv.className = 'option-wrapper';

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
        optionsDiv.appendChild(newWrapper);
    });
    wrapperDiv.appendChild(addButton);

    optionsDiv.appendChild(wrapperDiv);
    textbox.type = 'text';
    textbox.id = 'textbox';
    textbox.placeholder = 'Enter comparator and the value, specify clause if this is not the first filter';
    optionsDiv.appendChild(textbox);
}

let data = null;