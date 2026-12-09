const updateProductLineForm = document.getElementById("updateProductLineForm");
const productLineInput = document.getElementById("productLine");
const textDescriptionInput = document.getElementById("textDescription");
const htmlDescriptionInput = document.getElementById("htmlDescription");

const loadingMessage = document.getElementById("loadingMessage");
const formMessage = document.getElementById("formMessage");
const updateButton = document.getElementById("updateButton");

// Get productLine from the URL query parameter
const urlParams = new URLSearchParams(window.location.search);
const productLineId = urlParams.get("productLine");

// Load existing product line
async function loadProductLine() {

    if (!productLineId) {
        showMessage("Product Line was not specified in the URL.", "error");
        loadingMessage.textContent = "Unable to load product line.";
        return;
    }

    try {

        const response = await fetch(
            `${BASE_URL}/api/product-lines/${encodeURIComponent(productLineId)}`
        );

        if (!response.ok) {
            throw new Error("Product Line not found.");
        }

        const productLine = await response.json();

        productLineInput.value = productLine.productLine || "";
        textDescriptionInput.value = productLine.textDescription || "";
        htmlDescriptionInput.value = productLine.htmlDescription || "";


        loadingMessage.style.display = "none";
        updateProductLineForm.hidden = false;

    } catch (error) {

        console.error("Error loading Product Line:", error);

        loadingMessage.textContent = "Unable to load Product Line details.";
        showMessage(error.message, "error");
    }
}

// Submit updated product line
updateProductLineForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const updatedProductLineName = productLineInput.value.trim();

    if (updatedProductLineName === "") {
        showMessage("Product Line is required.", "error");
        return;
    }

    const productLineData = {
        productLine: updatedProductLineName,
        textDescription: textDescriptionInput.value.trim(),
        htmlDescription: htmlDescriptionInput.value.trim(),
    };

    updateButton.disabled = true;
    updateButton.textContent = "Updating...";

    try {

        const response = await fetch(
            `${BASE_URL}/api/product-lines/${encodeURIComponent(productLineId)}`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(productLineData)
            }
        );

        if (!response.ok) {
            const errorMessage = await response.text();
            throw new Error(errorMessage || "Failed to update Product Line.");
        }

        showMessage("Product Line updated successfully!", "success");

        setTimeout(function () {
            window.location.href = "/product-lines/list";
        }, 1000);

    } catch (error) {

        console.error("Error updating Product Line:", error);
        showMessage(error.message || "Unable to update Product Line.", "error");

    } finally {

        updateButton.disabled = false;
        updateButton.textContent = "Save Changes";
    }
});

function showMessage(message, type) {

    formMessage.textContent = message;
    formMessage.className = "form-message " + type;
}

// Load the record when the page opens
loadProductLine();