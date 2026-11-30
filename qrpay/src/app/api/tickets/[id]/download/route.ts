import { NextResponse } from 'next/server'
import PDFDocument from 'pdfkit'
import QRCode from 'qrcode'
import { readFile } from 'node:fs/promises'
import path from 'node:path'
import { getBooking } from '@/lib/store'

const APP_NAME = 'HealthPluse Manipur'

export async function GET(_req: Request, { params }: { params: Promise<{ id: string }> }) {
  try {
    const { id } = await params
    const b = getBooking(id)
    if (!b || !b.ticketNumber || !b.hash) return new NextResponse('Not found', { status: 404 })
    const ticketNumber: string = b.ticketNumber
    const hash: string = b.hash

    const qrPayload = `healthpluse://verify?ticketNumber=${ticketNumber}&hash=${hash}`
    const qrBuffer = await QRCode.toBuffer(qrPayload, { width: 200, margin: 1 })

    let iconBuffer: Buffer | null = null
    try { iconBuffer = await readFile(path.join(process.cwd(), 'public', 'icon.png')) } catch {}

    const pdfBuffer = await new Promise<Buffer>((resolve, reject) => {
      const pdf = new PDFDocument({ size: 'A4', margin: 40, layout: 'portrait' })
      const chunks: Buffer[] = []
      pdf.on('data', chunks.push.bind(chunks))
      pdf.on('end', () => resolve(Buffer.concat(chunks)))
      pdf.on('error', reject)

      const primary = '#10b981'
      const text = '#0b1220'
      const muted = '#64748b'
      const card = '#f1f5f9'

      const X = 40, Y = 60, W = 515, H = 720
      pdf.roundedRect(X, Y, W, H, 16).fill('#f8fafc').strokeColor('#e2e8f0').stroke()

      // Header
      pdf.roundedRect(X, Y, W, 110, 16).fill(primary)
      if (iconBuffer) { try { pdf.image(iconBuffer, X + 22, Y + 22, { width: 66, height: 66 }) } catch {} }
      pdf.fillColor('#ffffff').fontSize(22).font('Helvetica-Bold').text(APP_NAME, X + 104, Y + 26, { width: W - 130 })
      pdf.fontSize(10).font('Helvetica-Bold').text('APPOINTMENT TICKET', X + 104, Y + 58)
      pdf.fillColor('#d1fae5').fontSize(9).font('Helvetica').text('Verified at reception', X + 104, Y + 76)
      // Confirmed chip
      pdf.roundedRect(X + W - 120, Y + 30, 96, 26, 13).fill('#ffffff')
      pdf.fillColor(primary).fontSize(9).font('Helvetica-Bold').text('CONFIRMED', X + W - 120, Y + 39, { width: 96, align: 'center' })

      // Perforation with side notches
      const perfY = Y + 110
      pdf.fillColor('#ffffff').circle(X, perfY, 11).circle(X + W, perfY, 11).fill()
      pdf.moveTo(X + 14, perfY).lineTo(X + W - 14, perfY).dash(4, { space: 6 }).strokeColor('#e2e8f0').stroke()
      pdf.undash()

      let y = Y + 136
      const left = X + 24
      const rowW = W - 48 - 150 // leave space for QR column
      const label = (t: string) => { pdf.fillColor(muted).fontSize(9).font('Helvetica-Bold').text(t, left, y) }
      const value = (t: string, h = 16) => { pdf.fillColor(text).fontSize(12).font('Helvetica-Bold').text(t, left, y + 12, { width: rowW }); y += h + 12 }

      label('HOSPITAL'); value(b.hospitalName, 30)
      label('DISTRICT'); value(b.district)
      label('DATE & TIME'); value(`${b.date} · ${b.time}`)
      y += 4
      label('PATIENT DETAILS')
      pdf.fillColor(text).fontSize(12).font('Helvetica-Bold')
      pdf.text(`Name: ${b.patient.name}`, left, y + 12)
      pdf.text(`Phone: ${b.patient.phone}`, left + rowW / 2, y + 12)
      y += 30
      if (b.patient.age) pdf.text(`Age: ${b.patient.age}`, left, y)
      y += 18
      if (b.patient.reason) { pdf.text(`Reason: ${b.patient.reason}`, left, y, { width: rowW }); y += 18 }
      y += 6
      label('AMOUNT PAID'); pdf.fillColor(primary).fontSize(16).font('Helvetica-Bold').text(`Rs. ${b.amount}`, left, y + 11)
      y += 34
      label('TICKET NUMBER'); pdf.fillColor(text).fontSize(14).font("Courier-Bold").text(ticketNumber, left, y + 11)

      // Side QR column (verify)
      const qrSize = 150
      const qrX = X + W - qrSize - 28
      const qrY = Y + 150
      pdf.roundedRect(qrX - 12, qrY - 12, qrSize + 24, qrSize + 58, 12).fill(card)
      pdf.image(qrBuffer, qrX, qrY, { width: qrSize })
      pdf.fillColor(muted).fontSize(8).font('Helvetica-Bold')
      pdf.text('SCAN TO VERIFY', qrX - 12, qrY + qrSize + 6, { width: qrSize + 24, align: 'center' })
      pdf.fillColor(muted).fontSize(7).font('Helvetica')
      pdf.text('Admin app: real or fake', qrX - 12, qrY + qrSize + 20, { width: qrSize + 24, align: 'center' })

      // Footer
      pdf.fillColor(muted).fontSize(8).font('Helvetica')
      pdf.text(`${APP_NAME} · Present this ticket at reception for verification.`,
        X + 24, Y + H - 24, { width: W - 48 })

      pdf.end()
    })

    return new NextResponse(pdfBuffer as any, {
      headers: {
        'Content-Type': 'application/pdf',
        'Content-Disposition': `inline; filename="ticket-${b.ticketNumber}.pdf"`,
      },
    })
  } catch (e) {
    console.error(e)
    return new NextResponse('Internal error', { status: 500 })
  }
}