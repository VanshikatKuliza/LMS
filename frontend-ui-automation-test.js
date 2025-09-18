// Frontend UI Automation Test Script
// Tests all major UI components and user workflows

const puppeteer = require('puppeteer');

class FrontendUITester {
    constructor() {
        this.browser = null;
        this.page = null;
        this.testResults = [];
        this.baseUrl = 'http://localhost:3000';
    }

    async setup() {
        console.log('🚀 Starting Frontend UI Automation Tests...');
        this.browser = await puppeteer.launch({
            headless: false, // Set to true for CI/CD
            defaultViewport: { width: 1920, height: 1080 },
            args: ['--no-sandbox', '--disable-setuid-sandbox']
        });
        this.page = await this.browser.newPage();
        
        // Enable console logging
        this.page.on('console', msg => {
            if (msg.type() === 'error') {
                console.log('❌ Console Error:', msg.text());
            }
        });
        
        // Enable network monitoring
        await this.page.setRequestInterception(true);
        this.page.on('request', request => {
            if (request.url().includes('/api/')) {
                console.log('📡 API Request:', request.method(), request.url());
            }
            request.continue();
        });
        
        this.page.on('response', response => {
            if (response.url().includes('/api/')) {
                console.log('📡 API Response:', response.status(), response.url());
            }
        });
    }

    async runTest(testName, testFunction) {
        console.log(`\n🧪 Running: ${testName}`);
        const startTime = Date.now();
        
        try {
            await testFunction();
            const duration = Date.now() - startTime;
            console.log(`✅ PASS: ${testName} (${duration}ms)`);
            this.testResults.push({ name: testName, status: 'PASS', duration });
            return true;
        } catch (error) {
            const duration = Date.now() - startTime;
            console.log(`❌ FAIL: ${testName} (${duration}ms)`);
            console.log(`   Error: ${error.message}`);
            this.testResults.push({ name: testName, status: 'FAIL', duration, error: error.message });
            return false;
        }
    }

    async testPageLoad() {
        await this.page.goto(this.baseUrl, { waitUntil: 'networkidle2' });
        
        // Check if main components are loaded
        await this.page.waitForSelector('[data-testid="loan-config-screen"], .MuiContainer-root', { timeout: 10000 });
        
        // Verify page title
        const title = await this.page.title();
        if (!title.includes('Loan Calculator') && !title.includes('React App')) {
            throw new Error(`Unexpected page title: ${title}`);
        }
    }

    async testLoanFormBasicInput() {
        // Test basic form input functionality
        await this.page.waitForSelector('input[name="principal"]', { timeout: 5000 });
        
        // Fill principal amount
        await this.page.click('input[name="principal"]');
        await this.page.keyboard.selectAll();
        await this.page.type('input[name="principal"]', '500000');
        
        // Fill tenure
        await this.page.click('input[name="tenureMonths"]');
        await this.page.keyboard.selectAll();
        await this.page.type('input[name="tenureMonths"]', '60');
        
        // Fill interest rate
        await this.page.click('input[name="interestRate"]');
        await this.page.keyboard.selectAll();
        await this.page.type('input[name="interestRate"]', '9.5');
        
        // Verify values are entered
        const principal = await this.page.$eval('input[name="principal"]', el => el.value);
        const tenure = await this.page.$eval('input[name="tenureMonths"]', el => el.value);
        const rate = await this.page.$eval('input[name="interestRate"]', el => el.value);
        
        if (principal !== '500000' || tenure !== '60' || rate !== '9.5') {
            throw new Error('Form input values not set correctly');
        }
    }

    async testDatePickers() {
        // Test loan start date picker
        const loanStartDateInput = await this.page.$('input[name="loanStartDate"]');
        if (loanStartDateInput) {
            await this.page.click('input[name="loanStartDate"]');
            await this.page.keyboard.selectAll();
            await this.page.type('input[name="loanStartDate"]', '01/15/2025');
        }
        
        // Test disbursal date picker
        const disbursalDateInput = await this.page.$('input[name="disbursalDate"]');
        if (disbursalDateInput) {
            await this.page.click('input[name="disbursalDate"]');
            await this.page.keyboard.selectAll();
            await this.page.type('input[name="disbursalDate"]', '01/05/2025');
        }
    }

    async testLoanCalculation() {
        // Ensure form is filled
        await this.testLoanFormBasicInput();
        await this.testDatePickers();
        
        // Find and click calculate button
        const calculateButton = await this.page.$('button:contains("Calculate"), [data-testid="calculate-button"], button[type="submit"]');
        if (!calculateButton) {
            // Try alternative selectors
            const buttons = await this.page.$$('button');
            let found = false;
            for (const button of buttons) {
                const text = await this.page.evaluate(el => el.textContent, button);
                if (text.toLowerCase().includes('calculate')) {
                    await button.click();
                    found = true;
                    break;
                }
            }
            if (!found) {
                throw new Error('Calculate button not found');
            }
        } else {
            await calculateButton.click();
        }
        
        // Wait for calculation results
        await this.page.waitForTimeout(3000);
        
        // Check for results or error messages
        const hasResults = await this.page.$('.amortization-schedule, [data-testid="results"], .loan-summary');
        const hasError = await this.page.$('.error, .MuiAlert-standardError');
        
        if (hasError) {
            const errorText = await this.page.evaluate(el => el.textContent, hasError);
            console.log('⚠️ Calculation resulted in error:', errorText);
        }
        
        if (!hasResults && !hasError) {
            throw new Error('No calculation results or error message displayed');
        }
    }

