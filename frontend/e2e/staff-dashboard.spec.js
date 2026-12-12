import { test, expect } from '@playwright/test'

async function signIn(page, email, password) {
  await page.goto('/login')
  await page.getByLabel('Email Address').fill(email)
  await page.getByLabel('Password').fill(password)
  await page.getByRole('button', { name: 'Sign In' }).click()
}

test('host and manager accounts get role-specific staff dashboards', async ({ page }) => {
  await signIn(page, 'e2e-admin@thereserve.test', 'E2E-admin-password-2026!')
  await expect(page).toHaveURL(/\/admin$/)
  await page.getByRole('button', { name: 'Staff' }).click()

  await page.getByLabel('Name', { exact: true }).fill('E2E Dashboard Host')
  await page.getByLabel('Email', { exact: true }).fill('dashboard-host@example.test')
  await page.getByLabel('Temporary password').fill('dashboard-host-pass')
  await page.getByLabel('Role').selectOption('host')
  await page.getByRole('button', { name: 'Create staff account' }).click()
  await expect(page.getByRole('cell', { name: 'dashboard-host@example.test' })).toBeVisible()

  await page.getByLabel('Name', { exact: true }).fill('E2E Dashboard Manager')
  await page.getByLabel('Email', { exact: true }).fill('dashboard-manager@example.test')
  await page.getByLabel('Temporary password').fill('dashboard-manager-pass')
  await page.getByLabel('Role').selectOption('manager')
  await page.getByLabel('Assigned restaurant').selectOption('ember-oak')
  await page.getByRole('button', { name: 'Create staff account' }).click()
  await expect(page.getByRole('cell', { name: 'dashboard-manager@example.test' })).toBeVisible()

  await page.getByRole('button', { name: 'Logout' }).click()
  await signIn(page, 'dashboard-host@example.test', 'dashboard-host-pass')
  await expect(page).toHaveURL(/\/staff$/)
  await expect(page.getByRole('heading', { name: 'Host Dashboard' })).toBeVisible()
  await expect(page.getByRole('heading', { name: 'Record a phone booking' })).toBeVisible()
  await expect(page.getByRole('button', { name: 'Table operations' })).toHaveCount(0)
  await expect(page.getByRole('button', { name: 'Reports' })).toHaveCount(0)

  await page.getByRole('button', { name: 'Logout' }).click()
  await signIn(page, 'dashboard-manager@example.test', 'dashboard-manager-pass')
  await expect(page).toHaveURL(/\/staff$/)
  await expect(page.getByRole('heading', { name: 'Manager Dashboard' })).toBeVisible()
  await expect(page.getByRole('heading', { name: /Ember & Oak/ })).toBeVisible()
  await expect(page.getByRole('heading', { name: 'Record a walk-in booking' })).toBeVisible()
  await page.getByRole('button', { name: 'Table operations' }).click()
  await expect(page.getByRole('heading', { name: 'Live table operations' })).toBeVisible()
  await page.getByRole('button', { name: 'Reports' }).click()
  await page.getByRole('button', { name: 'Run report' }).click()
  await expect(page.getByText(/through/)).toBeVisible()
})
