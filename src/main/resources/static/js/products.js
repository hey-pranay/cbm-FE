const API = "/products/api";

const params = new URLSearchParams(window.location.search);
const category = params.get("category") || "";

let currentPage = 0;
let totalPages = 0;
let editingCode = null;
let selectedProduct = null;

const table = document.getElementById("productTable");
const searchInput = document.getElementById("search");
const productModal = document.getElementById("productModal");
const detailsModal = document.getElementById("detailsModal");
const productForm = document.getElementById("productForm");
const message = document.getElementById("message");
const formMessage = document.getElementById("formMessage");

document.getElementById("selectedCategory").textContent =
    category ? "productLine: " + category : "";

async function request(url, options = {}) {

    const response = await fetch(url, options);

    if (!response.ok) {
        throw new Error(
            "Request failed. Status: " + response.status
        );
    }

    if (response.status === 204) {
        return null;
    }

    const body = await response.text();

    if (!body) {
        return null;
    }

    const contentType =
        response.headers.get("content-type") || "";

    return contentType.includes("json")
        ? JSON.parse(body)
        : body;
}

function getProductLine(product) {

    if (typeof product.productLine === "object") {

        return product.productLine?.productLine || "";
    }

    return product.productLine || "";
}

function getMSRP(product) {

    return product.msrp ?? product.MSRP ?? "";
}

function formatPrice(value) {

    if (value === null || value === undefined || value === "") {
        return "";
    }

    return Number(value).toFixed(2);
}

async function loadProducts() {

    try {

        const query = new URLSearchParams({

            page: currentPage,
            search: searchInput.value.trim(),
            category: category
        });

        const data = await request(
            API + "?" + query.toString()
        );

        if (!data || !Array.isArray(data.content)) {
            throw new Error("Unexpected product API response.");
        }

        const products = data.content;
        const pagination = data.page || data;

        totalPages = pagination.totalPages || 0;

        if (products.length === 0 && currentPage > 0) {

            currentPage = Math.max(0, totalPages - 1);

            await loadProducts();

            return;
        }

        renderProducts(products);
        updatePagination();

    } catch (error) {

        showTableMessage(error.message);

        totalPages = 0;
        updatePagination();
    }
}

function renderProducts(products) {

    table.replaceChildren();

    if (products.length === 0) {

        showTableMessage("No products found.");

        return;
    }

    products.forEach(product => {

        const row = document.createElement("tr");

        const values = [

            product.productCode,
            product.productName,
            getProductLine(product),
            formatPrice(product.buyPrice),
            formatPrice(getMSRP(product))
        ];

        values.forEach(value => {

            const cell = document.createElement("td");

            cell.textContent = value ?? "";

            row.appendChild(cell);
        });

        const actions = document.createElement("td");

        actions.className = "actions";

        const viewButton = document.createElement("button");

        viewButton.textContent = "View";
        viewButton.className = "action-btn view-btn";

        viewButton.onclick = () =>
            viewProduct(product.productCode);

        const editButton = document.createElement("button");

        editButton.textContent = "Edit";
        editButton.className = "action-btn edit-btn";

        editButton.onclick = () =>
            editProduct(product.productCode);

        actions.appendChild(viewButton);
        actions.appendChild(editButton);

        row.appendChild(actions);

        table.appendChild(row);

    });
}

function showTableMessage(text) {

    table.replaceChildren();

    const row = document.createElement("tr");
    const cell = document.createElement("td");

    cell.colSpan = 6;
    cell.textContent = text;

    row.appendChild(cell);
    table.appendChild(row);
}

