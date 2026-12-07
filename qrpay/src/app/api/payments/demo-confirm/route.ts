import { NextResponse } from 'next/server'
import { confirmBooking, getBooking } from '@/lib/store'

/**
 * Demo-only confirmation for the in-app prototype. It issues the same service
 * ticket without any payment gateway call or payment capture.
 */
export async function POST(req: Request) {
  try {
    const { id } = await req.json()
    const booking = id ? getBooking(id) : undefined
    if (!booking) return NextResponse.json({ error: 'Booking not found' }, { status: 404 })
    if (booking.status === 'EXPIRED') {
      return NextResponse.json({ error: 'Payment window ended. Please book again.' }, { status: 400 })
    }

    const confirmed = confirmBooking(booking.id)
    return NextResponse.json({
      status: 'demo-paid',
      ticket: {
        id: confirmed.id,
        ticketNumber: confirmed.ticketNumber,
        hash: confirmed.hash,
        hospital: confirmed.hospitalName,
        district: confirmed.district,
        date: confirmed.date,
        time: confirmed.time,
        patient: confirmed.patient,
        amount: confirmed.amount,
        demo: true,
      },
    })
  } catch {
    return NextResponse.json({ error: 'Could not issue demo ticket' }, { status: 500 })
  }
}
