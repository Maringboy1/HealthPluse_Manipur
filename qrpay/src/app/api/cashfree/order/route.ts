import { NextResponse } from 'next/server'
import { getBooking, attachPayment } from '@/lib/store'
import { createOrder, upiConfigured, upiUri } from '@/lib/cashfree'

export async function POST(req: Request) {
  try {
    const { id } = await req.json()
    const booking = id && getBooking(id)
    if (!booking) return NextResponse.json({ error: 'Booking not found' }, { status: 404 })
    if (booking.paymentSessionId) return NextResponse.json({ error: 'Order already created' }, { status: 409 })

    const order = await createOrder({
      orderId: booking.id,
      amount: booking.amount,
      phone: booking.patient.phone,
      name: booking.patient.name,
    })
    if (!order?.payment_session_id) throw new Error('Cashfree did not return a payment session')

    // App-side 3-minute window; Cashfree order expiry is the server backstop.
    const expiresAt = Date.now() + 3 * 60_000
    attachPayment(booking.id, { cfOrderId: order.cf_order_id, paymentSessionId: order.payment_session_id, expiresAt })

    return NextResponse.json({
      paymentSessionId: order.payment_session_id,
      cfOrderId: order.cf_order_id,
      expiresAt,
      upi: upiConfigured() ? upiUri(booking.amount, `Appointment ${booking.id}`) : undefined,
    })
  } catch (e: any) {
    console.error(e)
    return NextResponse.json({ error: e.message || 'Failed to start payment' }, { status: 500 })
  }
}