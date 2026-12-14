package com.example.prayer

data class CityLocation(
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneHours: Double
)

object IndonesianCities {
    val cities: List<CityLocation> = listOf(
        CityLocation("Jakarta Pusat", "DKI Jakarta", -6.2088, 106.8456, 7.0),
        CityLocation("Bandung", "Jawa Barat", -6.9175, 107.6191, 7.0),
        CityLocation("Bogor", "Jawa Barat", -6.5971, 106.8060, 7.0),
        CityLocation("Bekasi", "Jawa Barat", -6.2383, 106.9756, 7.0),
        CityLocation("Tangerang", "Banten", -6.1702, 106.6403, 7.0),
        CityLocation("Semarang", "Jawa Tengah", -6.9667, 110.4167, 7.0),
        CityLocation("Yogyakarta", "DI Yogyakarta", -7.7956, 110.3695, 7.0),
        CityLocation("Surakarta (Solo)", "Jawa Tengah", -7.5755, 110.8243, 7.0),
        CityLocation("Surabaya", "Jawa Timur", -7.2575, 112.7521, 7.0),
        CityLocation("Malang", "Jawa Timur", -7.9666, 112.6326, 7.0),
        CityLocation("Banda Aceh", "Aceh", 5.5483, 95.3238, 7.0),
        CityLocation("Medan", "Sumatera Utara", 3.5952, 98.6722, 7.0),
        CityLocation("Padang", "Sumatera Barat", -0.9471, 100.4172, 7.0),
        CityLocation("Pekanbaru", "Riau", 0.5071, 101.4478, 7.0),
        CityLocation("Palembang", "Sumatera Selatan", -2.9761, 104.7754, 7.0),
        CityLocation("Bandar Lampung", "Lampung", -5.4292, 105.2611, 7.0),
        CityLocation("Pontianak", "Kalimantan Barat", -0.0263, 109.3425, 7.0),
        CityLocation("Banjarmasin", "Kalimantan Selatan", -3.3194, 114.5908, 8.0),
        CityLocation("Balikpapan", "Kalimantan Timur", -1.2379, 116.8529, 8.0),
        CityLocation("Samarinda", "Kalimantan Timur", -0.5022, 117.1536, 8.0),
        CityLocation("Denpasar", "Bali", -8.6705, 115.2126, 8.0),
        CityLocation("Mataram", "NTB", -8.5833, 116.1167, 8.0),
        CityLocation("Makassar", "Sulawesi Selatan", -5.1477, 119.4327, 8.0),
        CityLocation("Manado", "Sulawesi Utara", 1.4748, 124.8421, 8.0),
        CityLocation("Palu", "Sulawesi Tengah", -0.8917, 119.8707, 8.0),
        CityLocation("Kendari", "Sulawesi Tenggara", -3.9985, 122.5129, 8.0),
        CityLocation("Ambon", "Maluku", -3.6954, 128.1814, 9.0),
        CityLocation("Ternate", "Maluku Utara", 0.7893, 127.3637, 9.0),
        CityLocation("Jayapura", "Papua", -2.5916, 140.6690, 9.0),
        CityLocation("Makkah Al-Mukarramah", "Arab Saudi", 21.4225, 39.8262, 3.0),
        CityLocation("Madinah Al-Munawwarah", "Arab Saudi", 24.4672, 39.6111, 3.0),
        CityLocation("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, 8.0),
        CityLocation("Singapura", "Singapura", 1.3521, 103.8198, 8.0)
    )
}
