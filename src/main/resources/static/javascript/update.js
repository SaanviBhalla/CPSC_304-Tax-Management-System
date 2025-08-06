import {displayTable, getColumns, showError} from "./selectionQuery.js";
import {fetchTableData} from "./taxPayer.js"
const taxPayerTableAPI = `/api/displayTable/Canada?tableName=TAXPAYER_HAS_RESIDEIN_GOVERNS3`;

window.onload = async () => {
    const initTable = await fetchTableData(taxPayerTableAPI);
    displayTable(initTable);
}

function populateDropdown(data) {
    const columnNames = getColumns(data);
    const dropdown = document.getElementById('filter-options');


    columnNames.forEach(column => {
        const option = document.createElement('option');
        option.value = column;
        option.textContent = column;
        dropdown.appendChild(option);
    });
}
