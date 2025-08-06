function fetchTotalAssetCost() {
    const costInput = document.getElementById('cost').value.trim();
    const resultDiv = document.getElementById('result');
    const country = localStorage.getItem("loggedInCountry");

    if (!country) {
        resultDiv.innerHTML = "<div style='text-align:center;'>Please log in again.</div>";
        return;
    }

    if (costInput.trim() === "" || isNaN(costInput)) {
        resultDiv.innerHTML = "<div style='text-align:center;'>Invalid input.</div>";
        return;
    }
    resultDiv.textContent = "Loading...";
    fetch(`http://localhost:8080/totalAssetCost/${country}?cost=${costInput}`)
        .then(response => response.json())
        .then(data => {
            let table = `
                <div class="result-table-container">
                    <table>
                        <tr>
                            <th>Taxpayer ID</th>
                            <th>Total Cost</th>
                        </tr>
            `;
            for (let tpID in data) {
                table += `
                    <tr>
                        <td>${tpID}</td>
                        <td>${data[tpID]}</td>
                    </tr>
                `;
            }
            table += `</table></div>`;
            resultDiv.innerHTML = table;
        })
        .catch(err => {
            resultDiv.textContent = "Error fetching data: " + err;
        });
}
