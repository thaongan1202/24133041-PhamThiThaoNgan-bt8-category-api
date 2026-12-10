const categoryForm = document.getElementById("category-form");
const categoryRows = document.getElementById("category-rows");
const categoryMessage = document.getElementById("category-message");
const categoryPageLabel = document.getElementById("category-page");
const categoryPrev = document.getElementById("category-prev");
const categoryNext = document.getElementById("category-next");
const categoryState = { page: 0, totalPages: 0, size: 8, keyword: "" };

function setCategoryMessage(text, isError) {
    categoryMessage.textContent = text || "";
    categoryMessage.classList.toggle("error", Boolean(isError));
}

async function apiRequest(url, options) {
    const response = await fetch(url, options || {});
    if (response.status === 204) return null;
    let body = {};
    try { body = await response.json(); } catch (error) { body = {}; }
    if (!response.ok) throw new Error(body.message || "Yêu cầu thất bại (" + response.status + ")");
    return body;
}

function makeCell(row, text) {
    const cell = document.createElement("td");
    cell.textContent = text == null ? "" : text;
    row.appendChild(cell);
    return cell;
}

async function loadCategories() {
    const params = new URLSearchParams({
        keyword: categoryState.keyword,
        page: String(categoryState.page),
        size: String(categoryState.size)
    });
    try {
        const result = await apiRequest("/api/category?" + params.toString());
        if (result.totalPages > 0 && categoryState.page >= result.totalPages) {
            categoryState.page = result.totalPages - 1;
            return loadCategories();
        }
        categoryState.totalPages = result.totalPages;
        categoryRows.replaceChildren();
        result.content.forEach(function (category) {
            const row = document.createElement("tr");
            makeCell(row, category.categoryId);
            const imageCell = document.createElement("td");
            if (category.icon) {
                const image = document.createElement("img");
                image.className = "table-image";
                image.src = "/images/" + encodeURIComponent(category.icon);
                image.alt = category.categoryName;
                imageCell.appendChild(image);
            } else {
                imageCell.textContent = "—";
            }
            row.appendChild(imageCell);
            makeCell(row, category.categoryName);

            const actions = document.createElement("td");
            const actionGroup = document.createElement("div");
            actionGroup.className = "row-actions";
            const edit = document.createElement("button");
            edit.type = "button";
            edit.className = "button button-secondary";
            edit.textContent = "Sửa";
            edit.addEventListener("click", function () { editCategory(category); });
            const remove = document.createElement("button");
            remove.type = "button";
            remove.className = "button button-danger";
            remove.textContent = "Xóa";
            remove.addEventListener("click", function () { deleteCategory(category); });
            actionGroup.append(edit, remove);
            actions.appendChild(actionGroup);
            row.appendChild(actions);
            categoryRows.appendChild(row);
        });
        document.getElementById("category-count").textContent = result.totalElements + " category";
        categoryPageLabel.textContent = result.totalPages === 0
            ? "Không có trang"
            : "Trang " + (result.page + 1) + " / " + result.totalPages;
        categoryPrev.disabled = result.first || result.totalPages === 0;
        categoryNext.disabled = result.last || result.totalPages === 0;
    } catch (error) {
        setCategoryMessage(error.message, true);
    }
}

function editCategory(category) {
    document.getElementById("category-id").value = category.categoryId;
    document.getElementById("category-name").value = category.categoryName;
    document.getElementById("category-form-title").textContent = "Cập nhật Category #" + category.categoryId;
    document.getElementById("category-submit").textContent = "Lưu thay đổi";
    document.getElementById("category-cancel").classList.remove("hidden");
    setCategoryMessage("Chọn ảnh mới nếu muốn thay icon hiện tại.", false);
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetCategoryForm() {
    categoryForm.reset();
    document.getElementById("category-id").value = "";
    document.getElementById("category-form-title").textContent = "Thêm Category";
    document.getElementById("category-submit").textContent = "Thêm Category";
    document.getElementById("category-cancel").classList.add("hidden");
}

async function deleteCategory(category) {
    if (!window.confirm("Xóa category “" + category.categoryName + "”?")) return;
    try {
        await apiRequest("/api/category/" + category.categoryId, { method: "DELETE" });
        setCategoryMessage("Đã xóa category.", false);
        await loadCategories();
    } catch (error) {
        setCategoryMessage(error.message, true);
    }
}

categoryForm.addEventListener("submit", async function (event) {
    event.preventDefault();
    const id = document.getElementById("category-id").value;
    const url = id ? "/api/category/" + id : "/api/category";
    try {
        await apiRequest(url, {
            method: id ? "PUT" : "POST",
            body: new FormData(categoryForm)
        });
        resetCategoryForm();
        setCategoryMessage(id ? "Đã cập nhật category." : "Đã thêm category.", false);
        categoryState.page = 0;
        await loadCategories();
    } catch (error) {
        setCategoryMessage(error.message, true);
    }
});

document.getElementById("category-cancel").addEventListener("click", function () {
    resetCategoryForm();
    setCategoryMessage("", false);
});
document.getElementById("category-search").addEventListener("submit", function (event) {
    event.preventDefault();
    categoryState.keyword = document.getElementById("category-keyword").value.trim();
    categoryState.page = 0;
    loadCategories();
});
categoryPrev.addEventListener("click", function () {
    if (categoryState.page > 0) categoryState.page -= 1;
    loadCategories();
});
categoryNext.addEventListener("click", function () {
    if (categoryState.page + 1 < categoryState.totalPages) categoryState.page += 1;
    loadCategories();
});

loadCategories();
