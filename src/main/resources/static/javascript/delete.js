import {fetchTableData} from "./taxPayer.js";
import {displayTable} from "./selectionQuery.js";

function deleteTaxpayer(tpID) {
    const formData = new FormData();
    formData.append('tpID', tpID);
    const params = new URLSearchParams(formData).toString();
    const country = localStorage.getItem("loggedInCountry");

    return fetch(`http://localhost:8080/deleteTaxPayer/${country}?` + params, { method: 'DELETE' })
        .then(response => response.json())
        .then(async data => {
            const resultDiv = document.getElementById('deleteResult');
            if (data.success) {
                resultDiv.innerText = "Delete successful!";
                resultDiv.style.color = "green";
            } else {
                resultDiv.innerText = data.error || "Delete failed! No such ID found.";
                resultDiv.style.color = "red";
            }
            const tableData = await fetchTableData(tableApi);
            displayTable(tableData);
            return data;
        })
        .catch(err => {
            const resultDiv = document.getElementById('deleteResult');
            resultDiv.innerText = 'Error deleting taxpayer.';
            resultDiv.style.color = "red";
            throw err;
        });
}

window.onload = async ()=> {
    fetchTableData(tableApi).then((data) => displayTable(data));
}
document.getElementById('deleteForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    const tpID = document.getElementById('tpID').value;
    const data = await deleteTaxpayer(tpID);
});
let country = localStorage.getItem("loggedInCountry");
const tableApi = `http://localhost:8080/api/displayTable/${country}?tableName=TAXPAYER_HAS_RESIDEIN_GOVERNS3`;
