const productList = document.getElementById('product-list');
const productForm = document.getElementById('product-form');
const statusSpan = document.getElementById('status');
let eventSource = null;
let lastEventId = null;
let retries = 0;
const MAX_RETRIES = 5;

function renderProduct(product, isNew = false) {
    const li = document.createElement('li');
    li.className = 'product-item';
    li.dataset.id = product.id;

    const info = document.createElement('div');
    info.className = 'product-info';

    const name = document.createElement('span');
    name.className = 'product-name';
    name.textContent = product.name;

    const price = document.createElement('span');
    price.className = 'product-price';
    price.textContent = `R$ ${Number(product.price).toFixed(2)}`;

    const desc = document.createElement('p');
    desc.className = 'product-description';
    desc.textContent = product.description || '';

    const btn = document.createElement('button');
    btn.className = 'btn btn-danger';
    btn.textContent = 'Excluir';
    btn.addEventListener('click', () => deleteProduct(product.id));

    info.append(name, price, desc);
    li.append(info, btn);
    productList.appendChild(li);

    if (isNew) {
        li.classList.add('new-item');
    }
}

async function loadInitialProducts() {
    try {
        const response = await fetch('/api/v1/products');
        const products = await response.json();
        productList.innerHTML = '';

        const content = products.content ? products.content : products;
        content.forEach(product => renderProduct(product, false));
    } catch (error) {
        console.error('Erro ao carregar lista inicial:', error);
    }
}

async function createProduct(event) {
    event.preventDefault();
    const name = document.getElementById('name').value;
    const price = parseFloat(document.getElementById('price').value);
    const stock = parseInt(document.getElementById('stock').value, 10);
    const description = document.getElementById('description').value.trim() || null;

    try {
        const response = await fetch('/api/v1/products', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, price, stock, description })
        });

        if (!response.ok) {
            const errorData = await response.json();
            return;
        }

        productForm.reset();
    } catch (error) {
        console.error('Erro ao criar produto:', error);
    }
}

async function deleteProduct(id) {
    try {
        await fetch(`/api/v1/products/${id}`, { method: 'DELETE' });
    } catch (error) {
        console.error('Erro ao deletar produto:', error);
    }
}

function startSseStream() {
    const url = lastEventId
        ? `/api/v1/products/stream?lastEventId=${lastEventId}`
        : '/api/v1/products/stream';

    eventSource = new EventSource(url);

    eventSource.onopen = () => {
        retries = 0;
        statusSpan.textContent = 'Conectado (Live)';
        statusSpan.className = 'status online';
    };

    eventSource.onerror = () => {
        statusSpan.textContent = 'Reconectando...';
        statusSpan.className = 'status offline';

        if (eventSource.readyState !== EventSource.CLOSED) return;

        if (retries >= MAX_RETRIES) {
            statusSpan.textContent = 'Desconectado';
            return;
        }

        const delay = Math.min(1000 * 2 ** retries, 30000) + Math.random() * 1000;
        retries++;
        setTimeout(startSseStream, delay);
    };

    eventSource.addEventListener('product-created', (event) => {
        lastEventId = event.lastEventId;
        const product = JSON.parse(event.data);
        if (!document.querySelector(`[data-id="${product.id}"]`)) {
            renderProduct(product, true);
        }
    });

    eventSource.addEventListener('product-deleted', (event) => {
        lastEventId = event.lastEventId;
        document.querySelector(`[data-id="${JSON.parse(event.data)}"]`)?.remove();
    });
}

window.addEventListener('beforeunload', () => {
    if (eventSource) {
        eventSource.close();
    }
});

productForm.addEventListener('submit', createProduct);
loadInitialProducts();
startSseStream();