import crypto from 'crypto'

const BASE = process.env.CASHFREE_BASE || 'https://sandbox.cashfree.com/pg'
const VERSION = process.env.CASHFREE_API_VERSION || '2026-01-01'
const ID = process.env.CASHFREE_CLIENT_ID || ''
const SECRET = process.env.CASHFREE_CLIENT_SECRET || ''
const WEBHOOK_SECRET = process.env.CASHFREE_WEBHOOK_SECRET || ''
const APP_URL = process.env.APP_URL || 'http://localhost:3100'
// Cashfree requires https URLs for return/notify. Fall back to a valid https
// host when running on http://localhost so order creation still succeeds.
const PUBLIC_URL = APP_URL.startsWith('https://') ? APP_URL : 'https://example.com'

export const isLive = () => !!(ID && SECRET)

const UPI_ID = process.env.CASHFREE_UPI_ID || ''
const UPI_NAME = process.env.CASHFREE_UPI_NAME || 'HealthPluse'
export const upiConfigured = () => !!UPI_ID
export function upiUri(amount: number, note: string) {
  const p = new URLSearchParams({ pa: UPI_ID, pn: UPI_NAME, am: String(amount), cu: 'INR', tn: note })
  return `upi://pay?${p.toString()}`
}

async function cf(path: string, init: RequestInit & { auth?: boolean } = {}) {
  const { auth = true, ...rest } = init
  const headers: Record<string, string> = { 'Content-Type': 'application/json', 'x-api-version': VERSION, ...(rest.headers as any) }
  if (auth) { headers['x-client-id'] = ID; headers['x-client-secret'] = SECRET }
  const res = await fetch(`${BASE}${path}`, { ...rest, headers })
  const text = await res.text()
  if (!res.ok) throw new Error(`Cashfree ${path} failed: ${res.status} ${text}`)
  return text ? JSON.parse(text) : {}
}

export async function createOrder(p: { orderId: string; amount: number; phone: string; name: string }) {
  return cf('/orders', {
    method: 'POST',
    body: JSON.stringify({
      order_id: p.orderId,
      order_amount: p.amount,
      order_currency: 'INR',
      customer_details: { customer_id: p.phone, customer_phone: p.phone, customer_name: p.name },
      order_meta: { notify_url: `${PUBLIC_URL}/api/cashfree/webhook`, return_url: `${PUBLIC_URL}/` },
    }),
  })
}

export async function orderPayQr(paymentSessionId: string, expiryMinutes = 5) {
  const expiry = new Date(Date.now() + expiryMinutes * 60_000).toISOString()
  return cf('/orders/sessions', {
    method: 'POST',
    auth: false,
    body: JSON.stringify({
      payment_session_id: paymentSessionId,
      transaction_expiry_time: expiry,
      payment_method: { upi: { channel: 'qrcode' } },
    }),
  })
}

export async function createLink(p: { linkId: string; amount: number; phone: string; name: string; purpose: string }) {
  return cf('/links', {
    method: 'POST',
    body: JSON.stringify({
      link_id: p.linkId,
      link_amount: p.amount,
      link_currency: 'INR',
      link_purpose: p.purpose,
      customer_details: { customer_id: p.phone, customer_phone: p.phone, customer_name: p.name },
      link_meta: { notify_url: `${PUBLIC_URL}/api/cashfree/webhook`, return_url: `${PUBLIC_URL}/` },
      link_partial_payments: false,
      link_auto_reminders: false,
      link_notify: { send_sms: false, send_email: false },
      link_expiry_time: new Date(Date.now() + 10 * 60_000).toISOString(),
    }),
  })
}

export async function terminateOrder(cfOrderId: string) {
  return cf(`/orders/${cfOrderId}`, { method: 'PATCH', body: JSON.stringify({ order_status: 'TERMINATED' }) })
}

export function verifyWebhook(rawBody: string, signature: string | null, timestamp: string | null) {
  if (!signature || !timestamp || !WEBHOOK_SECRET) return false
  const signed = timestamp + rawBody
  const expected = crypto.createHmac('sha256', WEBHOOK_SECRET).update(signed).digest('base64')
  try {
    return crypto.timingSafeEqual(Buffer.from(expected), Buffer.from(signature))
  } catch { return false }
}