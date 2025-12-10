import { test, expect } from '@playwright/test';
import { TheiaApp, TheiaAppLoader } from '@theia/playwright';

test.describe('Theia Application', () => {
    // Set a longer timeout for this test suite
    test.setTimeout(120000); // 2 minutes per test

    let app: TheiaApp;

    test.afterAll(async () => {
        await app.page.close();
    });

    test('should load and should show main content panel', async ({ playwright, browser }) => {
        app = await TheiaAppLoader.load({ playwright, browser });
        expect(await app.isMainContentPanelVisible()).toBe(true);
    });
});
