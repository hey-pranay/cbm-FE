
const addProductLineForm = document.getElementById("addProductLineForm");
const formMessage = document.getElementById("formMessage");
const saveButton = document.getElementById("saveButton");

// Submit form
addProductLineForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const productLine = document.getElementById("productLine").value.trim();
    const textDescription = document.getElementById("textDescription").value.trim();
    const htmlDescription = document.getElementById("htmlDescription").value.trim();

    if (productLine === "") {
        showMessage("Product Line is required.", "error");
        return;
    }

    const productLineData = {
        productLine: productLine,
        textDescription: textDescription,
        htmlDescription: htmlDescription,
    };

    saveButton.disabled = true;
    saveButton.textContent = "Saving...";

    try {

        const response = await fetch(`${BASE_URL}/api/product-lines`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(productLineData)
        });

        if (response.ok) {

            showMessage("Product Line added successfully!", "success");

            setTimeout(function () {
                window.location.href = "/product-lines/list";
            }, 1000);

        } else {

            const errorMessage = await response.text();

            showMessage(
                errorMessage || "Failed to add Product Line.",
                "error"
            );
        }

    } catch (error) {

        console.error("Error adding Product Line:", error);

        showMessage(
            "Unable to connect to the backend server.",
            "error"
        );

    } finally {

        saveButton.disabled = false;
        saveButton.textContent = "Save Product Line";
    }

});

function showMessage(message, type) {

    formMessage.textContent = message;
    formMessage.className = "form-message " + type;
}