import { NextResponse } from 'next/server'
import { getBooking } from '@/lib/store'

export async function GET() {
  const g = globalThis as any
  const store: Map<string, any> = g.__qrpay_bookings
  const items = store
    ? Array.from(store.values())
        .sort((a, b) => b.createdAt - a.createdAt)
        .map(b => ({
          id: b.id, hospital: b.hospitalName, district: b.district,
          date: b.date, time: b.time, amount: b.amount,
          status: b.status, ticketNumber: b.ticketNumber,
          patient: b.patient,
        }))
    : []
  return NextResponse.json({ items })
}