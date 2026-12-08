const API = "/products/api";

let currentPage = 0;
let totalPages = 0;
let editCode = null;
let selectedProduct = null;

const pageSize = 10;

const $ = id => document.getElementById(id);

// API Request

async function request(url, options = {}) {

    const response = await fetch(url, options);

    if (!response.ok) {
        throw new Error("Request failed: " + response.status);
    }

    const text = await response.text();

    if (!text) return null;

    const contentType = response.headers.get("content-type") || "";

    return contentType.includes("json")
        ? JSON.parse(text)
        : text;
}

// Display table message

function tableMessage(message) {

    const tbody = $("productTable");

    tbody.replaceChildren();

    const row = tbody.insertRow();
    const cell = row.insertCell();

    cell.colSpan = 6;
    cell.textContent = message;
}

// Load Products

async function loadProducts() {

    try {

        $("message").textContent = "";

        tableMessage("Loading products...");

        const params = new URLSearchParams({
            page: currentPage,
            search: $("search").value.trim(),
            category: $("category").value
        });

        const data = await request(
            API + "?" + params.toString()
        );

        if (!data || !Array.isArray(data.content)) {
            throw new Error("Unexpected product API response");
        }

        const products = data.content;
        const page = data.page || data;

        totalPages = page.totalPages || 0;

        const tbody = $("productTable");

        tbody.replaceChildren();

        products.forEach((product, index) => {

            const row = document.createElement("tr");

            const values = [
                currentPage * pageSize + index + 1,
                product.productCode,
                product.productName,
                getCategory(product),
                formatPrice(product.buyPrice)
            ];

            values.forEach(value => {

                const cell = document.createElement("td");

                cell.textContent = value ?? "";

                row.appendChild(cell);
            });

            const actions = document.createElement("td");

            const view = document.createElement("button");

            view.textContent = "View";
            view.className = "action-btn";

            view.onclick = () =>
                viewProduct(product.productCode);

            const edit = document.createElement("button");

            edit.textContent = "Edit";
            edit.className = "action-btn";

            edit.onclick = () =>
                openEdit(product.productCode);

            actions.append(view, edit);

            row.appendChild(actions);

            tbody.appendChild(row);
        });

        if (products.length === 0) {
            tableMessage("No products found.");
        }

        updatePagination(
            page.totalElements || 0,
            products.length
        );

    } catch (error) {

        tableMessage("Unable to load products.");

        $("message").textContent = error.message;

        $("prevBtn").disabled = true;
        $("nextBtn").disabled = true;

        console.error(error);
    }
}

// Category

function getCategory(product) {

    if (typeof product.productLine === "object") {

        return product.productLine?.productLine || "";
    }

    return product.productLine || "";
}

// Format Price

function formatPrice(value) {

    return value == null
        ? "-"
        : Number(value).toFixed(2);
}

// Pagination

function updatePagination(total, count) {

    const start = count === 0
        ? 0
        : currentPage * pageSize + 1;

    const end = count === 0
        ? 0
        : currentPage * pageSize + count;

    $("pageInfo").textContent =
        `Showing ${start}-${end} of ${total} products`;

    $("pageNumber").textContent =
        totalPages === 0
            ? 0
            : currentPage + 1;

    $("prevBtn").disabled = currentPage === 0;

    $("nextBtn").disabled =
        currentPage + 1 >= totalPages;
}

function previousPage() {

    if (currentPage > 0) {

        currentPage--;

        loadProducts();
    }
}

function nextPage() {

    if (currentPage + 1 < totalPages) {

        currentPage++;

        loadProducts();
    }
}

// Search and Category Filter

function applyFilters() {

    currentPage = 0;

    loadProducts();
}

// Add Product

function openAdd() {

    editCode = null;

    $("productForm").reset();

    $("productCode").readOnly = false;

    $("modalTitle").textContent = "Add Product";

    $("formMessage").textContent = "";

    $("productModal").showModal();
}

// Edit Product

async function openEdit(code) {

    try {

        const product = await request(
            API + "/" + encodeURIComponent(code)
        );

        editCode = code;

        $("modalTitle").textContent = "Edit Product";

        $("formMessage").textContent = "";

        $("productCode").value = product.productCode;

        $("productCode").readOnly = true;

        $("productName").value = product.productName;

        $("productLine").value = getCategory(product);

        $("productScale").value = product.productScale;

        $("productVendor").value = product.productVendor;

        $("buyPrice").value = product.buyPrice;

        $("msrp").value = product.msrp ?? product.MSRP;

        $("productDescription").value =
            product.productDescription;

        $("productModal").showModal();

    } catch (error) {

        $("message").textContent =
            "Unable to fetch product information.";

        console.error(error);
    }
}

// Close Product Form

function closeForm() {

    $("productModal").close();
}

// Save Product

$("productForm").addEventListener(
    "submit",
    async event => {

        event.preventDefault();

        const product = {

            productCode: $("productCode").value.trim(),

            productName: $("productName").value.trim(),

            productLine: $("productLine").value,

            productScale: $("productScale").value.trim(),

            productVendor: $("productVendor").value.trim(),

            productDescription:
                $("productDescription").value.trim(),

            buyPrice: Number($("buyPrice").value),

            msrp: Number($("msrp").value)
        };

        const url = editCode
            ? API + "/" + encodeURIComponent(editCode)
            : API;

        const method = editCode ? "PUT" : "POST";

        $("saveBtn").disabled = true;

        $("formMessage").textContent = "";

        try {

            await request(url, {

                method: method,

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(product)
            });

            closeForm();

            await loadProducts();

            $("message").textContent =
                "Product saved successfully.";

        } catch (error) {

            $("formMessage").textContent =
                "Unable to save product: " + error.message;

            console.error(error);

        } finally {

            $("saveBtn").disabled = false;
        }
    }
);

// Product Details

async function viewProduct(code) {

    try {

        const product = await request(
            API + "/" + encodeURIComponent(code)
        );

        selectedProduct = code;

        $("detailName").textContent = product.productName;

        const fields = {

            "Product Code": product.productCode,

            "Product Name": product.productName,

            "Category": getCategory(product),

            "Scale": product.productScale,

            "Vendor": product.productVendor,

            "Buy Price": formatPrice(product.buyPrice),

            "MSRP": formatPrice(product.msrp ?? product.MSRP),

            "Description": product.productDescription
        };

        const content = $("detailsContent");

        content.replaceChildren();

        Object.entries(fields).forEach(([label, value]) => {

            const field = document.createElement("div");

            field.className = "detail-field";

            if (label === "Description") {

                field.classList.add("full-width");
            }

            const heading = document.createElement("small");

            heading.textContent = label;

            const text = document.createElement("span");

            text.textContent = value ?? "";

            field.append(heading, text);

            content.appendChild(field);
        });

        $("detailsModal").showModal();

    } catch (error) {

        $("message").textContent =
            "Unable to load product details.";

        console.error(error);
    }
}

function closeDetails() {

    $("detailsModal").close();
}

function editFromDetails() {

    closeDetails();

    openEdit(selectedProduct);
}

// Filter Events

$("category").addEventListener(
    "change",
    applyFilters
);

$("search").addEventListener(
    "keydown",
    event => {

        if (event.key === "Enter") {

            event.preventDefault();

            applyFilters();
        }
    }
);

// Initial Product Load

loadProducts();