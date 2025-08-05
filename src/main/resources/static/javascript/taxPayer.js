function fetchData(url) {
    const resultDiv = document.getElementById('result');
    resultDiv.innerHTML = "Loading...";

    fetch(url)
        .then(response => {
            if (!response.ok) {
                throw new Error("Network response was not ok");
            }
            return response.json();
        })
        .then(data => {
            if (!Array.isArray(data) || data.length === 0) {
                resultDiv.innerHTML = "<p>No records found.</p>";
                return;
            }

            resultDiv.innerHTML = data.map(record => {
                const rows = Object.entries(record).map(
                    ([key, value]) => `<strong>${key}:</strong> ${value}`
                ).join('<br>');
                return `<div class="record">${rows}</div>`;
            }).join('');
        })
        .catch(err => {
            console.error(err);
            resultDiv.innerHTML = "<p>Error fetching data.</p>";
        });
}

function renderGroupedData(groupedData, container) {
    const groupKeys = Object.keys(groupedData);
    if (groupKeys.length === 0) {
        container.innerHTML = "<p>No records found.</p>";
        return;
    }

    container.innerHTML = groupKeys.map(group => {
        const header = `<h4><u>Region ${group}</u></h4>`;
        const records = groupedData[group].map(record => {
            const rows = Object.entries(record)
                .map(([key, value]) => `<strong>${key}:</strong> ${value}`)
                .join('<br>');
            return `<div class="record">${rows}</div>`;
        }).join('');
        return `<div class="group">${header}${records}</div>`;
    }).join('');
}

function fetchAndRenderGroupedData(url) {
    const resultDiv = document.getElementById('result');
    resultDiv.innerHTML = "Loading...";

    fetch(url)
        .then(response => {
            if (!response.ok) {
                throw new Error("Network response was not ok");
            }
            return response.json();
        })
        .then(data => {
            const rows = data.taxPayers || []; // Access the array inside the JSON object
            if (rows.length === 0) {
                resultDiv.innerHTML = "<p>No records found.</p>";
                return;
            }
            resultDiv.innerHTML = rows.map(row =>
                `<p>${row.tpID} - ${row.Name} - ${row.Income}</p>`
            ).join('');

        })
        .catch(err => {
            console.error(err);
            resultDiv.innerHTML = "<p>Error fetching data.</p>";
        });
}