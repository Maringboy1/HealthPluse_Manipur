import { NextResponse } from 'next/server'
import { verifyTicket } from '@/lib/store'

// Admin/verify endpoint: POST { ticketNumber, hash } → valid true/false.
// QR on the ticket encodes: healthpluse://verify?ticketNumber=...&hash=...
export async function POST(req: Request) {
  try {
    const { ticketNumber, hash } = await req.json()
    if (!ticketNumber || !hash) return NextResponse.json({ error: 'ticketNumber and hash required' }, { status: 400 })
    const { valid, booking } = verifyTicket(ticketNumber, hash)
    if (!valid || !booking) return NextResponse.json({ valid: false, error: 'Invalid or unknown ticket' }, { status: 404 })
    return NextResponse.json({
      valid: true,
      ticket: {
        ticketNumber: booking.ticketNumber,
        hospital: booking.hospitalName,
        district: booking.district,
        date: booking.date,
        time: booking.time,
        patient: booking.patient,
        amount: booking.amount,
      },
    })
  } catch (e) {
    return NextResponse.json({ error: 'Verification failed' }, { status: 500 })
  }
}