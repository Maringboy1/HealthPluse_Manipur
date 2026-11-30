import crypto from 'crypto'

export type Patient = { name: string; phone: string; age?: string; doctor?: string; reason?: string }
export type Booking = {
  id: string
  district: string
  hospitalId: string
  hospitalName: string
  hospitalType: string
  date: string
  time: string
  patient: Patient
  amount: number
  status: 'PENDING' | 'CONFIRMED' | 'EXPIRED'
  ticketNumber?: string
  hash?: string
  createdAt: number
  cfOrderId?: string
  cfLinkId?: string
  paymentSessionId?: string
  cfPaymentId?: string
  expiresAt?: number
}

const SECRET = process.env.TICKET_SECRET || 'healthpluse-qrpay'
const g = globalThis as any
const store: Map<string, Booking> = g.__qrpay_bookings ?? (g.__qrpay_bookings = new Map())

export function sign(ticketNumber: string, title: string) {
  return crypto.createHmac('sha256', SECRET).update(`${ticketNumber}|${title}`).digest('hex')
}

export function createBooking(b: Omit<Booking, 'id' | 'status' | 'createdAt'>): Booking {
  const id = 'APT-' + Math.random().toString(36).substring(2, 8).toUpperCase()
  const booking: Booking = { ...b, id, status: 'PENDING', createdAt: Date.now() }
  store.set(id, booking)
  return booking
}

export function getBooking(id: string) { return store.get(id) }

export function attachPayment(id: string, p: { cfOrderId?: string; cfLinkId?: string; paymentSessionId?: string; cfPaymentId?: string; expiresAt: number }) {
  const b = store.get(id)
  if (!b) throw new Error('NOT_FOUND')
  Object.assign(b, p)
  return b
}

export function expireBooking(id: string) {
  const b = store.get(id)
  if (b && b.status === 'PENDING') b.status = 'EXPIRED'
  return b
}

export function confirmBooking(id: string): Booking {
  const b = store.get(id)
  if (!b) throw new Error('NOT_FOUND')
  if (b.status === 'CONFIRMED') return b
  const ticketNumber = 'HP-' + Math.random().toString(36).substring(2, 8).toUpperCase()
  const title = `${b.hospitalName} · ${b.date} ${b.time}`
  b.ticketNumber = ticketNumber
  b.hash = sign(ticketNumber, title)
  b.status = 'CONFIRMED'
  return b
}

export function verifyTicket(ticketNumber: string, hash: string) {
  for (const b of store.values()) {
    if (b.ticketNumber === ticketNumber) {
      const title = `${b.hospitalName} · ${b.date} ${b.time}`
      const ok = sign(ticketNumber, title) === hash
      return { valid: ok, booking: b }
    }
  }
  return { valid: false, booking: null }
}