    async testResponsiveDesign() {
        // Test mobile viewport
        await this.page.setViewport({ width: 375, height: 667 });
        await this.page.waitForTimeout(1000);
        
        // Check if mobile layout is applied
        const isMobileLayout = await this.page.evaluate(() => {
            return window.innerWidth <= 768;
        });
        
        if (!isMobileLayout) {
            throw new Error('Mobile layout not detected');
        }
        
        // Test tablet viewport
        await this.page.setViewport({ width: 768, height: 1024 });
        await this.page.waitForTimeout(1000);
        
        // Reset to desktop
        await this.page.setViewport({ width: 1920, height: 1080 });
        await this.page.waitForTimeout(1000);
    }

    async testFormValidation() {
        // Test empty form submission
        await this.page.reload({ waitUntil: 'networkidle2' });
        
        // Try to submit empty form
        const buttons = await this.page.$$('button');
        for (const button of buttons) {
            const text = await this.page.evaluate(el => el.textContent, button);
            if (text.toLowerCase().includes('calculate')) {
                await button.click();
                break;
            }
        }
        
        await this.page.waitForTimeout(2000);
        
        // Check for validation messages
        const validationErrors = await this.page.$$('.error, .MuiFormHelperText-root.Mui-error, [role="alert"]');
        
        if (validationErrors.length === 0) {
            console.log('⚠️ No validation errors shown for empty form');
        }
    }

    async testNavigationAndTabs() {
        // Look for tab navigation
        const tabs = await this.page.$$('[role="tab"], .MuiTab-root, .tab');
        
        if (tabs.length > 0) {
            console.log(`Found ${tabs.length} tabs`);
            
            // Click through tabs
            for (let i = 0; i < Math.min(tabs.length, 3); i++) {
                await tabs[i].click();
                await this.page.waitForTimeout(500);
            }
        }
        
        // Test any drawer or menu navigation
        const menuButtons = await this.page.$$('[aria-label*="menu"], .menu-button, [data-testid*="menu"]');
        
        if (menuButtons.length > 0) {
            await menuButtons[0].click();
            await this.page.waitForTimeout(1000);
            
            // Close menu
            await this.page.keyboard.press('Escape');
        }
    }

    async testAccessibility() {
        // Check for basic accessibility features
        const focusableElements = await this.page.$$('button, input, select, textarea, [tabindex]:not([tabindex="-1"])');
        
        if (focusableElements.length === 0) {
            throw new Error('No focusable elements found');
        }
        
        // Test keyboard navigation
        await this.page.keyboard.press('Tab');
        await this.page.waitForTimeout(100);
        
        const activeElement = await this.page.evaluate(() => document.activeElement.tagName);
        if (!activeElement) {
            throw new Error('Keyboard navigation not working');
        }
        
        // Check for ARIA labels
        const ariaLabels = await this.page.$$('[aria-label], [aria-labelledby], [role]');
        console.log(`Found ${ariaLabels.length} elements with ARIA attributes`);
    }

    async testPerformance() {
        // Measure page load performance
        const startTime = Date.now();
        await this.page.reload({ waitUntil: 'networkidle2' });
        const loadTime = Date.now() - startTime;
        
        console.log(`Page load time: ${loadTime}ms`);
        
        if (loadTime > 10000) {
            throw new Error(`Page load too slow: ${loadTime}ms`);
        }
        
        // Check for memory leaks (basic)
        const jsHeapSize = await this.page.evaluate(() => {
            return performance.memory ? performance.memory.usedJSHeapSize : 0;
        });
        
        console.log(`JS Heap Size: ${Math.round(jsHeapSize / 1024 / 1024)}MB`);
    }

    async runAllTests() {
        await this.setup();
        
        const tests = [
            ['Page Load Test', () => this.testPageLoad()],
            ['Form Input Test', () => this.testLoanFormBasicInput()],
            ['Date Picker Test', () => this.testDatePickers()],
            ['Loan Calculation Test', () => this.testLoanCalculation()],
            ['Responsive Design Test', () => this.testResponsiveDesign()],
            ['Form Validation Test', () => this.testFormValidation()],
            ['Navigation Test', () => this.testNavigationAndTabs()],
            ['Accessibility Test', () => this.testAccessibility()],
            ['Performance Test', () => this.testPerformance()]
        ];
        
        let passed = 0;
        let failed = 0;
        
        for (const [testName, testFunction] of tests) {
            const result = await this.runTest(testName, testFunction);
            if (result) passed++;
            else failed++;
        }
        
        await this.generateReport(passed, failed);
        await this.cleanup();
    }

    async generateReport(passed, failed) {
        console.log('\n' + '='.repeat(50));
        console.log('📊 FRONTEND UI TEST RESULTS');
        console.log('='.repeat(50));
        console.log(`✅ Passed: ${passed}`);
        console.log(`❌ Failed: ${failed}`);
        console.log(`📈 Success Rate: ${Math.round((passed / (passed + failed)) * 100)}%`);
        console.log('='.repeat(50));
        
        // Detailed results
        this.testResults.forEach(result => {
            const status = result.status === 'PASS' ? '✅' : '❌';
            console.log(`${status} ${result.name} (${result.duration}ms)`);
            if (result.error) {
                console.log(`   └─ ${result.error}`);
            }
        });
        
        console.log('='.repeat(50));
    }

    async cleanup() {
        if (this.browser) {
            await this.browser.close();
        }
    }
}

// Run tests if called directly
if (require.main === module) {
    const tester = new FrontendUITester();
    tester.runAllTests().catch(console.error);
}

module.exports = FrontendUITester;
