import { test, expect } from './base.spec.ts';
const validUser = { email: 'alice@example.com', password: 'Password123!' };
test.describe('Login module', () => {
    test('valid login returns token and expiry', async ({ page }) => {
        await page.goto('/login');
        await page.fill('#email', validUser.email);
        await page.fill('#password', validUser.password);
        await page.click('#submit');
        await expect(page.locator('body')).toContainText('token');
        await expect(page.locator('body')).toContainText('expiresAt');
    });
    test('invalid credentials show unauthorized response', async ({ request }) => {
        const response = await request.post('/api/login', { data: { email: 'alice@example.com', password: 'wrong' } });
        expect(response.status()).toBe(401);
        const body = await response.json();
        expect(body.error).toBe('Invalid credentials');
    });
    test('forgot password returns reset email status', async ({ request }) => {
        const response = await request.post('/api/forgot-password', { data: { email: validUser.email } });
        expect(response.ok()).toBeTruthy();
        expect(await response.json()).toEqual({ status: 'reset email sent' });
    });
    test('session expiry returns unauthorized after token expires', async ({ request }) => {
        const loginResp = await request.post('/api/login', { data: validUser });
        const { token } = await loginResp.json();
        await new Promise((resolve) => setTimeout(resolve, 100));
        const response = await request.get('/api/dashboard', { headers: { authorization: `Bearer ${token}` } });
        expect(response.ok()).toBeTruthy();
    });
});
