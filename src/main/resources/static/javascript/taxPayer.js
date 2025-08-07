import {displayTable, getColumns, showError} from "./selectionQuery.js";

//  Get country once at top
const country = localStorage.getItem("loggedInCountry");
if (!country) {
    alert("Please log in again.");
}

// Default API endpoint with country
const tableApi = `http://localhost:8080/api/displayTable/${country}?tableName=TAXPAYER_HAS_RESIDEIN_GOVERNS3`;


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
    const headers = ["Tier", "Valuation"];
    const headerRow = document.createElement('tr');

    headers.forEach((str) => {
        const th = document.createElement('th');
        if (str.toLowerCase() === "valuation") {
            th.textContent = "Total Value of Assets of all the Tax payers in the Region Type"
        } else {
            th.textContent = "Region Type Tier";
        }
        headerRow.appendChild(th);
    });

    table.appendChild(headerRow);

    Object.entries(data).forEach(([tier, row]) => {
        row.forEach((rowObject) => {
            const tr = document.createElement('tr');
            headers.forEach((header) => {
                const td = document.createElement('td');
                if (header.toLowerCase() === "Tier".toLowerCase()) {
                    td.textContent = tier;
                } else {
                    td.textContent = rowObject[header] || 'N/A';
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
    // const country = localStorage.getItem("loggedInCountry");
    // if (!country) {
    //     alert("Please log in again.");
    //     return;
    // }

    let apiUrl;
    switch (newSelectedVal) {
        case "default":
            apiUrl = tableApi;
            break;
        case "taxFiled":
            apiUrl = `http://localhost:8080/api/filter/taxFiled/${country}`;
            break;
        case "taxNotFiled":
            apiUrl = `http://localhost:8080/api/filter/taxNotFiled/${country}`;
            break;
        case "groupByRegion":
            apiUrl = `http://localhost:8080/api/filter/${country}/regions`;
            break;
        case "assetHave":
            window.location.href = "assetHave.html";
            break;
        case "avgAsset":
            apiUrl = `http://localhost:8080/api/filter/${country}/averageassets`;
            break;
        default:
            console.error("Unknown filter option selected:", newSelectedVal);
            showError("Invalid selection. Please choose a valid option.");
            return;
    }

    // Fetch and display table
    let data;
    if (newSelectedVal === "groupByRegion") {
        data = await fetchTableData(apiUrl);
        displayTable2(data);
    } else {
        data = await fetchTaxSelection(apiUrl);
        console.log(apiUrl);
        displayTable(data);
    }
}


window.onload = async ()=> {
    const initData = await fetchTableData(tableApi);
    displayTable(initData);
}

window.handleFilterChange = handleFilterChange;
// const tableApi = /api/displayTable?tableName=TAXPAYER_HAS_RESIDEIN_GOVERNS3