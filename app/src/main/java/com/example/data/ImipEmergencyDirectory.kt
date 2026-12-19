package com.example.data

data class EmergencyContactEntry(
    val name: String,
    val phoneDisplay: String,
    val role: String,
    val note: String,
    val isPriority: Boolean = false
) {
    val phoneDial: String get() = phoneDisplay.replace(Regex("[^0-9+]"), "")
}

data class EmergencyContactGroup(
    val title: String,
    val subtitle: String,
    val badge: String,
    val contacts: List<EmergencyContactEntry>
)

/**
 * Kontak darurat resmi Kawasan IMIP & Divisi Inspeksi Billet QM-GP PT. TTRI
 * sesuai papan informasi darurat kawasan yang dilampirkan.
 */
object ImipEmergencyDirectory {

    val hotline24Hour = listOf(
        EmergencyContactGroup(
            title = "Pemadam Kebakaran 24 Jam",
            subtitle = "消防救援 24小时接警电话",
            badge = "24 JAM",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "Telepon 24 Jam (Indonesia)",
                    phoneDisplay = "0812-4113-3130",
                    role = "Telepon Pemadam Kebakaran",
                    note = "IMIP / 永青 (印尼)",
                    isPriority = true
                ),
                EmergencyContactEntry(
                    name = "Telepon 24 Jam (Tiongkok)",
                    phoneDisplay = "0812-4395-1113",
                    role = "Telepon Pemadam Kebakaran",
                    note = "IMIP / 永青 (中)",
                    isPriority = true
                )
            )
        ),
        EmergencyContactGroup(
            title = "Klinik & Ambulance IMIP 24 Jam",
            subtitle = "八星医院 24小时急救电话",
            badge = "24 JAM",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "Klinik IMIP Utara",
                    phoneDisplay = "0812-4135-0345",
                    role = "Ambulance (24H) / 八星诊所",
                    note = "Bahasa Indonesia (印尼语)",
                    isPriority = true
                ),
                EmergencyContactEntry(
                    name = "Klinik IMIP Selatan",
                    phoneDisplay = "0812-4509-0908",
                    role = "Ambulance (24H) / 南区医院",
                    note = "Bahasa Mandarin (中国语)",
                    isPriority = true
                )
            )
        ),
        EmergencyContactGroup(
            title = "Keamanan Lalu Lintas 24 Jam",
            subtitle = "交通安保 24小时接警电话",
            badge = "24 JAM",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "Telepon 24 Jam (Indonesia)",
                    phoneDisplay = "0812-6842-5588",
                    role = "Pengatur Lalu Lintas / 交管员",
                    note = "Kontak Utama (第一联系人)",
                    isPriority = true
                ),
                EmergencyContactEntry(
                    name = "Telepon 24 Jam (Tiongkok)",
                    phoneDisplay = "0852-1358-9908",
                    role = "Hotline Keamanan Lalu Lintas (中)",
                    note = "IMIP 24 Jam",
                    isPriority = true
                ),
                EmergencyContactEntry(
                    name = "GUO QI (郭琪)",
                    phoneDisplay = "0822-5471-2394",
                    role = "Penanggung Jawab Lalu Lintas",
                    note = "Kontak Kedua (第二联系人)"
                )
            )
        ),
        EmergencyContactGroup(
            title = "Pusat Tabung Gas 24 Jam",
            subtitle = "煤气调度中心 24小时电话",
            badge = "GAS 24H",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "Indonesia / Tiongkok",
                    phoneDisplay = "0821-4268-4730",
                    role = "Pusat Tabung Gas IMIP",
                    note = "印尼 / 中 • Siaga 24 Jam",
                    isPriority = true
                )
            )
        )
    )

    val departmentAndDivision = listOf(
        EmergencyContactGroup(
            title = "MSS (Keamanan Kawasan)",
            subtitle = "治安管理科",
            badge = "MSS",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "GUO XIANGBIN (郭相斌)",
                    phoneDisplay = "0858-8727-3333",
                    role = "MSS / 治安管理科",
                    note = "Kontak Utama (第一联系人)"
                ),
                EmergencyContactEntry(
                    name = "Fendi",
                    phoneDisplay = "0815-2971-8888",
                    role = "MSS / 治安管理科",
                    note = "Kontak Kedua (第二联系人)"
                )
            )
        ),
        EmergencyContactGroup(
            title = "Keamanan Keselamatan Departemen",
            subtitle = "部门安全 • Divisi ERM II",
            badge = "ERT",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "ZHANG LEI (张雷)",
                    phoneDisplay = "0821-9515-0316",
                    role = "Supervisor ERT / 应急管理科长",
                    note = "Kontak Utama (Divisi ERM II)"
                ),
                EmergencyContactEntry(
                    name = "Shen Chuan Song (沈川凇)",
                    phoneDisplay = "0822-1345-1020",
                    role = "Petugas ERT / 应急管理员",
                    note = "Kontak Kedua (Divisi ERM II)"
                )
            )
        ),
        EmergencyContactGroup(
            title = "Divisi HSE",
            subtitle = "安全科",
            badge = "HSE",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "KAHAR (噶哈)",
                    phoneDisplay = "0823-1848-2951",
                    role = "Wakil Supervisor Safety / 安环副科长",
                    note = "OUT SITE (园区外)"
                ),
                EmergencyContactEntry(
                    name = "PETER (陈俊雄)",
                    phoneDisplay = "0896-9359-3404",
                    role = "Safety Translator / 安环翻译",
                    note = "IN SITE (园区内)"
                )
            )
        ),
        EmergencyContactGroup(
            title = "Divisi Inspeksi Billet QM-GP",
            subtitle = "钢坯检验科 • PT. TTRI Quality Management",
            badge = "QM-GP",
            contacts = listOf(
                EmergencyContactEntry(
                    name = "HUANG YAOGUI (黄耀贵)",
                    phoneDisplay = "0822-7133-1351",
                    role = "Supervisor / 科长",
                    note = "PT. TTRI Quality Management"
                ),
                EmergencyContactEntry(
                    name = "JOKO (吴华南)",
                    phoneDisplay = "0822-8099-2927",
                    role = "Translator / Foreman (翻译/班长)",
                    note = "PT. TTRI Quality Management"
                ),
                EmergencyContactEntry(
                    name = "BI BAO JIANG (毕宝江)",
                    phoneDisplay = "0877-8498-7593",
                    role = "Foreman Tiongkok / 中国籍班长",
                    note = "PT. TTRI Quality Management"
                ),
                EmergencyContactEntry(
                    name = "BAGUS YUNARSA ARYA",
                    phoneDisplay = "0812-4476-5270",
                    role = "Penanggung Jawab Indonesia / 印尼籍班长",
                    note = "PT. TTRI Quality Management"
                ),
                EmergencyContactEntry(
                    name = "ARJUM MUSADAH",
                    phoneDisplay = "0852-6878-5076",
                    role = "Penanggung Jawab Indonesia / 印尼籍班长",
                    note = "PT. TTRI Quality Management"
                ),
                EmergencyContactEntry(
                    name = "ARIFAYO REINALDI MOLINDO",
                    phoneDisplay = "0822-2713-43062",
                    role = "Penanggung Jawab Indonesia / 印尼籍班长",
                    note = "PT. TTRI Quality Management"
                )
            )
        )
    )
}
