
// =========================================
// PRODUCT LINE DETAILS
// =========================================

// Read Product Line from URL
const urlParams = new URLSearchParams(window.location.search);
const productLine = urlParams.get("productLine");

// Page elements
const loadingMessage = document.getElementById("loadingMessage");
const errorMessage = document.getElementById("errorMessage");
const detailsContent = document.getElementById("detailsContent");
const editButton = document.getElementById("editButton");

// Product pagination
let currentPage = 0;
let totalPages = 0;
let totalElements = 0;


// =========================================
// INITIALIZE DETAILS PAGE
// =========================================

async function initializeDetailsPage() {

    if (!productLine) {
        showPageError("Product Line was not specified.");
        return;
    }

    try {

        // Fetch product line information and statistics
        const results = await Promise.all([
            fetchProductLineDetails(),
            fetchProductLineStatistics()
        ]);

        displayProductLineDetails(results[0]);
        displayProductLineStatistics(results[1]);

        detailsContent.hidden = false;
        loadingMessage.style.display = "none";

        // Load associated products separately
        await loadAssociatedProducts();

    } catch (error) {

        console.error("Error loading Product Line:", error);
        showPageError(error.message);

    }
}


// =========================================
// FETCH PRODUCT LINE DETAILS
// =========================================

async function fetchProductLineDetails() {

    const response = await fetch(
        `${BASE_URL}/api/product-lines/${encodeURIComponent(productLine)}`
    );

    if (!response.ok) {
        throw new Error("Unable to retrieve Product Line details.");
    }

    return await response.json();
}


// =========================================
// DISPLAY PRODUCT LINE DETAILS
// =========================================

function displayProductLineDetails(data) {

    document.getElementById("productLineName").textContent =
        data.productLine || "-";

    document.getElementById("textDescription").textContent =
        data.textDescription || "No text description available.";

    const htmlDescription = document.getElementById("htmlDescription");

    if (data.htmlDescription) {
        // Only render HTML that comes from trusted, controlled content.
        htmlDescription.innerHTML = data.htmlDescription;
    } else {
        htmlDescription.textContent = "No HTML description available.";
    }

}


// =========================================
// FETCH PRODUCT LINE STATISTICS
// =========================================

async function fetchProductLineStatistics() {

    const response = await fetch(
        `${BASE_URL}/api/product-lines/${encodeURIComponent(productLine)}/statistics`
    );

    if (!response.ok) {
        throw new Error("Unable to retrieve Product Line statistics.");
    }

    return await response.json();
}


// =========================================
// DISPLAY PRODUCT LINE STATISTICS
// =========================================

function displayProductLineStatistics(data) {

    document.getElementById("totalProducts").textContent =
        Number(data.totalProducts || 0).toLocaleString("en-US");

    document.getElementById("totalQuantityInStock").textContent =
        Number(data.totalQuantityInStock || 0).toLocaleString("en-US");

    document.getElementById("averagePrice").textContent =
        formatCurrency(data.averagePrice);

    document.getElementById("highestPrice").textContent =
        formatCurrency(data.highestPrice);

    document.getElementById("lowestPrice").textContent =
        formatCurrency(data.lowestPrice);

}


// =========================================
// FETCH ASSOCIATED PRODUCTS
// =========================================

async function loadAssociatedProducts() {

    const productsLoading = document.getElementById("productsLoading");
    const productsError = document.getElementById("productsError");
    const productsEmpty = document.getElementById("productsEmpty");
    const productsTableContainer =
        document.getElementById("productsTableContainer");

    productsLoading.style.display = "block";
    productsError.style.display = "none";
    productsEmpty.hidden = true;
    productsTableContainer.hidden = true;

    try {

        const response = await fetch(
            `${BASE_URL}/api/product-lines/${encodeURIComponent(productLine)}/products?page=${currentPage}`
        );

        if (!response.ok) {
            throw new Error("Unable to retrieve associated products.");
        }

        const data = await response.json();

        // Spring HATEOAS PagedModel response
        const products = data.content || [];
        const page = data.page || {};

        totalPages = page.totalPages || 0;
        totalElements = page.totalElements || 0;

        productsLoading.style.display = "none";

        document.getElementById("productCount").textContent =
            `${totalElements.toLocaleString("en-US")} Products`;

        if (products.length === 0) {

            productsEmpty.hidden = false;
            updatePagination();
            return;
        }

        displayAssociatedProducts(products);

        productsTableContainer.hidden = false;

        updatePagination();

    } catch (error) {

        console.error("Error loading associated products:", error);

        productsLoading.style.display = "none";
        productsError.textContent = error.message;
        productsError.style.display = "block";

    }

}


// =========================================
// DISPLAY ASSOCIATED PRODUCTS
// =========================================

function displayAssociatedProducts(products) {

    const tableBody = document.getElementById("productsTableBody");

    tableBody.innerHTML = "";

    products.forEach(function (product, index) {

        const row = document.createElement("tr");

        const serialNumber = (currentPage * getPageSize()) + index + 1;

        row.innerHTML = `
            <td>${serialNumber}</td>
            <td>${escapeHTML(product.productCode)}</td>
            <td>${escapeHTML(product.productName)}</td>
            <td>${escapeHTML(product.productScale)}</td>
            <td>${escapeHTML(product.productVendor)}</td>
            <td>${formatCurrency(product.buyPrice)}</td>
            <td>${formatCurrency(product.msrp)}</td>
        `;

        tableBody.appendChild(row);

    });

}


// =========================================
// PAGINATION
// =========================================

function updatePagination() {

    const pagination = document.getElementById("productsPagination");
    const previousButton = document.getElementById("previousPageButton");
    const nextButton = document.getElementById("nextPageButton");
    const pageInfo = document.getElementById("pageInfo");

    if (totalPages <= 1) {
        pagination.hidden = true;
        return;
    }

    pagination.hidden = false;

    pageInfo.textContent =
        `Page ${currentPage + 1} of ${totalPages}`;

    previousButton.disabled = currentPage === 0;

    nextButton.disabled = currentPage >= totalPages - 1;

}


// Previous page
document.getElementById("previousPageButton").addEventListener(
    "click",
    async function () {

        if (currentPage > 0) {

            currentPage--;

            await loadAssociatedProducts();
        }

    }
);


// Next page
document.getElementById("nextPageButton").addEventListener(
    "click",
    async function () {

        if (currentPage < totalPages - 1) {

            currentPage++;

            await loadAssociatedProducts();
        }

    }
);


// =========================================
// EDIT PRODUCT LINE
// =========================================

editButton.addEventListener("click", function () {

    window.location.href =
        `/product-lines/update?productLine=${encodeURIComponent(productLine)}`;

});


// =========================================
// HELPER FUNCTIONS
// =========================================

function formatCurrency(value) {

    if (value === null || value === undefined || value === "") {
        return "-";
    }

    return "$" + Number(value).toLocaleString("en-US", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });

}


function getPageSize() {

    // Uses the default page size configured by the backend.
    // Update this value if your ProductService uses another size.
    return 10;

}


function escapeHTML(value) {

    if (value === null || value === undefined) {
        return "-";
    }

    return String(value).replace(/[&<>"']/g, function (character) {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        };

        return entities[character];

    });

}


function showPageError(message) {

    loadingMessage.style.display = "none";

    errorMessage.textContent = message;
    errorMessage.style.display = "block";

}


// =========================================
// START PAGE
// =========================================

initializeDetailsPage();