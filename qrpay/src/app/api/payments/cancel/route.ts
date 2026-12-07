import { NextResponse } from 'next/server'
import { getBooking, expireBooking } from '@/lib/store'

export async function POST(req: Request) {
  try {
    const { id } = await req.json()
    const b = id && getBooking(id)
    if (!b) return NextResponse.json({ error: 'Booking not found' }, { status: 404 })
    if (b.status !== 'PENDING') return NextResponse.json({ status: b.status })
    expireBooking(id)
    return NextResponse.json({ status: 'expired' })
  } catch {
    return NextResponse.json({ error: 'Failed to cancel' }, { status: 500 })
  }
}