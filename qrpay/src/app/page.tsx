'use client'

import { useEffect, useRef, useState } from 'react'
import QRCode from 'qrcode'
import {
  QrCode, Check, ArrowRight, CalendarDays, Clock, ShieldCheck, Download,
  MapPin, Hospital as HospitalIcon, User, IndianRupee, BadgeCheck, Phone,
  CalendarPlus, History as HistoryIcon, ScanLine,
} from 'lucide-react'
import { DISTRICTS, TIME_SLOTS, type Hospital } from '@/lib/data'

type Ticket = {
  id: string; ticketNumber: string; hash: string; hospital: string; district: string;
  date: string; time: string; patient: { name: string; phone: string; age?: string; reason?: string; doctor?: string }; amount: number; demo?: boolean
}

type HistoryItem = {
  id: string; hospital: string; district: string; date: string; time: string;
  amount: number; status: 'PENDING' | 'CONFIRMED' | 'EXPIRED'; ticketNumber?: string;
  patient: { name: string; phone: string }
}

const today = () => new Date().toISOString().split('T')[0]
type Stage = 'form' | 'pay' | 'ticket'
type Tab = 'booking' | 'scan' | 'history'

let cfSdk: Promise<any> | null = null
function loadCashfree(): Promise<any> {
  if (cfSdk) return cfSdk
  cfSdk = new Promise((resolve, reject) => {
    const w = window as any
    if (w.Cashfree) return resolve(w.Cashfree)
    const s = document.createElement('script')
    s.src = 'https://sdk.cashfree.com/js/v3/cashfree.js'
    s.onload = () => resolve((window as any).Cashfree)
    s.onerror = reject
    document.head.appendChild(s)
  })
  return cfSdk
}

