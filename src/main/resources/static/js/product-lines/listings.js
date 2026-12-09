/* ==========================================
   API CONFIGURATION
========================================== */

const API_URL = BASE_URL + "/api/product-lines";


/* ==========================================
   DOM ELEMENTS
========================================== */

const tableBody = document.getElementById("productLinesTableBody");
const tableWrapper = document.getElementById("tableWrapper");

const loadingMessage = document.getElementById("loadingMessage");
const errorMessage = document.getElementById("errorMessage");
const emptyMessage = document.getElementById("emptyMessage");
const searchEmptyMessage = document.getElementById("searchEmptyMessage");

const totalCount = document.getElementById("totalCount");

const searchInput = document.getElementById("searchInput");
const searchButton = document.getElementById("searchButton");

const sortSelect = document.getElementById("sortSelect");
const pageSizeSelect = document.getElementById("pageSize");

const paginationContainer =
    document.getElementById("paginationContainer");

const previousButton = document.getElementById("previousButton");
const nextButton = document.getElementById("nextButton");
const pageInfo = document.getElementById("pageInfo");


const clearSearchButton = document.getElementById("clearSearchButton");

/* ==========================================
   APPLICATION STATE
========================================== */

// Backend page numbers start from 0.
let currentPage = 0;

let pageSize = 5;

let sortDirection = "asc";

let keyword = "";


/* ==========================================
   LOAD PRODUCT LINES
========================================== */

async function loadProductLines() {

    showLoading();

    try {

        const params = new URLSearchParams();

        params.append("page", currentPage);
        params.append("size", pageSize);
        params.append("sortBy", "productLine");
        params.append("direction", sortDirection);

        if (keyword !== "") {
            params.append("keyword", keyword);
        }

        const requestURL = API_URL + "?" + params.toString();

        console.log("Request URL:", requestURL);

        const response = await fetch(requestURL);

        if (!response.ok) {
            throw new Error(
                "Failed to load product lines. Status: " + response.status
            );
        }

        const result = await response.json();

        console.log("Product Lines Response:", result);

        if (!result || !Array.isArray(result.content)) {
            throw new Error("Invalid API response format.");
        }

        displayProductLines(result);

    } catch (error) {

        console.error("Product Lines API Error:", error);

        showError(error.message);

    }

}


/* ==========================================
   DISPLAY PRODUCT LINES
========================================== */

function displayProductLines(result) {

    tableBody.innerHTML = "";

    hideLoading();
    hideError();

    const productLines = result.content;

    totalCount.textContent = result.totalElements;

    // No records returned by the backend.
    if (productLines.length === 0) {

        tableWrapper.classList.add("hidden");
        paginationContainer.classList.add("hidden");

        if (keyword !== "") {

            emptyMessage.classList.add("hidden");
            searchEmptyMessage.classList.remove("hidden");

        } else {

            searchEmptyMessage.classList.add("hidden");
            emptyMessage.classList.remove("hidden");

        }

        return;
    }

    // Hide empty states.
    emptyMessage.classList.add("hidden");
    searchEmptyMessage.classList.add("hidden");

    tableWrapper.classList.remove("hidden");

    // Generate table rows.
    productLines.forEach(function (productLine, index) {

        const row = document.createElement("tr");

        // Serial number within the current page.
        const serialCell = document.createElement("td");
        serialCell.className = "serial-number";

        const serialNumber =
            (result.pageNumber * result.pageSize) + index + 1;

        serialCell.textContent = serialNumber;


        // Product line name.
        const nameCell = document.createElement("td");
        nameCell.className = "product-line-name";

        nameCell.textContent =
            productLine.productLine || "Unnamed Product Line";


        // Description.
        // Description.
        const description = productLine.textDescription || "No description available";

        const shortDescription = description.length > 100
            ? description.substring(0, 100) + "..."
            : description;

        const descriptionCell = document.createElement("td");
        descriptionCell.className = "description-cell";
        descriptionCell.textContent = shortDescription;


// Action buttons.
        const actionCell = document.createElement("td");
        actionCell.className = "action-cell";

        const actionGroup = document.createElement("div");
        actionGroup.className = "action-group";

// View Details.
        const detailsLink = document.createElement("a");

        detailsLink.className = "open-link";
        detailsLink.textContent = "View Details";

        detailsLink.href =
            "/product-lines/details?productLine=" +
            encodeURIComponent(productLine.productLine);

        // Update.
        const updateLink = document.createElement("a");

        updateLink.className = "edit-link";
        updateLink.textContent = "Edit";

        updateLink.href =
            "/product-lines/update?productLine=" +
            encodeURIComponent(productLine.productLine);

        // Add links to action group.
        actionGroup.appendChild(detailsLink);
        actionGroup.appendChild(updateLink);

        actionCell.appendChild(actionGroup);


        // Add cells to row.
        row.appendChild(serialCell);
        row.appendChild(nameCell);
        row.appendChild(descriptionCell);
        row.appendChild(actionCell);

        tableBody.appendChild(row);

    });

    updatePagination(result);

}


