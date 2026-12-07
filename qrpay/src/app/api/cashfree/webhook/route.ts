import { NextResponse } from 'next/server'
import { confirmBooking, getBooking, expireBooking } from '@/lib/store'
import { verifyWebhook } from '@/lib/cashfree'

export async function POST(req: Request) {
  const raw = await req.text()
  const signature = req.headers.get('x-webhook-signature')
  const timestamp = req.headers.get('x-webhook-timestamp')

  if (!verifyWebhook(raw, signature, timestamp)) {
    return NextResponse.json({ error: 'Invalid signature' }, { status: 401 })
  }

  try {
    const event = JSON.parse(raw)
    const d = event?.data || {}

    // Payment Link events carry link_id (= our booking id).
    const linkId = d.link_id || d.order?.order_tags?.link_id
    // Order events carry order_id (= our booking id).
    const orderId = d.order?.order_id || d.order_id

    const id = linkId || orderId
    const booking = id ? getBooking(id) : undefined
    if (!booking) return NextResponse.json({ received: true })

    if (event.type === 'PAYMENT_LINK_EVENT') {
      if (d.link_status === 'PAID') confirmBooking(booking.id)
      else if (d.link_status === 'EXPIRED' || d.link_status === 'CANCELLED') expireBooking(booking.id)
    } else if (event.type === 'PAYMENT_SUCCESS_WEBHOOK') {
      confirmBooking(booking.id)
    } else if (event.type === 'PAYMENT_FAILED_WEBHOOK') {
      expireBooking(booking.id)
    }
    return NextResponse.json({ received: true })
  } catch {
    return NextResponse.json({ error: 'Bad payload' }, { status: 400 })
  }
}