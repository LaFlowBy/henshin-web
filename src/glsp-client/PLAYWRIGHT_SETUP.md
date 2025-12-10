# Playwright Testing Setup

This project has been migrated from Cypress to Playwright for end-to-end testing, with special support for Theia applications using `@theia/playwright`.

## Setup

1. Install dependencies:
```bash
yarn install
```

2. Install Playwright browsers:
```bash
yarn playwright:install
```

## Running Tests

### Command Line
- Run all tests: `yarn test:e2e`
- Run tests with UI mode: `yarn test:e2e:ui`
- Run tests in headed mode (see browser): `yarn playwright:test:headed`

### Available Scripts
- `yarn playwright:install` - Install Playwright browsers
- `yarn playwright:test` - Run all tests
- `yarn playwright:test:ui` - Run tests with Playwright UI
- `yarn playwright:test:headed` - Run tests in headed mode
- `yarn test:e2e` - Alias for running all tests
- `yarn test:e2e:ui` - Alias for UI mode

## Test Structure

Tests are located in the `tests/` directory:
- `app.spec.ts` - Basic application loading and UI tests
- `glsp-editor.spec.ts` - GLSP diagram editor specific tests

## Theia Integration

This setup uses `@theia/playwright` which provides:
- `TheiaApp` class for easier Theia application testing
- Built-in helpers for common Theia operations
- Better handling of Theia's async loading behavior

### Example Usage

```typescript
import { test, expect } from '@playwright/test';
import { TheiaApp } from '@theia/playwright';

test('should load Theia app', async ({ page }) => {
    const app = await TheiaApp.load(page);
    await page.goto('/');
    await app.waitForShell();
    
    // Your test code here
});
```

## Configuration

The Playwright configuration is in `playwright.config.ts`:
- Tests run against Chromium, Firefox, and WebKit
- Base URL: `http://localhost:3000`
- Automatic test server startup
- Screenshots and videos on failure
- HTML reporter

## Migration from Cypress

Key changes from the Cypress setup:
- Replaced `cy.` commands with `page.` and `expect()` calls
- Updated selectors and assertions to Playwright syntax
- Added Theia-specific helpers via `@theia/playwright`
- Improved async handling and waiting strategies

## Customization

To customize tests for your specific GLSP implementation:
1. Update the `createGLSPElement` helper function in `glsp-editor.spec.ts`
2. Adjust selectors based on your diagram structure
3. Add more test scenarios as needed

## Debugging

- Use `yarn playwright:test:ui` to run tests interactively
- Use `yarn playwright:test:headed` to see tests run in real browsers
- Check the HTML report generated after test runs
- Use `await page.pause()` in tests to debug interactively