export default function Home() {
  const [embedded, setEmbedded] = useState(false)
  const [stage, setStage] = useState<Stage>('form')
  const [tab, setTab] = useState<Tab>('booking')
  const [history, setHistory] = useState<HistoryItem[]>([])
  const [historyLoading, setHistoryLoading] = useState(false)
  const [district, setDistrict] = useState('')
  const [hospitalId, setHospitalId] = useState('')
  const [date, setDate] = useState('')
  const [minDate, setMinDate] = useState('')
  const [time, setTime] = useState('')
  const [name, setName] = useState('')
  const [phone, setPhone] = useState('')
  const [age, setAge] = useState('')
  const [doctor, setDoctor] = useState('')
  const [reason, setReason] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [booking, setBooking] = useState<{ id: string; amount: number; payload: string } | null>(null)
  const [ticket, setTicket] = useState<Ticket | null>(null)
  const [sessionId, setSessionId] = useState('')
  const [upi, setUpi] = useState('')
  const [expiresAt, setExpiresAt] = useState(0)
  const [secondsLeft, setSecondsLeft] = useState(0)
  const ticketCanvas = useRef<HTMLCanvasElement>(null)

  const hospitals = DISTRICTS.find(d => d.name === district)?.hospitals || []
  const hospital: Hospital | undefined = hospitals.find(h => h.id === hospitalId)

  useEffect(() => {
    const t = today()
    setMinDate(t)
    setDate(d => d || t)
  }, [])

  useEffect(() => {
    setEmbedded(new URLSearchParams(window.location.search).get('embedded') === '1')
  }, [])

  // Prefill from the Android appointment/map handoff without removing any booking step.
  useEffect(() => {
    const p = new URLSearchParams(window.location.search)
    const fac = p.get('facility')
    const dist = p.get('district')
    const norm = (s: string) => s.toLowerCase().replace(/[^a-z0-9]/g, '')
    const target = fac ? norm(fac) : ''

    let matched = false
    const code = p.get('code')
    if (code) {
      for (const d of DISTRICTS) {
        const found = d.hospitals.find(h => h.id === code)
        if (found) { setDistrict(d.name); setHospitalId(found.id); matched = true; break }
      }
    }
    if (!matched && target) {
      for (const d of DISTRICTS) {
        for (const h of d.hospitals) {
          const hn = norm(h.name)
          if (hn === target || hn.includes(target) || target.includes(hn)) {
            setDistrict(d.name); setHospitalId(h.id); matched = true; break
          }
        }
        if (matched) break
      }
    }
    const incomingDoctor = p.get('doctor')
    if (incomingDoctor) setDoctor(incomingDoctor)
    if (!matched) {
      const d = DISTRICTS.find(x => x.name === dist)
      if (d) {
        setDistrict(d.name)
        if (d.hospitals.length === 1) setHospitalId(d.hospitals[0].id)
      }
    }

    const incomingDate = p.get('date')
    if (incomingDate) setDate(incomingDate)
    const incomingTime = p.get('time')
    if (incomingTime && TIME_SLOTS.includes(incomingTime)) setTime(incomingTime)
    const incomingReason = p.get('reason')
    if (incomingReason) setReason(incomingReason)
  }, [])

  useEffect(() => {
    if (ticket && ticketCanvas.current) {
      const payload = `healthpluse://verify?ticketNumber=${ticket.ticketNumber}&hash=${ticket.hash}`
      QRCode.toCanvas(ticketCanvas.current, payload, { width: 160, margin: 1, color: { dark: '#0e1b1e', light: '#ffffff' } }).catch(() => {})
    }
  }, [ticket])

  // Hand the service-issued ticket to the Android app so it can be kept on device.
  useEffect(() => {
    if (!ticket) return
    const bridge = (window as any).AndroidPaymentBridge
    if (!bridge?.ticketConfirmed) return
    try {
      bridge.ticketConfirmed(JSON.stringify({
        ticketNumber: ticket.ticketNumber,
        hash: ticket.hash,
        hospital: ticket.hospital,
        district: ticket.district,
        date: ticket.date,
        time: ticket.time,
        patientName: ticket.patient.name,
        patientPhone: ticket.patient.phone,
        amount: String(ticket.amount),
        demo: ticket.demo === true,
      }))
    } catch { /* The ticket stays available in the booking service itself. */ }
  }, [ticket])

  const valid = !!district && !!hospitalId && !!date && !!time && !!name && /^[6-9]\d{9}$/.test(phone) && !!age

  const createBooking = async () => {
    setBusy(true); setError('')
    try {
      const res = await fetch('/api/bookings', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ district, hospitalId, date, time, name, phone, age, doctor, reason }),
      })
      const data = await res.json()
      if (!res.ok) throw new Error(data.error)
      setBooking(data); setStage('pay'); window.scrollTo(0, 0)
      const r = await fetch('/api/cashfree/order', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ id: data.id }),
      })
      const od = await r.json()
      if (!r.ok) throw new Error(od.error)
      setSessionId(od.paymentSessionId); setUpi(od.upi || ''); setExpiresAt(od.expiresAt)
    } catch (e: any) { setError(e.message); setStage('form') } finally { setBusy(false) }
  }

  // Countdown + poll until the webhook confirms (or 3:00 runs out).
  useEffect(() => {
    if (stage !== 'pay' || !booking) return
    const tick = () => setSecondsLeft(Math.max(0, Math.round((expiresAt - Date.now()) / 1000)))
    tick()
    const cd = setInterval(tick, 1000)
    const poll = setInterval(async () => {
      try {
        const r = await fetch(`/api/payments/status?orderId=${booking.id}`)
        const s = await r.json()
        if (s.status === 'paid' && s.ticket) { setTicket(s.ticket); setStage('ticket'); window.scrollTo(0, 0) }
        else if (s.status === 'expired') { setStage('form'); setError('Payment window ended. Please book again.') }
      } catch {}
    }, 2000)
    return () => { clearInterval(cd); clearInterval(poll) }
  }, [stage, booking, expiresAt])

  // At 0:00, close the order server-side.
  useEffect(() => {
    if (stage === 'pay' && expiresAt && secondsLeft === 0 && booking) {
      fetch('/api/payments/cancel', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ id: booking.id }) }).catch(() => {})
    }
  }, [stage, secondsLeft, expiresAt, booking])

  useEffect(() => {
    if (tab !== 'history') return
    setHistoryLoading(true)
    fetch('/api/bookings/history')
      .then(r => r.json()).then(d => setHistory(d.items || []))
      .catch(() => {}).finally(() => setHistoryLoading(false))
  }, [tab, stage])

  const openPay = async () => {
    if (!sessionId) return
    try {
      const Cashfree = await loadCashfree()
      const cf = Cashfree({ mode: 'production' })
      cf.checkout({ paymentSessionId: sessionId, redirectTarget: '_blank' })
    } catch (e: any) { setError(e.message || 'Could not open checkout') }
  }

  const demoConfirm = async () => {
    if (!booking) return
    setBusy(true); setError('')
    try {
      const r = await fetch('/api/payments/demo-confirm', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ id: booking.id }),
      })
      const data = await r.json()
      if (!r.ok) throw new Error(data.error)
      setTicket(data.ticket); setStage('ticket'); window.scrollTo(0, 0)
    } catch (e: any) { setError(e.message || 'Could not issue demo ticket') } finally { setBusy(false) }
  }

  const reset = () => {
    setStage('form'); setDistrict(''); setHospitalId(''); setDate(today()); setTime('')
    setName(''); setPhone(''); setAge(''); setDoctor(''); setReason(''); setBooking(null); setTicket(null); setError('')
    setSessionId(''); setUpi(''); setExpiresAt(0); setSecondsLeft(0)
    window.scrollTo(0, 0)
  }

  return (
    <div className="relative mx-auto min-h-screen w-full max-w-md">
      {!embedded && (
        <header className="relative z-10 flex items-center gap-3 px-5 pb-1 pt-6">
          <img src="/icon.png" alt="" className="h-11 w-11 rounded-2xl bg-white object-contain p-1 shadow-sm ring-1 ring-[var(--line)]" />
          <div className="flex-1">
            <div className="font-display text-[19px] font-extrabold leading-tight tracking-tight">HealthPluse Manipur</div>
            <div className="text-[12px] font-medium text-[var(--muted)]">Book, pay and carry a digital ticket</div>
          </div>
        </header>
      )}

      <main className={`relative z-10 px-5 pt-4 ${embedded ? 'pb-28' : 'pb-44'}`}>
        {error && (
          <div className="mb-3 rounded-xl border border-[var(--danger)]/30 bg-[#fdeee7] px-3.5 py-2.5 text-sm font-medium text-[var(--danger)]">{error}</div>
        )}

        {embedded && (
          <div className="mb-3 grid grid-cols-3 gap-1 rounded-2xl bg-[var(--mist)] p-1">
            {([['booking','Booking'],['scan','Scan'],['history','History']] as const).map(([id,label]) => (
              <button key={id} onClick={() => setTab(id)}
                className={`rounded-xl px-2 py-2 text-[11px] font-bold transition ${tab === id ? 'bg-white text-[var(--teal-deep)] shadow-sm' : 'text-[var(--muted)]'}`}>
                {label}
              </button>
            ))}
          </div>
        )}

        {/* ===== Appointment form ===== */}
        {tab === 'booking' && stage === 'form' && (
          <div key="form" className="stage-in flex flex-col gap-4">
            <div className="panel">
              <div className="mb-4 flex items-center gap-2.5">
                <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-[var(--teal-soft)] text-[var(--teal)]"><MapPin size={17} /></span>
                <h1 className="font-display text-lg font-bold tracking-tight">Book an appointment</h1>
              </div>

              <label className="label">District</label>
              <select value={district} onChange={e => { setDistrict(e.target.value); setHospitalId('') }} className="field">
                <option value="">Select district</option>
                {DISTRICTS.map(d => <option key={d.name} value={d.name}>{d.name}</option>)}
              </select>

              <label className="label mt-4">Hospital</label>
              <select value={hospitalId} onChange={e => setHospitalId(e.target.value)} disabled={!district} className="field">
                <option value="">{district ? 'Select hospital' : 'Pick a district first'}</option>
                {hospitals.map(h => <option key={h.id} value={h.id}>{h.name} — ₹{h.fee}</option>)}
              </select>

              <div className="mt-4 grid grid-cols-2 gap-3">
                <div>
                  <label className="label">Date</label>
                  <div className="relative">
                    <CalendarDays size={16} className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[var(--teal)]" />
                    <input type="date" min={minDate || undefined} value={date} onChange={e => setDate(e.target.value)} className="field pl-9" />
                  </div>
                </div>
                <div>
                  <label className="label">Time</label>
                  <select value={time} onChange={e => setTime(e.target.value)} className="field">
                    <option value="">Select</option>
                    {TIME_SLOTS.map(t => <option key={t} value={t}>{t}</option>)}
                  </select>
                </div>
              </div>

              <div className="mb-2 mt-5 flex items-center gap-2 text-[12px] font-semibold text-[var(--muted)]"><User size={14} className="text-[var(--teal)]" /> Patient details</div>
              <div className="grid grid-cols-2 gap-3">
                <div className="col-span-2">
                  <input value={name} onChange={e => setName(e.target.value)} placeholder="Full name" className="field" />
                </div>
                <div>
                  <input value={phone} onChange={e => setPhone(e.target.value.replace(/[^0-9]/g, '').slice(0, 10))} placeholder="10-digit mobile number" inputMode="numeric" className="field" />
                </div>
                <div>
                  <input value={age} onChange={e => setAge(e.target.value.replace(/[^0-9]/g, ''))} placeholder="Age" inputMode="numeric" className="field" />
                </div>
                <div className="col-span-2">
                  <input value={doctor} onChange={e => setDoctor(e.target.value)} placeholder="Preferred doctor (optional)" className="field" />
                </div>
                <div className="col-span-2">
                  <input value={reason} onChange={e => setReason(e.target.value)} placeholder="Reason for visit (optional)" className="field" />
                </div>
              </div>

              <div className="mt-5 flex items-center justify-between rounded-2xl bg-[var(--teal-soft)] px-4 py-3.5">
                <div className="flex min-w-0 items-center gap-2 text-sm font-bold text-[var(--teal-deep)]">
                  <HospitalIcon size={16} className="shrink-0" />
                  <span className="truncate">{hospital ? hospital.name : 'No hospital selected'}</span>
                </div>
                <div className="flex items-center gap-0.5 pl-2 font-display text-xl font-extrabold text-[var(--teal-deep)]">
                  <IndianRupee size={16} />{hospital ? hospital.fee : '—'}
                </div>
              </div>
            </div>
          </div>
        )}

{/* ===== Payment ===== */}
        {tab === 'booking' && stage === 'pay' && booking && (
          <div key="pay" className="stage-in panel text-center">
            <span className="chip bg-[var(--teal-soft)] text-[var(--teal-deep)]"><QrCode size={13} /> Secure checkout</span>
            <div className="mt-4 font-display text-5xl font-extrabold tracking-tight">
              <span className="align-top text-2xl">₹</span>{booking.amount}
            </div>
            <div className="mt-1 text-sm font-medium text-[var(--muted)]">{hospital?.name}</div>

            <button onClick={openPay} disabled={!sessionId} className="btn-primary mt-5">
              <QrCode size={18} /> {sessionId ? 'Pay securely' : 'Preparing payment…'}
            </button>
            {upi && (
              <a href={upi} className="btn-ghost mt-2.5">
                <QrCode size={16} /> Pay via UPI app
              </a>
            )}
            <div className={`mt-3 font-display text-lg font-bold tabular-nums ${secondsLeft <= 30 ? 'text-[var(--danger)]' : 'text-[var(--teal-deep)]'}`}>
              {Math.floor(secondsLeft / 60)}:{String(secondsLeft % 60).padStart(2, '0')}
            </div>
            <div className="mt-1 flex items-center justify-center gap-2 text-[12px] font-semibold text-[var(--muted)]">
              <span className="h-2 w-2 animate-pulse rounded-full bg-[var(--teal)]" /> Waiting for payment — your ticket appears automatically
            </div>
            {embedded && (
              <button onClick={demoConfirm} disabled={busy} className="btn-ghost mt-3">
                Demo — show ticket (no payment taken)
              </button>
            )}
          </div>
        )}

        {/* ===== Digital ticket (hero) ===== */}
        {tab === 'booking' && stage === 'ticket' && ticket && (
          <div key="ticket" className="stage-in">
            <div className="mb-4 flex items-center justify-center gap-2">
              <span className="seal-pop flex h-8 w-8 items-center justify-center rounded-full bg-[var(--teal)] text-white"><BadgeCheck size={18} /></span>
              <span className="font-display text-lg font-bold tracking-tight">{ticket.demo ? 'Demo ticket' : 'Appointment confirmed'}</span>
            </div>

            <div className="overflow-hidden rounded-[24px] bg-white shadow-[0_2px_4px_rgba(14,27,30,0.05),0_24px_48px_-24px_rgba(14,27,30,0.4)] ring-1 ring-[var(--line)]">
              <div className="relative flex items-center gap-3 bg-[var(--teal)] px-5 py-4 text-white">
                <img src="/icon.png" alt="" className="h-11 w-11 rounded-xl bg-white/15 object-contain p-1" />
                <div className="min-w-0 flex-1">
                  <div className="font-display text-[15px] font-extrabold leading-tight">HealthPluse Manipur</div>
                  <div className="text-[11px] font-medium text-white/80">Digital appointment ticket</div>
                </div>
                <span className="chip bg-[var(--marigold)] text-[#3a2a06]">{ticket.demo ? 'Demo · no payment' : 'Confirmed'}</span>
              </div>

              <div className="relative h-0">
                <div className="absolute -left-3 -top-3 h-6 w-6 rounded-full bg-[var(--mist)]" />
                <div className="absolute -right-3 -top-3 h-6 w-6 rounded-full bg-[var(--mist)]" />
                <div className="mx-5 border-t-2 border-dashed border-[var(--line)]" />
              </div>

              <div className="flex gap-4 px-5 py-4">
                <div className="min-w-0 flex-1">
                  <div className="font-display text-[17px] font-extrabold leading-snug">{ticket.hospital}</div>
                  <div className="text-[12px] font-medium text-[var(--muted)]">{ticket.district}</div>

                  <div className="mt-3 grid grid-cols-2 gap-x-3 gap-y-2.5">
                    <div className="flex items-center gap-1.5">
                      <CalendarDays size={14} className="text-[var(--teal)]" />
                      <div><div className="text-[11px] text-[var(--muted)]">Date</div><div className="text-[13px] font-bold">{ticket.date}</div></div>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <Clock size={14} className="text-[var(--teal)]" />
                      <div><div className="text-[11px] text-[var(--muted)]">Time</div><div className="text-[13px] font-bold">{ticket.time}</div></div>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <User size={14} className="text-[var(--teal)]" />
                      <div><div className="text-[11px] text-[var(--muted)]">Patient</div><div className="text-[13px] font-bold">{ticket.patient.name}{ticket.patient.age ? `, ${ticket.patient.age}` : ''}</div></div>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <Phone size={14} className="text-[var(--teal)]" />
                      <div><div className="text-[11px] text-[var(--muted)]">Phone</div><div className="text-[13px] font-bold">{ticket.patient.phone}</div></div>
                    </div>
                  </div>

                  {ticket.patient.doctor && (
                    <div className="mt-3 rounded-xl bg-[var(--mist)] px-3 py-2 text-[12px] text-[var(--muted)]">
                      <span className="font-semibold text-[var(--ink)]">Preferred doctor: </span>{ticket.patient.doctor}
                    </div>
                  )}

                  {ticket.patient.reason && (
                    <div className="mt-3 rounded-xl bg-[var(--mist)] px-3 py-2 text-[12px] text-[var(--muted)]">
                      <span className="font-semibold text-[var(--ink)]">Reason: </span>{ticket.patient.reason}
                    </div>
                  )}

                  <div className="mt-3 flex items-center justify-between">
                    <span className="font-display text-[13px] font-bold tabular-nums tracking-wide text-[var(--teal-deep)]">{ticket.ticketNumber}</span>
                    <span className="font-display text-lg font-extrabold text-[var(--teal-deep)]">₹{ticket.amount}</span>
                  </div>
                </div>

                <div className="flex w-[120px] shrink-0 flex-col items-center">
                  <div className="rounded-2xl border border-[var(--line)] bg-white p-2 shadow-sm">
                    <canvas ref={ticketCanvas} width={160} height={160} className="block h-[104px] w-[104px]" />
                  </div>
                  <div className="mt-2 flex items-center gap-1 text-center text-[10px] font-bold leading-tight text-[var(--muted)]">
                    <ShieldCheck size={12} className="text-[var(--teal)]" /> Scan to verify
                  </div>
                </div>
              </div>

              <div className="border-t border-[var(--line)] bg-[var(--mist)] px-5 py-2.5 text-center text-[10px] font-medium text-[var(--muted)]">
                Show this QR at reception for verification
              </div>
            </div>

            <a href={`/api/tickets/${ticket.id}/download`} target="_blank" rel="noopener" className="btn-primary mt-4">
              <Download size={18} /> Download ticket (PDF)
            </a>
            <button onClick={reset} className="btn-ghost mt-2.5">Book another appointment</button>
          </div>
        )}

        {/* ===== Scan tab ===== */}
        {tab === 'scan' && (
          <div key="scan" className="stage-in panel text-center">
            <span className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[var(--teal-soft)] text-[var(--teal)]"><ScanLine size={30} /></span>
            <h2 className="mt-4 font-display text-xl font-bold tracking-tight">Scan & pay</h2>
            <p className="mx-auto mt-2 max-w-[16rem] text-sm text-[var(--muted)]">
              After you book, a UPI QR appears here. Scan it with any UPI app to pay, and your ticket unlocks automatically.
            </p>
            <button onClick={() => { setTab('booking'); setStage('form') }} className="btn-primary mt-5">
              <CalendarPlus size={18} /> Start a booking
            </button>
          </div>
        )}

        {/* ===== History tab ===== */}
        {tab === 'history' && (
          <div key="history" className="stage-in">
            <div className="mb-3 flex items-center gap-2.5">
              <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-[var(--teal-soft)] text-[var(--teal)]"><HistoryIcon size={17} /></span>
              <h2 className="font-display text-lg font-bold tracking-tight">Your appointments</h2>
            </div>

            {historyLoading ? (
              <div className="panel text-center text-sm text-[var(--muted)]">Loading…</div>
            ) : history.length === 0 ? (
              <div className="panel text-center">
                <p className="text-sm text-[var(--muted)]">No appointments yet.</p>
                <button onClick={() => setTab('booking')} className="btn-ghost mt-3">Book your first appointment</button>
              </div>
            ) : (
              <div className="flex flex-col gap-2.5">
                {history.map(h => (
                  <div key={h.id} className="panel flex items-center gap-3 p-4">
                    <div className="min-w-0 flex-1">
                      <div className="truncate text-sm font-bold">{h.hospital}</div>
                      <div className="text-[12px] text-[var(--muted)]">{h.date} · {h.time} · ₹{h.amount}</div>
                      <div className="mt-1 flex items-center gap-2">
                        <span className={`chip ${
                          h.status === 'CONFIRMED' ? 'bg-[var(--teal-soft)] text-[var(--teal-deep)]'
                          : h.status === 'EXPIRED' ? 'bg-[#fdeee7] text-[var(--danger)]'
                          : 'bg-[var(--marigold-soft)] text-[#9a6a12]'}`}>
                          {h.status === 'CONFIRMED' ? 'Confirmed' : h.status === 'EXPIRED' ? 'Expired' : 'Pending'}
                        </span>
                        {h.ticketNumber && <span className="font-display text-[12px] font-bold tabular-nums text-[var(--teal-deep)]">{h.ticketNumber}</span>}
                      </div>
                    </div>
                    {h.status === 'CONFIRMED' && (
                      <a href={`/api/tickets/${h.id}/download`} target="_blank" rel="noopener"
                        className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[var(--teal)] text-white active:scale-95" aria-label="Download ticket">
                        <Download size={18} />
                      </a>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </main>

      {tab === 'booking' && stage === 'form' && (
        <div className={`safe-bottom fixed left-1/2 z-30 w-full max-w-md -translate-x-1/2 border-t border-[var(--line)] bg-[var(--mist)]/90 px-4 pb-3 pt-3 backdrop-blur-xl ${embedded ? 'bottom-0' : 'bottom-16'}`}>
          <button disabled={!valid || busy} onClick={createBooking} className="btn-primary">
            {busy ? 'Please wait…' : 'Continue to payment'} <ArrowRight size={18} />
          </button>
        </div>
      )}

      {/* Bottom navigation */}
      {!embedded && (
        <nav className="safe-bottom fixed bottom-0 left-1/2 z-40 w-full max-w-md -translate-x-1/2 border-t border-[var(--line)] bg-white/95 backdrop-blur-xl">
          <div className="grid grid-cols-3">
            {([
              { id: 'booking', label: 'Booking', Icon: CalendarPlus },
              { id: 'scan', label: 'Scan', Icon: ScanLine },
              { id: 'history', label: 'History', Icon: HistoryIcon },
            ] as const).map(t => (
              <button key={t.id} onClick={() => setTab(t.id)}
                className={`flex flex-col items-center gap-1 py-2.5 text-[11px] font-semibold transition ${tab === t.id ? 'text-[var(--teal)]' : 'text-[var(--muted)]'}`}>
                <t.Icon size={21} strokeWidth={tab === t.id ? 2.4 : 2} />
                {t.label}
              </button>
            ))}
          </div>
        </nav>
      )}
    </div>
  )
}