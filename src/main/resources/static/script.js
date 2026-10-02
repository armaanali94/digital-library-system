let allResources = [];
let selectedBorrowResourceId = null;
let selectedPurchaseResourceId = null;

document.addEventListener("DOMContentLoaded", function () {
    createBorrowModal();
    createPurchaseModal();
    createSearchSuggestions();

    fetch("/api/categories/all")
        .then(response => response.json())
        .then(categories => {
            loadCategories(categories);
        })
        .catch(error => console.error("Error loading categories:", error));

    fetch("/api/resources/all")
        .then(response => response.json())
        .then(resources => {
            allResources = resources;
            displayResources(resources, "Featured Resources");
        })
        .catch(error => console.error("Error loading resources:", error));

    setupSearch();
});

function loadCategories(categories) {
    const row = document.querySelector("#categories .row");

    if (!row) {
        return;
    }

    row.innerHTML = "";

    categories.forEach(function (category) {
        const col = document.createElement("div");

        col.className = "col-md-4 col-sm-6";

        col.innerHTML = `
            <div class="category-card"
                 style="cursor: pointer;"
                 data-category="${category.name}">

                <div class="category-icon">
                    <i class="bi bi-journal-bookmark"></i>
                </div>

                <h4>${category.name}</h4>

                <p class="text-muted mb-0">
                    Explore resources in this category
                </p>

            </div>
        `;

        const categoryCard =
            col.querySelector(".category-card");

        categoryCard.addEventListener("click", function () {
            const selectedCategory =
                this.getAttribute("data-category");

            filterResourcesByCategory(selectedCategory);
        });

        row.appendChild(col);
    });
}

function filterResourcesByCategory(categoryName) {
    const filteredResources = [];

    for (let i = 0; i < allResources.length; i++) {
        const resource = allResources[i];

        if (
            resource.category &&
            resource.category.name === categoryName
        ) {
            filteredResources.push(resource);
        }
    }

    displayResources(
        filteredResources,
        `Resources in "${categoryName}"`
    );

    const resourcesSection =
        document.getElementById("resources");

    if (resourcesSection) {
        resourcesSection.scrollIntoView({
            behavior: "smooth"
        });
    }
}

function displayResources(resources, title) {
    const resourceRow =
        document.querySelector("#resources .row");

    const sectionTitle =
        document.querySelector(
            "#resources .section-title h2"
        );

    const sectionDescription =
        document.querySelector(
            "#resources .section-title p"
        );

    if (!resourceRow) {
        return;
    }

    if (sectionTitle) {
        sectionTitle.textContent =
            title || "Featured Resources";
    }

    if (sectionDescription) {
        sectionDescription.textContent =
            "Showing " + resources.length + " result(s)";
    }

    resourceRow.innerHTML = "";

    if (resources.length === 0) {
        resourceRow.innerHTML = `
            <div class="col-12">
                <p class="text-center text-muted">
                    No resources found.
                </p>
            </div>
        `;

        return;
    }

    const loggedIn =
        sessionStorage.getItem("loggedIn") === "true";

    const role =
        sessionStorage.getItem("userRole");

    resources.forEach(function (book) {
        const cardCol =
            document.createElement("div");

        cardCol.className =
            "col-md-4 mb-4";

        let price = 0;

        if (
            book.price !== null &&
            book.price !== undefined
        ) {
            price = Number(book.price);
        }

        let hasFile = false;

        if (
            book.fileUrl &&
            book.fileUrl.trim() !== ""
        ) {
            hasFile = true;
        }

        let buttons = "";

        if (hasFile === false) {
            buttons = `
                <button
                    class="btn btn-secondary btn-sm w-100"
                    disabled>

                    <i class="bi bi-x-circle"></i>
                    Not Available

                </button>
            `;
        } else if (loggedIn === false) {
            buttons = `
                <button
                    class="btn btn-outline-primary btn-sm w-100 mb-2"
                    onclick="goToLogin()">

                    <i class="bi bi-journal-plus"></i>
                    Login to Borrow

                </button>
            `;

            if (price > 0) {
                buttons += `
                    <button
                        class="btn btn-success btn-sm w-100"
                        onclick="goToLogin()">

                        <i class="bi bi-bag-check"></i>
                        Login to Purchase

                    </button>
                `;
            }

        } else if (role === "student") {
            buttons = `
                <button
                    class="btn btn-outline-primary btn-sm w-100 mb-2"
                    onclick="openBorrowModal(${book.id}, '${escapeText(book.title)}')">

                    <i class="bi bi-journal-plus"></i>
                    Borrow Resource

                </button>
            `;

            if (price > 0) {
                buttons += `
                    <button
                        class="btn btn-success btn-sm w-100"
                        onclick="openPurchaseModal(
                            ${book.id},
                            '${escapeText(book.title)}',
                            ${price}
                        )">

                        <i class="bi bi-bag-check"></i>
                        Purchase Resource

                    </button>
                `;
            }
        }

        let authorText = "";

        if (book.author) {
            authorText = `
                <p class="small mb-1">
                    <strong>Author:</strong>
                    ${book.author.name}
                </p>
            `;
        }

        let categoryText = "";

        if (book.category) {
            categoryText = `
                <p class="small mb-3">
                    <strong>Category:</strong>
                    ${book.category.name}
                </p>
            `;
        }

        let priceText = "Free";

        if (price > 0) {
            priceText = "₹" + price;
        }

        cardCol.innerHTML = `
            <div class="resource-card h-100">

                <div class="resource-icon">
                    <i class="bi bi-book"></i>
                </div>

                <div class="p-4">

                    <h5>${book.title}</h5>

                    <p class="text-muted small">
                        ${book.description || "No description available."}
                    </p>

                    ${authorText}

                    ${categoryText}

                    <div class="d-flex justify-content-between align-items-center mt-3">

                        <span class="badge bg-primary">
                            ${book.resourceType || "Resource"}
                        </span>

                        <span class="fw-bold">
                            ${priceText}
                        </span>

                    </div>

                    <div class="mt-3">
                        ${buttons}
                    </div>

                </div>

            </div>
        `;

        resourceRow.appendChild(cardCol);
    });
}

