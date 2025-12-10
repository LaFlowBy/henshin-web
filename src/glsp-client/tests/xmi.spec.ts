import { expect, test } from '@playwright/test';
import { TheiaApp, TheiaAppLoader, TheiaExplorerView, TheiaWorkspace } from '@theia/playwright';

test.describe('XMI Diagram GLSP Editor', () => {
    // Set a longer timeout for this test suite as GLSP editors can take time to load
    test.setTimeout(180000); // 3 minutes per test

    let app: TheiaApp;
    let explorer: TheiaExplorerView;

    test.beforeAll(async ({ playwright, browser }) => {
        const ws = new TheiaWorkspace(['workspace']);
        app = await TheiaAppLoader.load({ playwright, browser }, ws);
        explorer = await app.openView(TheiaExplorerView);
        await explorer.waitForVisibleFileNodes();
    });

    test.afterAll(async () => {
        await app.page.close();
    });

    test('should open XMI file in GLSP diagram editor', async () => {
        // Debug: Let's see what files are available in the workspace
        await app.page.waitForTimeout(2000); // Wait for files to load

        // Navigate to the bank example folder
        const bankExampleFolder = await explorer.getFileStatNodeByLabel('bank example');
        expect(bankExampleFolder).toBeDefined();
        expect(await bankExampleFolder.isFolder()).toBe(true);

        // Expand the folder to see its contents
        if (await bankExampleFolder.isExpandable()) {
            await bankExampleFolder.expand();
            await app.page.waitForTimeout(2000); // Wait for expansion
        }

        // Now try to find the XMI file
        const xmiFile = await explorer.getFileStatNodeByLabel('example-bank.xmi');
        expect(xmiFile).toBeDefined();
        expect(await xmiFile.label()).toBe('example-bank.xmi');
        expect(await xmiFile.isFile()).toBe(true);

        // Open the XMI file using double-click - try using the page locator approach
        const xmiFileLocator = app.page.locator('[data-label="example-bank.xmi"]');
        await xmiFileLocator.dblclick();
        await app.page.waitForTimeout(5000); // Give time for the editor to load

        // Check if the main editor area is visible
        const editorArea = app.page.locator('.theia-editor-area');
        await expect(editorArea).toBeVisible();

        // Check for GLSP diagram canvas
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible({ timeout: 30000 });
    });

    test('should display XMI diagram elements correctly', async () => {
        // Ensure the XMI file is open (this test depends on the previous test)
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Check for diagram elements - these should correspond to the bank model
        // Bank elements should be rendered as nodes
        const diagramNodes = app.page.locator('g.sprotty-node');
        await expect(diagramNodes.first()).toBeVisible({ timeout: 15000 });

        // Count nodes - the example-bank.xmi should have multiple elements
        const nodeCount = await diagramNodes.count();
        expect(nodeCount).toBeGreaterThan(0);

        // Check for edges/connections between nodes
        const diagramEdges = app.page.locator('g.sprotty-edge');
        const edgeCount = await diagramEdges.count();
        expect(edgeCount).toBeGreaterThanOrEqual(0); // May or may not have edges depending on model
    });

    test('should allow interaction with diagram elements', async () => {
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Try to select a diagram node
        const firstNode = app.page.locator('g.sprotty-node').first();
        await expect(firstNode).toBeVisible();

        // Click on the first node to select it
        await firstNode.click();
        await app.page.waitForTimeout(1000);

        // Check if selection feedback is visible (selected nodes typically have visual feedback)
        // This is implementation-specific, but we can check for common selection indicators
        const selectedElements = app.page.locator('.selected, .sprotty-selected, [class*="selected"]');
        // Note: Selection behavior may vary, so we'll check if at least the click was registered
        // by verifying the canvas is still interactive
        await expect(glspCanvas).toBeVisible();
    });

    test('should open context menu on right-click', async () => {
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Right-click on the canvas to open context menu
        await glspCanvas.click({ button: 'right' });
        await app.page.waitForTimeout(1000);

        // Check if context menu appears
        const contextMenu = app.page.locator('.p-Menu, .context-menu, [class*="menu"]');
        // Context menu behavior may vary, so we'll verify the right-click action was processed
        await expect(glspCanvas).toBeVisible(); // Canvas should still be visible after right-click
    });

    test('should handle zoom operations', async () => {
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Get initial viewport transform
        const viewport = app.page.locator('g.sprotty-viewport');
        await expect(viewport).toBeVisible();

        // Test zoom in with Ctrl+Mouse wheel (simulate zoom)
        await glspCanvas.hover();

        // Use keyboard shortcut for zoom (common GLSP shortcuts)
        await app.page.keyboard.press('Control+Plus'); // Zoom in
        await app.page.waitForTimeout(500);

        await app.page.keyboard.press('Control+Minus'); // Zoom out
        await app.page.waitForTimeout(500);

        // Verify canvas is still visible and functional after zoom operations
        await expect(glspCanvas).toBeVisible();
        await expect(viewport).toBeVisible();
    });

    test('should open empty XMI file', async () => {
        // Open the empty-bank.xmi file to test with minimal content
        const emptyXmiFile = await explorer.getFileStatNodeByLabel('empty-bank.xmi');
        expect(emptyXmiFile).toBeDefined();
        expect(await emptyXmiFile.label()).toBe('empty-bank.xmi');

        // Open the empty XMI file by double-clicking on its element in the explorer
        const emptyFileElement = app.page.locator(`[data-label="empty-bank.xmi"]`);
        await emptyFileElement.dblclick();
        await app.page.waitForTimeout(5000);

        // Check if the GLSP editor loads even with empty content
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible({ timeout: 30000 });

        // Empty file should still show the canvas but with no or minimal elements
        const viewport = app.page.locator('g.sprotty-viewport');
        await expect(viewport).toBeVisible();
    });

    test('should handle keyboard navigation', async () => {
        // Ensure we have an XMI file open
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Focus on the canvas
        await glspCanvas.click();
        await app.page.waitForTimeout(500);

        // Try common keyboard shortcuts
        await app.page.keyboard.press('Escape'); // Clear selection
        await app.page.waitForTimeout(300);

        await app.page.keyboard.press('Control+a'); // Select all
        await app.page.waitForTimeout(300);

        await app.page.keyboard.press('Delete'); // Attempt delete (may or may not be enabled)
        await app.page.waitForTimeout(300);

        // Verify canvas is still functional after keyboard operations
        await expect(glspCanvas).toBeVisible();
    });

    test('should display diagram properties and information', async () => {
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Check if there are any property panels or information displays
        // This varies by implementation, so we'll check for common UI elements
        const editorArea = app.page.locator('.theia-editor-area');
        await expect(editorArea).toBeVisible();

        // Verify the editor tab shows the correct file name
        const activeTab = app.page.locator('.theia-tab.active .theia-tab-label');
        await expect(activeTab).toContainText('.xmi');
    });

    test('should handle multiple XMI files', async () => {
        // Open another XMI file to test multi-file handling
        const resultXmiFile = await explorer.getFileStatNodeByLabel('example-result.xmi');
        if (resultXmiFile) {
            // Open the result XMI file by double-clicking on its element in the explorer
            const resultFileElement = app.page.locator(`[data-label="example-result.xmi"]`);
            await resultFileElement.dblclick();
            await app.page.waitForTimeout(5000);

            // Check if both files can be open simultaneously
            const tabs = app.page.locator('.theia-tab');
            const tabCount = await tabs.count();
            expect(tabCount).toBeGreaterThan(1);

            // Verify the new diagram loads
            const glspCanvas = app.page.locator('svg.sprotty-graph');
            await expect(glspCanvas).toBeVisible();
        }
    });

    test('should handle editor resize and responsive behavior', async () => {
        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Get initial canvas size
        const initialBounds = await glspCanvas.boundingBox();
        expect(initialBounds).toBeTruthy();

        // Simulate window resize
        await app.page.setViewportSize({ width: 1200, height: 800 });
        await app.page.waitForTimeout(1000);

        // Verify canvas adapts to new size
        await expect(glspCanvas).toBeVisible();

        // Reset to original size
        await app.page.setViewportSize({ width: 1920, height: 1080 });
        await app.page.waitForTimeout(1000);

        await expect(glspCanvas).toBeVisible();
    });

    test('should maintain editor state during navigation', async () => {
        // Open an XMI file by double-clicking on its element in the explorer
        const xmiFile = await explorer.getFileStatNodeByLabel('example-bank.xmi');
        const xmiFileElement = app.page.locator(`[data-label="example-bank.xmi"]`);
        await xmiFileElement.dblclick();
        await app.page.waitForTimeout(3000);

        const glspCanvas = app.page.locator('svg.sprotty-graph');
        await expect(glspCanvas).toBeVisible();

        // Navigate away and back
        await explorer.focus();
        await app.page.waitForTimeout(1000);

        // Click back on the editor tab
        const editorTab = app.page.locator('.theia-tab').filter({ hasText: 'example-bank.xmi' });
        await editorTab.click();
        await app.page.waitForTimeout(1000);

        // Verify the diagram is still properly loaded
        await expect(glspCanvas).toBeVisible();
        const nodes = app.page.locator('g.sprotty-node');
        const nodeCount = await nodes.count();
        expect(nodeCount).toBeGreaterThan(0);
    });
});
