import {displayTable, getColumns, showError} from "./selectionQuery.js";

function displayTable2(data) {
    if (data === null || data === undefined) {
        console.log("Error, data is null and can't be displayed");
        return;
    }

    const tableContainer = document.getElementById('tableContainer');
    const existingTable = tableContainer.querySelector('table');
    if (existingTable) {
        tableContainer.removeChild(existingTable);
    }

    const table = document.createElement('table');
    const headers = ["tpID", "Name", "tier"];
    const headerRow = document.createElement('tr');

    headers.forEach((str) => {
        const th = document.createElement('th');
        th.textContent = str;
        headerRow.appendChild(th);
    });

    table.appendChild(headerRow);

    Object.entries(data).forEach(([tier, row]) => {
        row.forEach((rowObject) => {
            const tr = document.createElement('tr');
            headers.forEach((header) => {
                const td = document.createElement('td');
                if (header === "tier") {
                    td.textContent = tier;
                } else {
                    td.textContent = rowObject[header] || 'N/A'; // Use the header to get the value
                }
                tr.appendChild(td);
            });
            table.appendChild(tr);
        });
    });

    tableContainer.appendChild(table);
    tableContainer.style.display = 'block'; // Show the table container
    console.log("Table displayed successfully");
}
export function fetchTableData(api) {
    return fetch(api)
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

function fetchTaxSelection(selectedVal) {
    return fetch(selectedVal)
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

async function handleFilterChange() {
    const newSelectedVal = document.getElementById("filter-options").value;
    let filterSelected = localStorage.getItem("selected");
    if (filterSelected) {
        localStorage.setItem("selected", newSelectedVal);
    }
    let data;
    switch (newSelectedVal) {
        case "default":
            data = await fetchTableData(tableApi);
            displayTable(data);
        case "http://localhost:8080/api/filter/taxFiled":
            data = await fetchTaxSelection(newSelectedVal);
            displayTable(data);
            break;
        case "http://localhost:8080/api/filter/taxNotFiled":
            data = await fetchTaxSelection(newSelectedVal);
            displayTable(data);
            break;
        case "http://localhost:8080/api/filter/Canada/regions":
            data = await fetchTableData("http://localhost:8080/api/filter/Canada/regions")
            displayTable2(data);
            break;
        default:
            console.error("Unknown filter option selected:", newSelectedVal);
            showError("Invalid selection. Please choose a valid option.");
    }

}

window.onload = async ()=> {
    const initData = await fetchTableData(tableApi);
    displayTable(initData);
}

window.handleFilterChange = handleFilterChange;
const tableApi = `/api/displayTable?tableName=TAXPAYER_HAS_RESIDEIN_GOVERNS3`