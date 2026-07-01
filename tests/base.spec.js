import { test as base, expect } from '@playwright/test';
import { explainFailure } from '../src/llm.js';
export const test = base.extend({});
base.afterEach(async ({ page }, testInfo) => {
    if (testInfo.status !== 'passed') {
        const failureDetails = [];
        if (testInfo.error) {
            failureDetails.push(`Error: ${testInfo.error.message}`);
        }
        if (page) {
            const url = page.url();
            const html = await page.content();
            failureDetails.push(`Page URL: ${url}\nHTML snapshot length=${html.length}`);
        }
        const context = failureDetails.join('\n\n');
        const explanation = await explainFailure(context);
        testInfo.attach('llm-explanation', { body: explanation, contentType: 'text/plain' });
        console.log('LLM Failure Explanation:\n', explanation);
    }
});
export const expectWithContext = expect;
