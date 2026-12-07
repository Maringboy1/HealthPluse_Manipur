import { NextResponse } from 'next/server'
import { getBooking } from '@/lib/store'

function ticketOf(b: NonNullable<ReturnType<typeof getBooking>>) {
  return {
    id: b.id, ticketNumber: b.ticketNumber, hash: b.hash,
    hospital: b.hospitalName, district: b.district, date: b.date, time: b.time,
    patient: b.patient, amount: b.amount,
  }
}

export async function GET(req: Request) {
  const id = new URL(req.url).searchParams.get('orderId')
  const b = id ? getBooking(id) : undefined
  if (!b) return NextResponse.json({ error: 'Booking not found' }, { status: 404 })
  if (b.status === 'CONFIRMED') return NextResponse.json({ status: 'paid', ticket: ticketOf(b) })
  if (b.status === 'EXPIRED') return NextResponse.json({ status: 'expired' })
  const expired = b.expiresAt ? Date.now() > b.expiresAt : false
  return NextResponse.json({ status: expired ? 'expired' : 'pending' })
}