/* ==========================================
   PAGINATION
========================================== */

function updatePagination(result) {

    const totalPages = result.totalPages;

    // No need to display pagination for a single page.
    if (totalPages <= 1) {

        paginationContainer.classList.add("hidden");

        return;
    }

    paginationContainer.classList.remove("hidden");

    // Backend page number starts at 0.
    // Displayed page number starts at 1.
    const displayedPage = result.pageNumber + 1;

    pageInfo.textContent =
        "Page " + displayedPage + " of " + totalPages;

    previousButton.disabled = result.pageNumber === 0;

    nextButton.disabled = result.last;

}


/* ==========================================
   PREVIOUS PAGE
========================================== */

previousButton.addEventListener("click", function () {

    if (currentPage > 0) {

        currentPage--;

        loadProductLines();

    }

});


/* ==========================================
   NEXT PAGE
========================================== */

nextButton.addEventListener("click", function () {

    currentPage++;

    loadProductLines();

});

/* ==========================================
   SEARCH
========================================== */

function searchProductLines() {

    keyword = searchInput.value.trim();

    // New search starts from the first page.
    currentPage = 0;

    clearSearchButton.hidden = keyword === "";

    loadProductLines();
}


// Search button.
searchButton.addEventListener("click", function () {

    searchProductLines();

});


// Press Enter to search.
searchInput.addEventListener("keydown", function (event) {

    if (event.key === "Enter") {

        searchProductLines();

    }

});


// Show X when the user types something.
searchInput.addEventListener("input", function () {

    clearSearchButton.hidden = this.value.trim() === "";

});


// Clear search and reload all records.
clearSearchButton.addEventListener("click", function () {

    searchInput.value = "";

    keyword = "";

    currentPage = 0;

    clearSearchButton.hidden = true;

    loadProductLines();

});


/* ==========================================
   SORTING
========================================== */

sortSelect.addEventListener("change", function () {

    sortDirection = this.value;

    // Sorting starts from the first page.
    currentPage = 0;

    loadProductLines();

});


/* ==========================================
   PAGE SIZE
========================================== */

pageSizeSelect.addEventListener("change", function () {

    pageSize = Number(this.value);

    // Changing page size starts from the first page.
    currentPage = 0;

    loadProductLines();

});


/* ==========================================
   LOADING STATE
========================================== */

function showLoading() {

    loadingMessage.classList.remove("hidden");

    errorMessage.classList.add("hidden");
    emptyMessage.classList.add("hidden");
    searchEmptyMessage.classList.add("hidden");

    tableWrapper.classList.add("hidden");
    paginationContainer.classList.add("hidden");

}

function hideLoading() {

    loadingMessage.classList.add("hidden");

}


/* ==========================================
   ERROR STATE
========================================== */

function showError(message) {

    hideLoading();

    tableBody.innerHTML = "";

    tableWrapper.classList.add("hidden");
    paginationContainer.classList.add("hidden");

    emptyMessage.classList.add("hidden");
    searchEmptyMessage.classList.add("hidden");

    totalCount.textContent = "0";

    errorMessage.textContent =
        "Unable to load product lines: " + message;

    errorMessage.classList.remove("hidden");

}

function hideError() {

    errorMessage.classList.add("hidden");

}


/* ==========================================
   INITIALIZE PAGE
========================================== */

loadProductLines();