export type Hospital = { id: string; name: string; type: string; district: string; fee: number }
export type District = { name: string; hospitals: Hospital[] }

const H = (id: string, name: string, type: string, district: string, fee = 300): Hospital => ({ id, name, type, district, fee })

export const DISTRICTS: District[] = [
  { name: 'Imphal West', hospitals: [
    H('h-imw-1', 'Regional Institute of Medical Sciences (RIMS)', 'Tertiary', 'Imphal West', 400),
    H('h-imw-2', 'Shija Hospital & Research Institute', 'Private', 'Imphal West', 500),
    H('h-imw-3', 'Rajiv Gandhi Super Speciality Hospital', 'Tertiary', 'Imphal West', 400),
  ]},
  { name: 'Imphal East', hospitals: [
    H('h-ime-1', 'Jawaharlal Nehru Institute of Medical Sciences (JNIMS)', 'Tertiary', 'Imphal East', 400),
    H('h-ime-2', 'District Hospital, Kakwa', 'District', 'Imphal East', 200),
    H('h-ime-3', 'Primary Health Centre, Heingang', 'CHC/PHC', 'Imphal East', 100),
  ]},
  { name: 'Thoubal', hospitals: [
    H('h-tho-1', 'District Hospital, Thoubal', 'District', 'Thoubal', 200),
    H('h-tho-2', 'CHC, Kakching', 'CHC/PHC', 'Thoubal', 100),
  ]},
  { name: 'Bishnupur', hospitals: [
    H('h-bis-1', 'District Hospital, Bishnupur', 'District', 'Bishnupur', 200),
    H('h-bis-2', 'PHC, Moirang', 'CHC/PHC', 'Bishnupur', 100),
  ]},
  { name: 'Churachandpur', hospitals: [
    H('h-chu-1', 'District Hospital, Churachandpur', 'District', 'Churachandpur', 200),
    H('h-chu-2', 'CHC, Lamka', 'CHC/PHC', 'Churachandpur', 100),
  ]},
  { name: 'Chandel', hospitals: [
    H('h-cha-1', 'District Hospital, Chandel', 'District', 'Chandel', 200),
  ]},
  { name: 'Tamenglong', hospitals: [
    H('h-tam-1', 'District Hospital, Tamenglong', 'District', 'Tamenglong', 200),
  ]},
  { name: 'Ukhrul', hospitals: [
    H('h-ukh-1', 'District Hospital, Ukhrul', 'District', 'Ukhrul', 200),
    H('h-ukh-2', 'PHC, Hundung', 'CHC/PHC', 'Ukhrul', 100),
  ]},
  { name: 'Senapati', hospitals: [
    H('h-sen-1', 'District Hospital, Senapati', 'District', 'Senapati', 200),
  ]},
  { name: 'Noney', hospitals: [
    H('h-non-1', 'CHC, Nungba', 'CHC/PHC', 'Noney', 100),
    H('h-non-2', 'PHC, Noney', 'CHC/PHC', 'Noney', 100),
  ]},
  { name: 'Kangpokpi', hospitals: [
    H('h-kan-1', 'District Hospital, Kangpokpi', 'District', 'Kangpokpi', 200),
  ]},
  { name: 'Jiribam', hospitals: [
    H('h-jir-1', 'District Hospital, Jiribam', 'District', 'Jiribam', 200),
  ]},
  { name: 'Pherzawl', hospitals: [
    H('h-phe-1', 'CHC, Pherzawl', 'CHC/PHC', 'Pherzawl', 100),
  ]},
  { name: 'Tengnoupal', hospitals: [
    H('h-ten-1', 'District Hospital, Tengnoupal', 'District', 'Tengnoupal', 200),
  ]},
  { name: 'Kamjong', hospitals: [
    H('h-kam-1', 'CHC, Kamjong', 'CHC/PHC', 'Kamjong', 100),
  ]},
  { name: 'Kakching', hospitals: [
    H('h-kak-1', 'District Hospital, Kakching', 'District', 'Kakching', 200),
  ]},
]

export const ALL_HOSPITALS: Hospital[] = DISTRICTS.flatMap(d => d.hospitals)
export const findHospital = (id: string) => ALL_HOSPITALS.find(h => h.id === id)
export const TIME_SLOTS = ['09:00', '09:30', '10:00', '10:30', '11:00', '11:30', '14:00', '14:30', '15:00', '15:30']