import { test, expect } from '@playwright/test'
import fs from 'node:fs'
import path from 'node:path'

test('failed login shows feedback and captures the failure state', async ({ page }) => {
  await page.goto('/login')
  await page.getByLabel('Email Address').fill('not-a-user@example.test')
  await page.getByLabel('Password').fill('incorrect-password')
  await page.getByRole('button', { name: 'Sign In' }).click()
  const errorMessage = page.getByRole('alert')
  await expect(errorMessage).toContainText('Invalid email or password')

  const screenshotPath = path.resolve(process.cwd(), '../screenshots/failed-login-core-mvp.png')
  fs.mkdirSync(path.dirname(screenshotPath), { recursive: true })
  await page.screenshot({ path: screenshotPath, fullPage: true })
})
