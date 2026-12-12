import { test, expect } from '@playwright/test'
import fs from 'node:fs'
import path from 'node:path'

function restaurantDate(daysAhead) {
  const date = new Date(Date.now() + daysAhead * 24 * 60 * 60 * 1000)
  const parts = new Intl.DateTimeFormat('en-GB', {
    timeZone: 'Africa/Kigali',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).formatToParts(date)
  const part = type => parts.find(item => item.type === type)?.value
  return `${part('year')}-${part('month')}-${part('day')}`
}

test('customer updates profile, favorites, and verifies reservation history', async ({ page }) => {
  const email = `customer-${Date.now()}@example.test`
  await page.goto('/register')
  await page.getByLabel('Full Name').fill('E2E Account')
  await page.getByLabel('Phone (optional)').fill('+250780000003')
  await page.getByLabel('Email Address').fill(email)
  await page.getByLabel('Password', { exact: true }).fill('secure-pass-123')
  await page.getByLabel('Confirm Password').fill('secure-pass-123')
  await page.getByRole('button', { name: 'Create Account' }).click()
  await expect(page).toHaveURL(/\/reserve$/)

  await page.goto('/account')
  await page.getByLabel('Dietary preferences').fill('Vegetarian')
  await page.getByLabel('Allergies').fill('Peanuts')
  await page.getByRole('button', { name: 'Save Profile' }).click()
  await expect(page.getByRole('status')).toContainText('Profile saved')

  await page.getByLabel('Sakura Table').check()
  await page.getByRole('button', { name: 'Save Favorites' }).click()
  await expect(page.getByRole('status')).toContainText('Favorite restaurants saved')

  await page.goto('/reserve/the-reserve')
  await page.locator('#reservation-date').fill(restaurantDate(8))
  await page.locator('#party-size').fill('2')
  await page.getByRole('button', { name: 'Search' }).click()
  const availableSlots = page.locator('.slot-available')
  await expect(availableSlots.first()).toBeVisible()
  await availableSlots.first().click()
  await page.getByLabel('Name').fill('E2E Account')
  await page.getByLabel('Contact').fill(email)
  await page.getByRole('button', { name: 'Confirm Reservation' }).click()
  await expect(page).toHaveURL(/\/confirmation\/\d+$/)

  await page.goto('/account')
  await expect(page.getByText('Reservation history')).toBeVisible()
  await expect(page.getByRole('cell', { name: 'The Reserve' })).toBeVisible()
  await expect(page.getByRole('cell', { name: 'pending' })).toBeVisible()
  await expect(page.getByLabel('Sakura Table')).toBeChecked()
  await expect(page.getByLabel('Dietary preferences')).toHaveValue('Vegetarian')

  const screenshotPath = path.resolve(process.cwd(), '../screenshots/account-history-core-mvp.png')
  fs.mkdirSync(path.dirname(screenshotPath), { recursive: true })
  await page.screenshot({ path: screenshotPath, fullPage: true })

  await page.getByRole('button', { name: 'Logout' }).click()
  await page.goto('/login')
  await page.getByLabel('Email Address').fill(email)
  await page.getByLabel('Password').fill('secure-pass-123')
  await page.getByRole('button', { name: 'Sign In' }).click()
  await expect(page).toHaveURL('/')
})
