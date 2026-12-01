import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'

// Mock the shared fetch wrapper so we can assert the exact request shape
// without a network or auth token.
vi.mock('./client', () => ({
  apiRequest: vi.fn(),
  apiRequestWithFile: vi.fn(),
}))

import { apiRequest } from './client'
import { syncBrowserTimezone } from './user'

const mockedRequest = vi.mocked(apiRequest)

// Force Intl to report a specific zone for the duration of a test.
function stubBrowserZone(timeZone: string | undefined) {
  vi.spyOn(Intl.DateTimeFormat.prototype, 'resolvedOptions').mockReturnValue({
    timeZone,
  } as Intl.ResolvedDateTimeFormatOptions)
}

describe('syncBrowserTimezone', () => {
  beforeEach(() => {
    mockedRequest.mockReset()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('PUTs the browser IANA zone to /profile/timezone', async () => {
    stubBrowserZone('America/Los_Angeles')
    mockedRequest.mockResolvedValue(undefined)

    await syncBrowserTimezone()

    expect(mockedRequest).toHaveBeenCalledWith('/profile/timezone', {
      method: 'PUT',
      body: JSON.stringify({ timezone: 'America/Los_Angeles' }),
    })
  })

  it('skips the request when the browser exposes no zone', async () => {
    stubBrowserZone(undefined)

    await syncBrowserTimezone()

    expect(mockedRequest).not.toHaveBeenCalled()
  })

  it('never throws when the request fails (best-effort background sync)', async () => {
    stubBrowserZone('Asia/Shanghai')
    mockedRequest.mockRejectedValue(new Error('network down'))

    await expect(syncBrowserTimezone()).resolves.toBeUndefined()
  })
})
