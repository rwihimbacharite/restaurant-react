import { test, expect } from '@playwright/test'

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

test('availability shows full slots without offering waitlist actions', async ({ page }) => {
  const date = restaurantDate(14)
  const csrfResponse = await page.request.get('/api/auth/csrf')
  const { token } = await csrfResponse.json()
  const initialDataResponse = await page.request.get('/api/data')
  const initialData = await initialDataResponse.json()
  const reservableTableCount = initialData.tables.filter(table =>
    table.restaurantId === 'the-reserve' && table.capacity >= 3,
  ).length

  for (let index = 0; index < reservableTableCount; index += 1) {
    const response = await page.request.post('/api/reservations', {
      headers: { 'X-XSRF-TOKEN': token },
      data: {
        name: `Availability blocker ${index}`,
        contact: `availability-blocker-${index}@example.test`,
        partySize: 3,
        date,
        time: '12:00',
        restaurantId: 'the-reserve',
      },
    })
    expect(response.status()).toBe(201)
  }

  await page.goto('/reserve/the-reserve')
  await page.locator('#restaurant').selectOption('the-reserve')
  await page.locator('#reservation-date').fill(date)
  await page.locator('#party-size').fill('3')
  await page.getByRole('button', { name: 'Search' }).click()

  const fullSlot = page.locator('.slot-option').filter({ hasText: '12:00' })
  await expect(fullSlot.getByText('Unavailable')).toBeVisible()
  await expect(page.getByRole('button', { name: /Join waitlist/i })).toHaveCount(0)

  await page.locator('#party-size').fill('20')
  await page.getByRole('button', { name: 'Search' }).click()
  const impossiblePartySlot = page.locator('.slot-option').filter({ hasText: '12:00' })
  await expect(impossiblePartySlot.getByText('Unavailable')).toBeVisible()
  await expect(page.getByRole('button', { name: /Join waitlist/i })).toHaveCount(0)

  await page.locator('#party-size').fill('3')
  await page.getByRole('button', { name: 'Search' }).click()
  const availableSlot = page.locator('.slot-option').filter({ hasText: '14:00' })
  await expect(availableSlot.getByRole('button', { name: '14:00 Available' })).toBeVisible()
})
