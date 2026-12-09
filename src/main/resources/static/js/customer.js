document.addEventListener("DOMContentLoaded", function () {

    document.querySelectorAll(".customer-row").forEach(function (row) {

        row.addEventListener("click", function (event) {

            if (event.target.closest("a, button, input, select")) {
                return;
            }

            window.location.href = row.dataset.href;

        });

        row.addEventListener("keydown", function (event) {

            if (event.target !== row) {
                return;
            }

            if (event.key === "Enter" || event.key === " ") {

                event.preventDefault();

                window.location.href = row.dataset.href;

            }

        });

    });

});