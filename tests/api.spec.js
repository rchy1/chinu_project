import { test, expect } from './base.spec.ts';
const validUser = { email: 'alice@example.com', password: 'Password123!' };
test.describe('REST API module', () => {
    test('auth token is required for dashboard', async ({ request }) => {
        const response = await request.get('/api/dashboard');
        expect(response.status()).toBe(401);
    });
    test('CRUD operations for items', async ({ request }) => {
        const createResp = await request.post('/api/items', { data: { id: 2, name: 'second item', value: 200 } });
        expect(createResp.status()).toBe(201);
        const listResp = await request.get('/api/items');
        const allItems = await listResp.json();
        expect(allItems).toEqual(expect.arrayContaining([{ id: 2, name: 'second item', value: 200 }]));
        const updateResp = await request.put('/api/items/2', { data: { value: 250 } });
        expect(await updateResp.json()).toMatchObject({ id: 2, value: 250 });
        const deleteResp = await request.delete('/api/items/2');
        expect(deleteResp.status()).toBe(204);
    });
    test('invalid payload returns 400 and schema validation error', async ({ request }) => {
        const response = await request.post('/api/items', { data: { id: 3, name: 'bad item', value: 'not-a-number' } });
        expect(response.status()).toBe(400);
    });
    test('rate limiting is enforced after multiple calls', async ({ request }) => {
        for (let i = 0; i < 6; i++) {
            const response = await request.get('/api/items');
            if (i < 5) {
                expect(response.status()).toBe(200);
            }
            else {
                expect(response.status()).toBe(429);
            }
        }
    });
});