function createSearchSuggestions() {
    const searchBox =
        document.querySelector(".search-box");

    if (!searchBox) {
        return;
    }

    const input =
        searchBox.querySelector("input");

    if (!input) {
        return;
    }

    input.id = "searchInput";
    input.autocomplete = "off";

    const suggestionBox =
        document.createElement("div");

    suggestionBox.id =
        "searchSuggestions";

    suggestionBox.style.position =
        "absolute";

    suggestionBox.style.top =
        "55px";

    suggestionBox.style.left =
        "0";

    suggestionBox.style.right =
        "0";

    suggestionBox.style.background =
        "white";

    suggestionBox.style.borderRadius =
        "10px";

    suggestionBox.style.boxShadow =
        "0 10px 25px rgba(0, 0, 0, 0.18)";

    suggestionBox.style.zIndex =
        "1000";

    suggestionBox.style.overflow =
        "hidden";

    suggestionBox.style.display =
        "none";

    suggestionBox.style.textAlign =
        "left";

    searchBox.appendChild(suggestionBox);
}

function setupSearch() {
    const searchInput =
        document.getElementById("searchInput");

    const searchButton =
        document.querySelector(".search-box button");

    if (!searchInput) {
        return;
    }

    searchInput.addEventListener(
        "input",
        function () {
            const searchText =
                this.value
                    .trim()
                    .toLowerCase();

            showSearchSuggestions(searchText);

            if (searchText === "") {
                displayResources(
                    allResources,
                    "Featured Resources"
                );

                return;
            }

            const filtered =
                findResources(searchText);

            displayResources(
                filtered,
                "Search Results"
            );
        }
    );

    if (searchButton) {
        searchButton.addEventListener(
            "click",
            function () {
                searchResources();
            }
        );
    }

    document.addEventListener(
        "click",
        function (event) {
            const searchBox =
                document.querySelector(
                    ".search-box"
                );

            const suggestionBox =
                document.getElementById(
                    "searchSuggestions"
                );

            if (
                searchBox &&
                suggestionBox &&
                searchBox.contains(event.target) === false
            ) {
                suggestionBox.style.display =
                    "none";
            }
        }
    );
}

function findResources(searchText) {
    const filtered = [];

    for (let i = 0; i < allResources.length; i++) {
        const resource =
            allResources[i];

        let title = "";
        let description = "";
        let type = "";
        let author = "";
        let category = "";

        if (resource.title) {
            title =
                resource.title.toLowerCase();
        }

        if (resource.description) {
            description =
                resource.description.toLowerCase();
        }

        if (resource.resourceType) {
            type =
                resource.resourceType.toLowerCase();
        }

        if (
            resource.author &&
            resource.author.name
        ) {
            author =
                resource.author.name.toLowerCase();
        }

        if (
            resource.category &&
            resource.category.name
        ) {
            category =
                resource.category.name.toLowerCase();
        }

        if (
            title.includes(searchText) ||
            description.includes(searchText) ||
            type.includes(searchText) ||
            author.includes(searchText) ||
            category.includes(searchText)
        ) {
            filtered.push(resource);
        }
    }

    return filtered;
}

