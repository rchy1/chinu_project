import { test, expect } from './base.spec.ts';
const validUser = { email: 'admin@example.com', password: 'AdminPass1!' };
test.describe('Dashboard module', () => {
    test('dashboard page loads widget placeholder', async ({ page }) => {
        await page.goto('/dashboard');
        await expect(page.locator('h1[data-test-id="dashboard-title"]')).toHaveText('Dashboard');
    });
    test('dashboard API returns permissions and widgets', async ({ request }) => {
        const loginResp = await request.post('/api/login', { data: validUser });
        const { token } = await loginResp.json();
        const response = await request.get('/api/dashboard', { headers: { authorization: `Bearer ${token}` } });
        expect(response.status()).toBe(200);
        const body = await response.json();
        expect(body.widgets).toEqual(['tasks', 'activity']);
        expect(body.canSeeAdminPanel).toBe(true);
    });
});
