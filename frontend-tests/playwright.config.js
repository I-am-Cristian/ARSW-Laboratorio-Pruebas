const { defineConfig } = require('@playwright/test');
module.exports = defineConfig({
  testDir: './tests', timeout: 30000, use: { baseURL: 'http://127.0.0.1:8080', trace: 'on-first-retry' },
  webServer: { command: 'mvn spring-boot:run -f ../pom.xml', url: 'http://127.0.0.1:8080', reuseExistingServer: true, timeout: 120000 }
});