function showSearchSuggestions(searchText) {
    const suggestionBox =
        document.getElementById(
            "searchSuggestions"
        );

    if (!suggestionBox) {
        return;
    }

    suggestionBox.innerHTML = "";

    if (searchText === "") {
        suggestionBox.style.display =
            "none";

        return;
    }

    const matches =
        findResources(searchText);

    if (matches.length === 0) {
        suggestionBox.innerHTML = `
            <div
                style="
                    padding: 14px 16px;
                    color: #6c757d;
                ">

                <i class="bi bi-search me-2"></i>
                No matching resources

            </div>
        `;

        suggestionBox.style.display =
            "block";

        return;
    }

    let count = matches.length;

    if (count > 6) {
        count = 6;
    }

    for (let i = 0; i < count; i++) {
        const resource =
            matches[i];

        const item =
            document.createElement("div");

        item.style.padding =
            "12px 16px";

        item.style.cursor =
            "pointer";

        item.style.borderBottom =
            "1px solid #eeeeee";

        item.style.color =
            "#212529";

        item.style.background =
            "white";

        let details = "";

        if (
            resource.author &&
            resource.author.name
        ) {
            details =
                resource.author.name;
        }

        if (
            resource.category &&
            resource.category.name
        ) {
            if (details !== "") {
                details += " • ";
            }

            details +=
                resource.category.name;
        }

        item.innerHTML = `
            <div class="d-flex align-items-center">

                <div
                    style="
                        width: 38px;
                        height: 38px;
                        border-radius: 8px;
                        background: #f2e6cf;
                        color: #8a6d3b;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        margin-right: 12px;
                    ">

                    <i class="bi bi-book"></i>

                </div>

                <div>

                    <div
                        style="
                            font-weight: 600;
                        ">

                        ${resource.title}

                    </div>

                    <div
                        style="
                            font-size: 12px;
                            color: #6c757d;
                        ">

                        ${details}

                    </div>

                </div>

            </div>
        `;

        item.addEventListener(
            "mouseenter",
            function () {
                this.style.background =
                    "#fff8eb";
            }
        );

        item.addEventListener(
            "mouseleave",
            function () {
                this.style.background =
                    "white";
            }
        );

        item.addEventListener(
            "click",
            function () {
                selectSearchResource(
                    resource
                );
            }
        );

        suggestionBox.appendChild(item);
    }

    suggestionBox.style.display =
        "block";
}

function selectSearchResource(resource) {
    const searchInput =
        document.getElementById(
            "searchInput"
        );

    const suggestionBox =
        document.getElementById(
            "searchSuggestions"
        );

    if (searchInput) {
        searchInput.value =
            resource.title;
    }

    if (suggestionBox) {
        suggestionBox.style.display =
            "none";
    }

    const selectedResource = [];

    selectedResource.push(resource);

    displayResources(
        selectedResource,
        "Search Result"
    );

    const resourcesSection =
        document.getElementById(
            "resources"
        );

    if (resourcesSection) {
        resourcesSection.scrollIntoView({
            behavior: "smooth"
        });
    }
}

function searchResources() {
    const searchInput =
        document.getElementById(
            "searchInput"
        );

    if (!searchInput) {
        return;
    }

    const searchText =
        searchInput.value
            .trim()
            .toLowerCase();

    if (searchText === "") {
        displayResources(
            allResources,
            "Featured Resources"
        );

        return;
    }

    const filtered =
        findResources(searchText);

    displayResources(
        filtered,
        "Search Results"
    );

    const suggestionBox =
        document.getElementById(
            "searchSuggestions"
        );

    if (suggestionBox) {
        suggestionBox.style.display =
            "none";
    }

    const resourcesSection =
        document.getElementById(
            "resources"
        );

    if (resourcesSection) {
        resourcesSection.scrollIntoView({
            behavior: "smooth"
        });
    }
}

function goToLogin() {
    window.location.href =
        "/login.html";
}

