import { test, expect } from '@playwright/test'
import fs from 'node:fs'
import path from 'node:path'

test('admin session protects the dashboard and permits table management', async ({ page }) => {
  await page.goto('/admin')
  await expect(page).toHaveURL(/\/login$/)
  await page.getByLabel('Email Address').fill('e2e-admin@thereserve.test')
  await page.getByLabel('Password').fill('E2E-admin-password-2026!')
  await page.getByRole('button', { name: 'Sign In' }).click()
  await expect(page).toHaveURL(/\/admin$/)
  await expect(page.getByRole('heading', { name: 'Admin Dashboard' })).toBeVisible()
  await page.getByRole('button', { name: 'Tables' }).click()
  await page.getByLabel('Name').fill('E2E Table')
  await page.getByLabel('Capacity').fill('4')
  await page.getByRole('button', { name: 'Add', exact: true }).click()
  await expect(page.getByRole('cell', { name: 'E2E Table' })).toBeVisible()

  await page.getByRole('button', { name: 'Staff' }).click()
  await page.getByLabel('Name', { exact: true }).fill('E2E Host')
  await page.getByLabel('Email', { exact: true }).fill('e2e-host@example.test')
  await page.getByLabel('Phone').fill('+250780000004')
  await page.getByLabel('Temporary password').fill('secure-pass-123')
  await page.getByLabel('Role').selectOption('host')
  await page.getByRole('button', { name: 'Create staff account' }).click()
  await expect(page.getByRole('cell', { name: 'e2e-host@example.test' })).toBeVisible()

  const screenshotPath = path.resolve(process.cwd(), '../screenshots/requirements-admin-staff.png')
  fs.mkdirSync(path.dirname(screenshotPath), { recursive: true })
  await page.screenshot({ path: screenshotPath, fullPage: true })

  await page.getByRole('button', { name: 'Reports' }).click()
  await page.getByRole('button', { name: 'Run report' }).click()
  await expect(page.getByText(/through/)).toBeVisible()
  const reportScreenshot = path.resolve(process.cwd(), '../screenshots/requirements-reservation-report.png')
  await page.screenshot({ path: reportScreenshot, fullPage: true })
})
