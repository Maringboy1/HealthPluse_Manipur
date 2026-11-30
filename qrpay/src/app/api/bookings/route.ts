import { NextResponse } from 'next/server'
import { createBooking } from '@/lib/store'
import { findHospital } from '@/lib/data'

export async function POST(req: Request) {
  try {
    const { district, hospitalId, date, time, name, phone, age, doctor, reason } = await req.json()
    const hospital = findHospital(hospitalId)
    if (!hospital) return NextResponse.json({ error: 'Hospital not found' }, { status: 404 })
    if (!name || !phone || !date || !time || !age) {
      return NextResponse.json({ error: 'Missing required fields' }, { status: 400 })
    }
    if (!/^[6-9]\d{9}$/.test(phone)) {
      return NextResponse.json({ error: 'Enter a valid 10-digit mobile number' }, { status: 400 })
    }

    const booking = createBooking({
      district: hospital.district,
      hospitalId: hospital.id,
      hospitalName: hospital.name,
      hospitalType: hospital.type,
      date,
      time,
      patient: { name, phone, age: age || undefined, doctor: doctor || undefined, reason: reason || undefined },
      amount: hospital.fee,
    })

    const payload = `healthpluse://pay?id=${booking.id}&amount=${booking.amount}&note=${encodeURIComponent(hospital.name)}`
    return NextResponse.json({ id: booking.id, amount: booking.amount, hospital: hospital.name, payload }, { status: 201 })
  } catch (e) {
    console.error(e)
    return NextResponse.json({ error: 'Failed to create booking' }, { status: 500 })
  }
}