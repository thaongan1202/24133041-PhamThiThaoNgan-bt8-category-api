const productForm = document.getElementById("product-form");
const productRows = document.getElementById("product-rows");
const productMessage = document.getElementById("product-message");
const productPageLabel = document.getElementById("product-page");
const productPrev = document.getElementById("product-prev");
const productNext = document.getElementById("product-next");
const productState = { page: 0, totalPages: 0, size: 8, keyword: "", categoryId: "" };
const productById = new Map();

function setProductMessage(text, isError) {
    productMessage.textContent = text || "";
    productMessage.classList.toggle("error", Boolean(isError));
}

async function apiRequest(url, options) {
    const response = await fetch(url, options || {});
    if (response.status === 204) return null;
    let body = {};
    try { body = await response.json(); } catch (error) { body = {}; }
    if (!response.ok) throw new Error(body.message || "Yêu cầu thất bại (" + response.status + ")");
    return body;
}

function appendOption(select, value, text) {
    const option = document.createElement("option");
    option.value = value;
    option.textContent = text;
    select.appendChild(option);
}

async function loadCategoryOptions() {
    const result = await apiRequest("/api/category?size=100&page=0");
    const editSelect = document.getElementById("product-category");
    const filterSelect = document.getElementById("product-filter-category");
    editSelect.replaceChildren();
    filterSelect.replaceChildren();
    appendOption(editSelect, "", "Chọn category");
    appendOption(filterSelect, "", "Tất cả category");
    result.content.forEach(function (category) {
        appendOption(editSelect, category.categoryId, category.categoryName);
        appendOption(filterSelect, category.categoryId, category.categoryName);
    });
}

function cell(row, text) {
    const node = document.createElement("td");
    node.textContent = text == null ? "" : text;
    row.appendChild(node);
    return node;
}

function formatMoney(value) {
    return new Intl.NumberFormat("vi-VN", { maximumFractionDigits: 2 }).format(value || 0);
}

async function loadProducts() {
    const params = new URLSearchParams({
        keyword: productState.keyword,
        page: String(productState.page),
        size: String(productState.size)
    });
    if (productState.categoryId) params.set("categoryId", productState.categoryId);
    try {
        const result = await apiRequest("/api/product?" + params.toString());
        if (result.totalPages > 0 && productState.page >= result.totalPages) {
            productState.page = result.totalPages - 1;
            return loadProducts();
        }
        productState.totalPages = result.totalPages;
        productById.clear();
        productRows.replaceChildren();
        result.content.forEach(function (product) {
            productById.set(String(product.productId), product);
            const row = document.createElement("tr");
            cell(row, product.productId);
            const imageCell = document.createElement("td");
            if (product.images) {
                const image = document.createElement("img");
                image.className = "table-image";
                image.src = "/images/" + encodeURIComponent(product.images);
                image.alt = product.productName;
                imageCell.appendChild(image);
            } else {
                imageCell.textContent = "—";
            }
            row.appendChild(imageCell);
            cell(row, product.productName);
            cell(row, product.categoryName);
            cell(row, product.quantity);
            cell(row, formatMoney(product.unitPrice));
            cell(row, product.discount + "%");
            cell(row, product.status === 1 ? "Đang bán" : "Ngừng bán");

            const actionsCell = document.createElement("td");
            const actions = document.createElement("div");
            actions.className = "row-actions";
            const edit = document.createElement("button");
            edit.type = "button";
            edit.className = "button button-secondary";
            edit.textContent = "Sửa";
            edit.addEventListener("click", function () { editProduct(product); });
            const remove = document.createElement("button");
            remove.type = "button";
            remove.className = "button button-danger";
            remove.textContent = "Xóa";
            remove.addEventListener("click", function () { deleteProduct(product); });
            actions.append(edit, remove);
            actionsCell.appendChild(actions);
            row.appendChild(actionsCell);
            productRows.appendChild(row);
        });
        document.getElementById("product-count").textContent = result.totalElements + " sản phẩm";
        productPageLabel.textContent = result.totalPages === 0
            ? "Không có trang"
            : "Trang " + (result.page + 1) + " / " + result.totalPages;
        productPrev.disabled = result.first || result.totalPages === 0;
        productNext.disabled = result.last || result.totalPages === 0;
    } catch (error) {
        setProductMessage(error.message, true);
    }
}

function editProduct(product) {
    document.getElementById("product-id").value = product.productId;
    document.getElementById("product-name").value = product.productName;
    document.getElementById("product-category").value = product.categoryId;
    document.getElementById("product-quantity").value = product.quantity;
    document.getElementById("product-price").value = product.unitPrice;
    document.getElementById("product-discount").value = product.discount;
    document.getElementById("product-description").value = product.description;
    document.getElementById("product-status").value = product.status;
    document.getElementById("product-form-title").textContent = "Cập nhật Product #" + product.productId;
    document.getElementById("product-submit").textContent = "Lưu thay đổi";
    document.getElementById("product-cancel").classList.remove("hidden");
    setProductMessage("Chọn ảnh mới nếu muốn thay ảnh hiện tại.", false);
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetProductForm() {
    productForm.reset();
    document.getElementById("product-id").value = "";
    document.getElementById("product-quantity").value = "0";
    document.getElementById("product-discount").value = "0";
    document.getElementById("product-status").value = "1";
    document.getElementById("product-form-title").textContent = "Thêm Product";
    document.getElementById("product-submit").textContent = "Thêm Product";
    document.getElementById("product-cancel").classList.add("hidden");
}

async function deleteProduct(product) {
    if (!window.confirm("Xóa sản phẩm “" + product.productName + "”?")) return;
    try {
        await apiRequest("/api/product/" + product.productId, { method: "DELETE" });
        setProductMessage("Đã xóa sản phẩm.", false);
        await loadProducts();
    } catch (error) {
        setProductMessage(error.message, true);
    }
}

productForm.addEventListener("submit", async function (event) {
    event.preventDefault();
    const id = document.getElementById("product-id").value;
    const url = id ? "/api/product/" + id : "/api/product";
    try {
        await apiRequest(url, {
            method: id ? "PUT" : "POST",
            body: new FormData(productForm)
        });
        resetProductForm();
        setProductMessage(id ? "Đã cập nhật sản phẩm." : "Đã thêm sản phẩm.", false);
        productState.page = 0;
        await loadProducts();
    } catch (error) {
        setProductMessage(error.message, true);
    }
});

document.getElementById("product-cancel").addEventListener("click", function () {
    resetProductForm();
    setProductMessage("", false);
});
document.getElementById("product-search").addEventListener("submit", function (event) {
    event.preventDefault();
    productState.keyword = document.getElementById("product-keyword").value.trim();
    productState.categoryId = document.getElementById("product-filter-category").value;
    productState.page = 0;
    loadProducts();
});
productPrev.addEventListener("click", function () {
    if (productState.page > 0) productState.page -= 1;
    loadProducts();
});
productNext.addEventListener("click", function () {
    if (productState.page + 1 < productState.totalPages) productState.page += 1;
    loadProducts();
});

loadCategoryOptions()
    .then(loadProducts)
    .catch(function (error) { setProductMessage(error.message, true); });
