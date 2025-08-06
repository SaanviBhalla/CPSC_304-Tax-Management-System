document.getElementById('deleteForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const formData = new FormData(this);
    const params = new URLSearchParams(formData).toString();

    fetch('http://localhost:8080/deleteTaxPayer/Canada?' + params, { method: 'DELETE' })
        .then(response => response.json())
        .then(data => {
            const resultDiv = document.getElementById('deleteResult');
            if (data.success) {
                resultDiv.innerText = "Delete successful!";
                resultDiv.style.color = "green";
            } else {
                resultDiv.innerText = data.error || "Delete failed! No such ID found.";
                resultDiv.style.color = "red";
            }
        })
        .catch(err => {
            const resultDiv = document.getElementById('deleteResult');
            resultDiv.innerText = 'Error deleting taxpayer.';
            resultDiv.style.color = "red";
        });
});