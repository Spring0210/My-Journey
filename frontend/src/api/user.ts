// ─────────────────────────────────────────────────────────
// User / Profile API — typed wrappers for /api/profile and
// /api/change-password endpoints.
// ─────────────────────────────────────────────────────────

import { apiRequest, apiRequestWithFile } from './client'
import type { ProfileResponse } from '@/types/api'

// PUT /api/profile/{userId} — update username and/or avatar.
// Both fields are optional; pass null to skip.
export function updateProfile(
  userId: number,
  username: string | null,
  avatarFile: File | null,
): Promise<ProfileResponse> {
  const fd = new FormData()
  if (username !== null) fd.append('username', username)
  if (avatarFile)        fd.append('avatar',   avatarFile)
  return apiRequestWithFile(`/profile/${userId}`, fd, 'PUT')
}

// POST /api/change-password/send-code — email a 6-digit code to the user
export function sendChangePasswordCode(): Promise<void> {
  return apiRequest('/change-password/send-code', { method: 'POST' })
}

// PUT /api/change-password — verify code and set new password
export function changePassword(code: string, newPassword: string): Promise<void> {
  return apiRequest('/change-password', {
    method: 'PUT',
    body: JSON.stringify({ code, newPassword }),
  })
}

// PUT /api/profile/timezone — store the browser's IANA zone (e.g.
// "America/Los_Angeles") so the server computes "today" in the user's own
// calendar for journal entries created via MCP or the in-app agent.
export function updateTimezone(timezone: string): Promise<void> {
  return apiRequest('/profile/timezone', {
    method: 'PUT',
    body: JSON.stringify({ timezone }),
  })
}

// Best-effort background sync, called once per app load. Deliberately not
// cached in localStorage: if the user travels or logs in from a device in
// another zone, the server should pick up whichever device was used last.
// Failures are swallowed -- a missed sync only means the server keeps the
// previous zone (or its UTC fallback), never a broken page.
export async function syncBrowserTimezone(): Promise<void> {
  const timezone = Intl.DateTimeFormat().resolvedOptions().timeZone
  if (!timezone) return
  try {
    await updateTimezone(timezone)
  } catch {
    // Non-critical; ignore.
  }
}
