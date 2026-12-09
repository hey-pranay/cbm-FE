const table = document.getElementById("productLineTable");
const message = document.getElementById("message");

async function loadProductLines() {

    try {

        const response = await fetch("/product-lines/api");

        if (!response.ok) {
            throw new Error("Unable to load product lines.");
        }

        const result = await response.json();
        const productLines = result.content;

        table.replaceChildren();
        message.textContent = "";

        if (productLines.length === 0) {
            showTableMessage("No product lines found.");
            return;
        }

        productLines.forEach(item => {

            const row = document.createElement("tr");

            const nameCell = document.createElement("td");

            const link = document.createElement("a");

            link.textContent = item.productLine;

            link.href = "/products?category=" +
                encodeURIComponent(item.productLine);

            link.className = "category-link";

            nameCell.appendChild(link);

            const descriptionCell =
                document.createElement("td");

            const description = item.textDescription || "";

            descriptionCell.textContent =
                description.length > 100
                    ? description.substring(0, 100) + "..."
                    : description;

            descriptionCell.title = description;

            row.appendChild(nameCell);
            row.appendChild(descriptionCell);

            table.appendChild(row);
        });

    } catch (error) {

        showTableMessage(error.message);
    }
}

function showTableMessage(text) {

    table.replaceChildren();

    const row = document.createElement("tr");
    const cell = document.createElement("td");

    cell.colSpan = 2;
    cell.textContent = text;

    row.appendChild(cell);
    table.appendChild(row);
}

loadProductLines();