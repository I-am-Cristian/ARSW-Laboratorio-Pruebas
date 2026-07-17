const createForm = document.querySelector('#create-form');
const findForm = document.querySelector('#find-form');
const status = document.querySelector('[data-testid="order-status"]');
const error = document.querySelector('[data-testid="create-error"]');
const result = document.querySelector('[data-testid="order-result"]');

async function json(response) {
  const body = await response.json();
  if (!response.ok) throw new Error(body.detail || 'La solicitud no pudo completarse');
  return body;
}

createForm.addEventListener('submit', async event => {
  event.preventDefault(); status.textContent = ''; error.textContent = '';
  try {
    const order = await json(await fetch('/orders', {method: 'POST', headers: {'Content-Type': 'application/json'},
      body: JSON.stringify({customerId: document.querySelector('[data-testid="customer-id"]').value,
        total: Number(document.querySelector('[data-testid="order-total"]').value)})}));
    status.textContent = `${order.status} — ${order.id}`;
    document.querySelector('[data-testid="order-id"]').value = order.id;
  } catch (cause) { error.textContent = cause.message; }
});

findForm.addEventListener('submit', async event => {
  event.preventDefault(); result.textContent = '';
  try {
    const id = encodeURIComponent(document.querySelector('[data-testid="order-id"]').value);
    result.textContent = JSON.stringify(await json(await fetch(`/orders/${id}`)), null, 2);
  } catch (cause) { result.textContent = cause.message; }
});