function updatePagination() {

    document.getElementById("pageInfo").textContent =
        "Page " + (currentPage + 1) + " of " + totalPages;

    document.getElementById("prevBtn").disabled =
        currentPage === 0;

    document.getElementById("nextBtn").disabled =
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

let searchTimer;

searchInput.addEventListener("input", () => {

    clearTimeout(searchTimer);

    searchTimer = setTimeout(() => {

        currentPage = 0;

        loadProducts();

    }, 350);
});

function openAdd() {

    if (!category) {

        window.location.href = "/product-lines";

        return;
    }

    editingCode = null;

    productForm.reset();

    formMessage.textContent = "";

    document.getElementById("modalTitle").textContent =
        "Add Product";

    document.getElementById("saveBtn").textContent =
        "Save Product";

    document.getElementById("productCode").readOnly =
        false;

    document.getElementById("productLine").value =
        category;

    productModal.showModal();
}

async function editProduct(code) {

    try {

        const product = await request(
            API + "/" + encodeURIComponent(code)
        );

        openEditForm(product);

    } catch (error) {

        message.textContent = error.message;
    }
}

function openEditForm(product) {

    editingCode = product.productCode;

    formMessage.textContent = "";

    document.getElementById("modalTitle").textContent =
        "Edit Product";

    document.getElementById("saveBtn").textContent =
        "Update Product";

    document.getElementById("productCode").value =
        product.productCode;

    document.getElementById("productCode").readOnly =
        true;

    document.getElementById("productName").value =
        product.productName;

    document.getElementById("productLine").value =
        getProductLine(product);

    document.getElementById("productScale").value =
        product.productScale;

    document.getElementById("productVendor").value =
        product.productVendor;

    document.getElementById("buyPrice").value =
        product.buyPrice;

    document.getElementById("msrp").value =
        getMSRP(product);

    document.getElementById("productDescription").value =
        product.productDescription;

    productModal.showModal();
}

async function viewProduct(code) {

    try {

        selectedProduct = await request(
            API + "/" + encodeURIComponent(code)
        );

        const product = selectedProduct;

        const fields = {

            productCode: product.productCode,
            productName: product.productName,
            productLine: getProductLine(product),
            productScale: product.productScale,
            productVendor: product.productVendor,
            buyPrice: formatPrice(product.buyPrice),
            MSRP: formatPrice(getMSRP(product)),
            productDescription: product.productDescription
        };

        const content =
            document.getElementById("detailsContent");

        content.replaceChildren();

        Object.entries(fields).forEach(([key, value]) => {

            const field = document.createElement("div");

            field.className = "detail-field";

            if (key === "productDescription") {

                field.classList.add("full-width");
            }

            const label = document.createElement("label");

            label.textContent = key;

            const text = document.createElement("p");

            text.textContent = value ?? "";

            field.appendChild(label);
            field.appendChild(text);

            content.appendChild(field);
        });

        detailsModal.showModal();

    } catch (error) {

        message.textContent = error.message;
    }
}

function editFromDetails() {

    if (!selectedProduct) {
        return;
    }

    detailsModal.close();

    openEditForm(selectedProduct);
}

function closeForm() {

    productModal.close();
}

function closeDetails() {

    detailsModal.close();
}

productForm.addEventListener("submit", async event => {

    event.preventDefault();

    const saveButton = document.getElementById("saveBtn");

    const product = {

        productCode:
            document.getElementById("productCode").value.trim(),

        productName:
            document.getElementById("productName").value.trim(),

        productLine:
            document.getElementById("productLine").value,

        productScale:
            document.getElementById("productScale").value.trim(),

        productVendor:
            document.getElementById("productVendor").value.trim(),

        buyPrice:
            Number(document.getElementById("buyPrice").value),

        msrp:
            Number(document.getElementById("msrp").value),

        productDescription:
            document.getElementById("productDescription").value.trim()
    };

    const isEdit = editingCode !== null;

    const url = isEdit
        ? API + "/" + encodeURIComponent(editingCode)
        : API;

    try {

        saveButton.disabled = true;

        formMessage.textContent = "";

        await request(url, {

            method: isEdit ? "PUT" : "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(product)
        });

        closeForm();

        message.textContent = isEdit
            ? "Product updated successfully."
            : "Product added successfully.";

        await loadProducts();

    } catch (error) {

        formMessage.textContent = error.message;

    } finally {

        saveButton.disabled = false;
    }
});
// Pagination button event listeners
document.getElementById("prevBtn").addEventListener("click", previousPage);

document.getElementById("nextBtn").addEventListener("click", nextPage);

// Load products initially
loadProducts();