function createBorrowModal() {
    if (
        document.getElementById(
            "borrowModal"
        )
    ) {
        return;
    }

    const modal =
        document.createElement("div");

    modal.innerHTML = `
        <div
            class="modal fade"
            id="borrowModal"
            tabindex="-1">

            <div class="modal-dialog modal-dialog-centered">

                <div class="modal-content">

                    <div class="modal-header">

                        <h5 class="modal-title">
                            Borrow Resource
                        </h5>

                        <button
                            type="button"
                            class="btn-close"
                            data-bs-dismiss="modal">
                        </button>

                    </div>

                    <div class="modal-body">

                        <p
                            id="borrowResourceTitle"
                            class="fw-bold">
                        </p>

                        <label
                            for="borrowDueDate"
                            class="form-label">

                            Select Due Date

                        </label>

                        <input
                            type="date"
                            class="form-control"
                            id="borrowDueDate"
                            required>

                        <p class="text-muted small mt-2">
                            Maximum borrowing period is 10 days.
                        </p>

                    </div>

                    <div class="modal-footer">

                        <button
                            type="button"
                            class="btn btn-secondary"
                            data-bs-dismiss="modal">

                            Cancel

                        </button>

                        <button
                            type="button"
                            class="btn btn-primary"
                            onclick="confirmBorrow()">

                            Borrow

                        </button>

                    </div>

                </div>

            </div>

        </div>
    `;

    document.body.appendChild(
        modal.firstElementChild
    );
}

function openBorrowModal(resourceId, title) {
    if (
        sessionStorage.getItem(
            "loggedIn"
        ) !== "true"
    ) {
        goToLogin();
        return;
    }

    if (
        sessionStorage.getItem(
            "userRole"
        ) !== "student"
    ) {
        alert(
            "Only students can borrow resources."
        );

        return;
    }

    selectedBorrowResourceId =
        resourceId;

    const titleElement =
        document.getElementById(
            "borrowResourceTitle"
        );

    const dueDateInput =
        document.getElementById(
            "borrowDueDate"
        );

    titleElement.textContent =
        title;

    const today =
        new Date();

    const maximumDate =
        new Date();

    maximumDate.setDate(
        maximumDate.getDate() + 10
    );

    dueDateInput.min =
        formatDate(today);

    dueDateInput.max =
        formatDate(maximumDate);

    dueDateInput.value = "";

    const modal =
        new bootstrap.Modal(
            document.getElementById(
                "borrowModal"
            )
        );

    modal.show();
}

function confirmBorrow() {
    const userId =
        sessionStorage.getItem(
            "userId"
        );

    const dueDate =
        document.getElementById(
            "borrowDueDate"
        ).value;

    if (!userId) {
        alert("Please login again.");
        return;
    }

    if (!dueDate) {
        alert(
            "Please select a due date."
        );

        return;
    }

    let resource = null;

    for (
        let i = 0;
        i < allResources.length;
        i++
    ) {
        if (
            allResources[i].id ===
            selectedBorrowResourceId
        ) {
            resource =
                allResources[i];

            break;
        }
    }

    if (
        resource === null ||
        !resource.fileUrl
    ) {
        alert(
            "This resource is not available."
        );

        return;
    }

    const borrowData = {
        user: {
            id: Number(userId)
        },
        resource: {
            id: selectedBorrowResourceId
        },
        dueDate: dueDate
    };

    fetch("/api/borrows/add", {
        method: "POST",
        headers: {
            "Content-Type":
                "application/json"
        },
        body:
            JSON.stringify(
                borrowData
            )
    })
        .then(function (response) {

            if (!response.ok) {
                throw new Error(
                    "Unable to borrow resource"
                );
            }

            return response.json();
        })
        .then(function () {

            const modalElement =
                document.getElementById(
                    "borrowModal"
                );

            const modal =
                bootstrap.Modal.getInstance(
                    modalElement
                );

            if (modal) {
                modal.hide();
            }

            alert(
                "Resource borrowed successfully."
            );

            window.location.href =
                "/my-borrows.html";
        })
        .catch(function (error) {

            console.error(error);

            alert(
                "Unable to borrow resource. Please check the selected due date."
            );
        });
}

