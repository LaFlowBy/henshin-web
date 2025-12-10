import { expect, test } from '@playwright/test';
import { TheiaApp, TheiaExplorerView, TheiaWorkspace, TheiaAppLoader, TheiaPreferenceView, PreferenceIds } from '@theia/playwright';
import * as path from 'path';

test.describe('Theia Explorer View', () => {
    // Set a longer timeout for this test suite
    test.setTimeout(120000); // 2 minutes per test

    let app: TheiaApp;
    let explorer: TheiaExplorerView;

    test.beforeAll(async ({ playwright, browser }) => {
        const ws = new TheiaWorkspace(['workspace']);
        app = await TheiaAppLoader.load({ playwright, browser }, ws);

        if (app.isElectron) {
            // set trash preference to off
            const preferenceView = await app.openPreferences(TheiaPreferenceView);
            await preferenceView.setBooleanPreferenceById(PreferenceIds.Files.EnableTrash, false);
            await preferenceView.close();
        }

        explorer = await app.openView(TheiaExplorerView);
        await explorer.waitForVisibleFileNodes();
    });

    test.afterAll(async () => {
        await app.page.close();
    });

    test('should be visible and active after being opened', async () => {
        expect(await explorer.isTabVisible()).toBe(true);
        expect(await explorer.isDisplayed()).toBe(true);
        expect(await explorer.isActive()).toBe(true);
    });

    test("should be opened at the left and have the title 'Explorer'", async () => {
        expect(await explorer.isInSidePanel()).toBe(true);
        expect(await explorer.side()).toBe('left');
        expect(await explorer.title()).toBe('Explorer');
    });

    test('should be possible to close and reopen it', async () => {
        await explorer.close();
        expect(await explorer.isTabVisible()).toBe(false);

        explorer = await app.openView(TheiaExplorerView);
        expect(await explorer.isTabVisible()).toBe(true);
        expect(await explorer.isDisplayed()).toBe(true);
        expect(await explorer.isActive()).toBe(true);
    });

    test('should provide file stat node by single path fragment "sample.txt"', async () => {
        const file = await explorer.getFileStatNodeByLabel('bank.ecore');
        expect(await file.label()).toBe('bank.ecore');
        expect(await file.isFolder()).toBe(false);
        expect(await file.isFile()).toBe(true);
    });
});
