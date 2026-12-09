document.addEventListener("DOMContentLoaded", () => {
    const searchForm = document.querySelector(".search-form");
    const searchInput = document.getElementById("searchInput");

    if (searchForm && searchInput) {
        searchForm.addEventListener("submit", () => {
            searchInput.value = searchInput.value.trim();
        });
    }

    document.querySelectorAll("tr.clickable-row[data-href]").forEach((row) => {
        row.addEventListener("click", (event) => {
            if (event.target.closest("a, button, input, select, .action-cell")) {
                return;
            }
            const href = row.getAttribute("data-href");
            if (href) {
                window.location.href = href;
            }
        });
    });
});