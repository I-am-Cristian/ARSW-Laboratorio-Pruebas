const { test, expect } = require('@playwright/test');

test('crea un pedido exitosamente', async ({ page }) => {
  await page.goto('/');
  await page.getByTestId('customer-id').fill('CUS-01');
  await page.getByTestId('order-total').fill('120000');
  const createResponse = page.waitForResponse(response =>
    response.url().endsWith('/orders') && response.request().method() === 'POST');
  await page.getByTestId('create-order').click();
  expect((await createResponse).status()).toBe(201);
  await expect(page.getByTestId('order-status')).toContainText('CREATED', { timeout: 15000 });
});

test('muestra error si el total supera el máximo', async ({ page }) => {
  await page.goto('/');
  await page.getByTestId('customer-id').fill('CUS-02');
  await page.getByTestId('order-total').fill('6000000');
  const invalidResponse = page.waitForResponse(response =>
    response.url().endsWith('/orders') && response.request().method() === 'POST');
  await page.getByTestId('create-order').click();
  expect((await invalidResponse).status()).toBe(400);
  await expect(page.getByTestId('create-error')).toContainText('valor máximo');
});

test('consulta por ID un pedido recién creado', async ({ page }) => {
  await page.goto('/');
  await page.getByTestId('customer-id').fill('CUS-03');
  await page.getByTestId('order-total').fill('250000');
  const createResponse = page.waitForResponse(response =>
    response.url().endsWith('/orders') && response.request().method() === 'POST');
  await page.getByTestId('create-order').click();
  expect((await createResponse).status()).toBe(201);
  await expect(page.getByTestId('order-status')).toContainText('CREATED', { timeout: 15000 });
  const findResponse = page.waitForResponse(response =>
    response.url().includes('/orders/ORD-') && response.request().method() === 'GET');
  await page.getByTestId('find-order').click();
  expect((await findResponse).status()).toBe(200);
  await expect(page.getByTestId('order-result')).toContainText('CUS-03');
  await expect(page.getByTestId('order-result')).toContainText('CREATED');
});