function createPurchaseModal() {
    if (
        document.getElementById(
            "purchaseModal"
        )
    ) {
        return;
    }

    const modal =
        document.createElement("div");

    modal.innerHTML = `
        <div
            class="modal fade"
            id="purchaseModal"
            tabindex="-1">

            <div class="modal-dialog modal-dialog-centered">

                <div class="modal-content">

                    <div class="modal-header">

                        <h5 class="modal-title">
                            Purchase Resource
                        </h5>

                        <button
                            type="button"
                            class="btn-close"
                            data-bs-dismiss="modal">
                        </button>

                    </div>

                    <div class="modal-body">

                        <p>
                            <strong>Resource:</strong>
                            <span id="purchaseResourceTitle"></span>
                        </p>

                        <p>
                            <strong>Price:</strong>
                            ₹<span id="purchaseResourcePrice"></span>
                        </p>

                        <div class="alert alert-info mb-0">
                            This is a demo payment for the college project.
                            No real money will be charged.
                        </div>

                    </div>

                    <div class="modal-footer">

                        <button
                            type="button"
                            class="btn btn-secondary"
                            data-bs-dismiss="modal">

                            Cancel

                        </button>

                        <button
                            type="button"
                            class="btn btn-success"
                            onclick="confirmPurchase()">

                            Complete Purchase

                        </button>

                    </div>

                </div>

            </div>

        </div>
    `;

    document.body.appendChild(
        modal.firstElementChild
    );
}

function openPurchaseModal(
    resourceId,
    title,
    price
) {
    if (
        sessionStorage.getItem(
            "loggedIn"
        ) !== "true"
    ) {
        goToLogin();
        return;
    }

    if (
        sessionStorage.getItem(
            "userRole"
        ) !== "student"
    ) {
        alert(
            "Only students can purchase resources."
        );

        return;
    }

    selectedPurchaseResourceId =
        resourceId;

    document
        .getElementById(
            "purchaseResourceTitle"
        )
        .textContent =
        title;

    document
        .getElementById(
            "purchaseResourcePrice"
        )
        .textContent =
        Number(price);

    const modal =
        new bootstrap.Modal(
            document.getElementById(
                "purchaseModal"
            )
        );

    modal.show();
}

function confirmPurchase() {
    const userId =
        sessionStorage.getItem(
            "userId"
        );

    if (!userId) {
        alert("Please login again.");
        return;
    }

    let resource = null;

    for (
        let i = 0;
        i < allResources.length;
        i++
    ) {
        if (
            allResources[i].id ===
            selectedPurchaseResourceId
        ) {
            resource =
                allResources[i];

            break;
        }
    }

    if (resource === null) {
        alert("Resource not found.");
        return;
    }

    if (!resource.fileUrl) {
        alert(
            "This resource is not available."
        );

        return;
    }

    const purchaseData = {
        user: {
            id: Number(userId)
        },
        resource: {
            id: selectedPurchaseResourceId
        },
        amount: resource.price,
        paymentId:
            "PAY-" + Date.now(),
        paymentStatus:
            "Paid",
        purchaseDate:
            getLocalDateTime()
    };

    fetch("/api/purchases/add", {
        method: "POST",
        headers: {
            "Content-Type":
                "application/json"
        },
        body:
            JSON.stringify(
                purchaseData
            )
    })
        .then(function (response) {

            if (!response.ok) {
                throw new Error(
                    "Unable to complete purchase"
                );
            }

            return response.json();
        })
        .then(function () {

            const modalElement =
                document.getElementById(
                    "purchaseModal"
                );

            const modal =
                bootstrap.Modal.getInstance(
                    modalElement
                );

            if (modal) {
                modal.hide();
            }

            alert(
                "Purchase completed successfully."
            );

            window.location.href =
                "/my-purchases.html";
        })
        .catch(function (error) {

            console.error(error);

            alert(
                "Unable to complete purchase."
            );
        });
}

function formatDate(date) {
    const year =
        date.getFullYear();

    const month =
        String(
            date.getMonth() + 1
        ).padStart(2, "0");

    const day =
        String(
            date.getDate()
        ).padStart(2, "0");

    return (
        year +
        "-" +
        month +
        "-" +
        day
    );
}

function getLocalDateTime() {
    const date =
        new Date();

    const year =
        date.getFullYear();

    const month =
        String(
            date.getMonth() + 1
        ).padStart(2, "0");

    const day =
        String(
            date.getDate()
        ).padStart(2, "0");

    const hours =
        String(
            date.getHours()
        ).padStart(2, "0");

    const minutes =
        String(
            date.getMinutes()
        ).padStart(2, "0");

    const seconds =
        String(
            date.getSeconds()
        ).padStart(2, "0");

    return (
        year +
        "-" +
        month +
        "-" +
        day +
        "T" +
        hours +
        ":" +
        minutes +
        ":" +
        seconds
    );
}

function escapeText(text) {
    if (!text) {
        return "";
    }

    return text
        .replace(/\\/g, "\\\\")
        .replace(/'/g, "\\'");
}