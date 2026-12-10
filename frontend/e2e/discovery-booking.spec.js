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

test('customer searches by cuisine and completes a guest booking', async ({ page }) => {
  await page.goto('/')
  await page.getByLabel('Search by name or cuisine').fill('Japanese')
  await expect(page.getByRole('heading', { name: 'Sakura Table' })).toBeVisible()
  await expect(page.getByRole('heading', { name: 'The Reserve' })).toHaveCount(0)

  await page.goto('/reserve/the-reserve')
  await page.locator('#restaurant').selectOption('the-reserve')
  await page.locator('#reservation-date').fill(restaurantDate(7))
  await page.locator('#party-size').fill('2')
  await page.getByRole('button', { name: 'Search' }).click()
  const availableSlots = page.locator('.slot-available')
  await expect(availableSlots.first()).toBeVisible()
  await availableSlots.first().click()
  await expect(page.getByRole('heading', { name: 'Booking summary' })).toBeVisible()
  await expect(page.getByText(/Table held|Table \d/)).toBeVisible()
  const holdScreenshot = path.resolve(process.cwd(), '../screenshots/requirements-reservation-hold-summary.png')
  fs.mkdirSync(path.dirname(holdScreenshot), { recursive: true })
  await page.screenshot({ path: holdScreenshot, fullPage: true })
  await page.getByLabel('Name').fill('E2E Guest')
  await page.getByLabel('Contact').fill('e2e-guest@example.test')
  await page.getByLabel('Special Requests').fill('Test evidence booking')
  await page.getByRole('button', { name: 'Confirm Reservation' }).click()
  await expect(page).toHaveURL(/\/confirmation\/\d+$/)
  await expect(page.getByRole('heading', { name: /Reservation/ })).toBeVisible()
  await expect(page.getByText('E2E Guest')).toBeVisible()

  const screenshotPath = path.resolve(process.cwd(), '../screenshots/requirements-booking-confirmation.png')
  fs.mkdirSync(path.dirname(screenshotPath), { recursive: true })
  await page.screenshot({ path: screenshotPath, fullPage: true })
})
