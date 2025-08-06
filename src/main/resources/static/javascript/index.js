import {displayTable, getColumns} from "./selectionQuery.js";
import {fetchTableData} from "./taxPayer.js";


async function fetchBudgetData(country) {
    if (!country) {
        console.error('Country parameter is required');
        return null;
    }
    try {
        const response = await fetch(`http://localhost:8080/api/government/${country}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        if (!response.ok) {
            console.error(`HTTP error! status: ${response.status}`);
            return null;
        }
        const data = await response.json();
        if (!data || typeof data !== 'object') {
            console.error('Malformed response data:', data);
            return null;
        }
        console.log('Government data retrieved', data);
        return data;
    } catch (error) {
        console.error('Error fetching data:', error)
        return null;
    }
}
// Usage: call fetchBudgetData inside an async function or handle the returned Promise
function renderBudgetChart(data) {
    if (!data || !Array.isArray(data.projects) || data.projects.length === 0) {
        console.error('Invalid or empty project data:', data);
        return;
    }

    const totalSpent = data.projects.reduce((sum, p) => sum + p.totalInvestment, 0);
    const remainingBudget = data.budget - totalSpent;

    const chartLabels = data.projects.map(p => `Project ${p.pID}: ${p.ManagerName}`);
    chartLabels.push('Remaining Budget');

    const chartData = data.projects.map(p => p.totalInvestment || 0);
    chartData.push(remainingBudget);

    const ctx = document.getElementById('progressChart')?.getContext('2d');
    if (!ctx) {
        console.error('Canvas element not found or invalid.');
        return;
    }

    if (window.budgetChart) window.budgetChart.destroy();

    window.budgetChart = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: chartLabels,
            datasets: [{
                data: chartData,
                backgroundColor: ['#4caf50', '#2196f3', '#ff9800', '#f44336']
            }]
        },
        options: {
            responsive: false,
            maintainAspectRatio: false,
            plugins: {
                title: {
                    display: true,
                    text: `Budget Breakdown for ${data.name || 'Unknown'}`
                }
            }
        }
    });

    document.getElementById('budget').textContent = data.budget.toString();
}

function renderProjectLinks(projects) {
    // const list = document.getElementById('projectList');

    const projectTable = document.getElementById('projectTable');
    const existingPTable = projectTable.querySelector('table');
    if (existingPTable) {
        projectTable.removeChild(existingPTable);
    }

    const table = document.createElement('table');
    const columns = ["PID", "Manager Name", "Start Date", "Est. End Date"];

    const headerRow = document.createElement('tr');

    columns.forEach(column => {
        const th = document.createElement('th');
        th.textContent = column;
        headerRow.appendChild(th);
    });
    table.appendChild(headerRow);

    projects.forEach(project => {
        const rowElement = document.createElement('tr');
        [project.pID, project.ManagerName, project.StartDate, project.EstEndDate].forEach(value => {
            const td = document.createElement('td');
            td.textContent = value !== undefined ? value : 'N/A';
            rowElement.appendChild(td);
        });
        table.appendChild(rowElement);
    });
    projectTable.appendChild(table);
    projectTable.style.display = 'block'; // Show the table container
    console.log("Table displayed successfully");

    // list.innerHTML = '';
    // projects.forEach(project => {
    //     const li = document.createElement('li');
    //     const link = document.createElement('a');
    //     link.href = `project_report_${project.pID}.html`;
    //     // link.textContent = project.name;
    //     // link.target = "_blank";
    //     li.appendChild(link);
    //     list.appendChild(li);
    // });
}

function commenceProject() {
    alert('Commence New Project functionality triggered.');
}

async function loadManagerNames() {
    const country = localStorage.getItem("loggedInCountry");
    if (!country) {
        alert("Please log in again.");
        return;
    }
    const data = await fetchTableData(`http://localhost:8080/api/managers/${country}/allCompletedProjects`);
    displayTable(data);
}

window.onload = async () => {

    const country = localStorage.getItem("loggedInCountry");
    if (!country) {
        alert("Please log in again.");
        return;
    }

    const budgetData = await fetchBudgetData(localStorage.getItem("loggedInCountry"));

    if (budgetData) {
        renderBudgetChart(budgetData);
        renderProjectLinks(budgetData.projects);
    } else {
        console.error('Failed to fetch or render budget data.');
    }
};

function logout() {
    console.log("Logout called, removing localStorage item");
    localStorage.removeItem("loggedInCountry");
    console.log("Item removed, current value:", localStorage.getItem("loggedInCountry"));
}


window.loadManagerNames = loadManagerNames;
window.logout = logout;