import { defineConfig } from '@playwright/test'
import path from 'node:path'

const backendDirectory = path.resolve(process.cwd(), '../backend')

export default defineConfig({
  testDir: './e2e',
  fullyParallel: false,
  workers: 1,
  timeout: 45_000,
  expect: { timeout: 8_000 },
  reporter: [['list'], ['html', { outputFolder: 'playwright-report', open: 'never' }]],
  outputDir: 'test-results',
  use: {
    baseURL: 'http://127.0.0.1:5174',
    browserName: 'chromium',
    headless: true,
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },
  webServer: [
    {
      command: 'mvn "-Dspring-boot.run.useTestClasspath=true" "-Dspring-boot.run.arguments=--server.port=8081 --spring.datasource.url=jdbc:h2:mem:restaurant-e2e;MODE=PostgreSQL;DB_CLOSE_DELAY=-1 --spring.datasource.driver-class-name=org.h2.Driver --spring.datasource.username=sa --spring.datasource.password= --spring.jpa.hibernate.ddl-auto=create-drop --spring.sql.init.mode=always --spring.jpa.properties.hibernate.default_schema=restaurant_app --app.admin.email=e2e-admin@thereserve.test --app.admin.password=E2E-admin-password-2026!" spring-boot:run',
      cwd: backendDirectory,
      url: 'http://127.0.0.1:8081/api/data',
      timeout: 120_000,
      reuseExistingServer: false,
    },
    {
      command: 'npm run dev -- --host 127.0.0.1 --port 5174 --bypass-lock',
      cwd: process.cwd(),
      url: 'http://127.0.0.1:5174',
      timeout: 120_000,
      reuseExistingServer: false,
      env: { ...process.env, VITE_API_PROXY_TARGET: 'http://127.0.0.1:8081' },
    },
  ],
})
