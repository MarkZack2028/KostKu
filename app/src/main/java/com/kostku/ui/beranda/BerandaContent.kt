package com.kostku.ui.beranda

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.kostku.R
import com.kostku.domain.model.AktivitasPembayaran
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.RingkasanBeranda
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.TagihanPerhatian
import com.kostku.ui.components.KartuKostKu
import com.kostku.ui.components.bayanganKartu
import com.kostku.ui.tagihan.StatusTagihanBadge
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuShape
import com.kostku.ui.theme.KostKuTheme
import com.kostku.ui.theme.kostColors
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.LocalDate

/** Isi layar Beranda tanpa ViewModel, supaya bisa dipratinjau dan dites. Mengikuti frame Figma 62:5. */
@Composable
fun BerandaContent(
    uiState: BerandaUiState,
    aksi: BerandaAksi,
    modifier: Modifier = Modifier,
) {
    val ringkasan = uiState.ringkasan
    if (uiState.isLoading || ringkasan == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        HeaderBeranda(
            namaKos = uiState.namaKos,
            jumlahNotifikasi = ringkasan.jumlahPerluPerhatian,
            onBukaPengingat = aksi.onBukaPengingat,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Dimens.MarginLayar, top = Dimens.Jarak, end = Dimens.MarginLayar, bottom = Dimens.Jarak),
            verticalArrangement = Arrangement.spacedBy(Dimens.JarakSection),
        ) {
            RingkasanKeuangan(ringkasan)
            RingkasanKamar(ringkasan)
            AksiCepat(aksi)
            PerluPerhatian(ringkasan, aksi)
            AktivitasTerbaru(ringkasan, aksi)
        }
    }
}

@Composable
private fun HeaderBeranda(
    namaKos: String,
    jumlahNotifikasi: Int,
    onBukaPengingat: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Dimens.MarginLayar, top = Dimens.Jarak, end = Dimens.MarginLayar, bottom = Dimens.Jarak),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakMini)) {
                PilOffline(namaKos)
                Text(
                    text = stringResource(R.string.beranda_sapaan),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            TombolLonceng(jumlahNotifikasi, onBukaPengingat)
        }
        HorizontalDivider(thickness = Dimens.TebalBorder, color = MaterialTheme.kostColors.borderHeader)
    }
}

@Composable
private fun PilOffline(namaKos: String) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer, KostKuShape.Pil)
            .padding(horizontal = Dimens.JarakKecil, vertical = Dimens.JarakMini),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.JarakMini),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_offline),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(Dimens.UkuranIkonPil),
        )
        Text(
            text = stringResource(R.string.beranda_offline, namaKos),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TombolLonceng(jumlahNotifikasi: Int, onClick: () -> Unit) {
    val deskripsi = if (jumlahNotifikasi > 0) {
        stringResource(R.string.beranda_buka_pengingat, jumlahNotifikasi)
    } else {
        stringResource(R.string.beranda_tanpa_notifikasi)
    }
    Box(modifier = Modifier.size(Dimens.UkuranLonceng)) {
        Surface(
            onClick = onClick,
            shape = KostKuShape.Pil,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(Dimens.TebalBorder, MaterialTheme.kostColors.borderNavigasi),
            modifier = Modifier
                .size(Dimens.UkuranLonceng)
                .bayanganKartu()
                .semantics { contentDescription = deskripsi },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_lonceng),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(Dimens.UkuranIkonNavigasi),
                )
            }
        }
        if (jumlahNotifikasi > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = Dimens.GeserBadgeNotif, y = -Dimens.GeserBadgeNotif)
                    .heightIn(min = Dimens.TinggiMinBadgeNotif)
                    .widthIn(min = Dimens.TinggiMinBadgeNotif)
                    .background(MaterialTheme.kostColors.notifBadge, KostKuShape.Pil)
                    .padding(horizontal = Dimens.PaddingBadgeNotif),
            ) {
                Text(
                    text = if (jumlahNotifikasi > BATAS_ANGKA_BADGE) "$BATAS_ANGKA_BADGE+" else jumlahNotifikasi.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.kostColors.onNotifBadge,
                )
            }
        }
    }
}

private const val BATAS_ANGKA_BADGE = 99

@Composable
private fun RingkasanKeuangan(ringkasan: RingkasanBeranda) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(Dimens.JarakSedang),
    ) {
        KartuKostKu(
            warna = MaterialTheme.colorScheme.primary,
            denganBorder = false,
            paddingDalam = Dimens.Jarak,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.beranda_pemasukan_bulan_ini),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .alpha(ALFA_LABEL_DI_ATAS_PRIMER),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_dompet),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(Dimens.UkuranIkonKecil),
                    )
                }
                Text(
                    text = ringkasan.pemasukanBulanIni.formatRupiah(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
        KartuKostKu(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakSection)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.beranda_total_tunggakan),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_peringatan),
                        contentDescription = null,
                        tint = MaterialTheme.kostColors.menunggak,
                        modifier = Modifier.size(Dimens.UkuranIkonKecil),
                    )
                }
                Text(
                    text = ringkasan.totalTunggakan.formatRupiah(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.kostColors.menunggak,
                )
            }
        }
    }
}

private const val ALFA_LABEL_DI_ATAS_PRIMER = 0.9f

@Composable
private fun RingkasanKamar(ringkasan: RingkasanBeranda) {
    val warna = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakSedang)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.JarakSedang)) {
            KartuAngka(
                ikon = R.drawable.ic_pintu,
                warnaLatarIkon = warna.primaryContainer,
                warnaIkon = warna.onSurface,
                label = R.string.beranda_total_kamar,
                nilai = ringkasan.totalKamar,
                warnaNilai = warna.onSurface,
                modifier = Modifier.weight(1f),
            )
            KartuAngka(
                ikon = R.drawable.ic_tempat_tidur,
                warnaLatarIkon = warna.primaryContainer,
                warnaIkon = warna.onSurface,
                label = R.string.beranda_kamar_terisi,
                nilai = ringkasan.kamarTerisi,
                warnaNilai = warna.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.JarakSedang)) {
            KartuAngka(
                ikon = R.drawable.ic_pintu_terbuka,
                warnaLatarIkon = MaterialTheme.kostColors.lunasContainer,
                warnaIkon = MaterialTheme.kostColors.lunas,
                label = R.string.beranda_kamar_kosong,
                nilai = ringkasan.kamarKosong,
                warnaNilai = MaterialTheme.kostColors.lunas,
                modifier = Modifier.weight(1f),
            )
            KartuAngka(
                ikon = R.drawable.ic_penghuni,
                warnaLatarIkon = warna.primaryContainer,
                warnaIkon = warna.onSurface,
                label = R.string.beranda_penghuni_aktif,
                nilai = ringkasan.penghuniAktif,
                warnaNilai = warna.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun KartuAngka(
    @DrawableRes ikon: Int,
    warnaLatarIkon: Color,
    warnaIkon: Color,
    @StringRes label: Int,
    nilai: Int,
    warnaNilai: Color,
    modifier: Modifier = Modifier,
) {
    KartuKostKu(
        paddingDalam = Dimens.PaddingKartuKecil,
        modifier = modifier.height(Dimens.TinggiKartuRingkasan),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.JarakSedang),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Dimens.UkuranKotakIkon)
                    .background(warnaLatarIkon, KostKuShape.Kontrol),
            ) {
                Icon(
                    painter = painterResource(ikon),
                    contentDescription = null,
                    tint = warnaIkon,
                    modifier = Modifier.size(Dimens.UkuranIkon),
                )
            }
            Column {
                Text(
                    text = stringResource(label),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = nilai.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = warnaNilai,
                )
            }
        }
    }
}

@Composable
private fun AksiCepat(aksi: BerandaAksi) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakSedang)) {
        Text(
            text = stringResource(R.string.beranda_aksi_cepat),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
                KartuAksi(R.drawable.ic_tambah_kamar, R.string.aksi_tambah_kamar, aksi.onTambahKamar, Modifier.weight(1f))
                KartuAksi(R.drawable.ic_tambah_penghuni, R.string.aksi_check_in, aksi.onCheckIn, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
                KartuAksi(R.drawable.ic_uang, R.string.aksi_catat_pembayaran, aksi.onCatatPembayaran, Modifier.weight(1f))
                KartuAksi(R.drawable.ic_tagihan, R.string.beranda_lihat_tagihan, aksi.onLihatTagihan, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun KartuAksi(
    @DrawableRes ikon: Int,
    @StringRes label: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KartuKostKu(
        paddingDalam = Dimens.PaddingKartuKecil,
        onClick = onClick,
        modifier = modifier.height(Dimens.TinggiKartuAksi),
    ) {
        Row(
            modifier = Modifier.fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Dimens.UkuranIkonBulat)
                    .background(MaterialTheme.colorScheme.primaryContainer, KostKuShape.Pil),
            ) {
                Icon(
                    painter = painterResource(ikon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(Dimens.UkuranIkonKecil),
                )
            }
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun JudulSection(
    @StringRes judul: Int,
    @StringRes tautan: Int,
    onTautanClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(judul),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(tautan),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(onClick = onTautanClick),
        )
    }
}

@Composable
private fun PerluPerhatian(ringkasan: RingkasanBeranda, aksi: BerandaAksi) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakSedang)) {
        JudulSection(R.string.beranda_perlu_perhatian, R.string.beranda_lihat_semua, aksi.onLihatSemua)
        if (ringkasan.perluPerhatian.isEmpty()) {
            Text(
                text = stringResource(R.string.beranda_tidak_ada_perhatian),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            ringkasan.perluPerhatian.forEach { item ->
                KartuPerhatian(item = item, onClick = { aksi.onPilihPenghuni(item.penghuniId) })
            }
        }
    }
}

@Composable
private fun KartuPerhatian(item: TagihanPerhatian, onClick: () -> Unit) {
    val menunggak = item.status == StatusTagihan.MENUNGGAK
    KartuKostKu(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = judulPenghuni(item.namaPenghuni, item.nomorKamar),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.beranda_jatuh_tempo, item.tanggalJatuhTempo.formatTanggal()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusTagihanBadge(status = item.status, akanJatuhTempo = item.akanJatuhTempo)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        if (menunggak) R.string.beranda_tagihan_menunggak else R.string.beranda_tagihan_akan_jatuh_tempo,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = item.sisa.formatRupiah(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (menunggak) MaterialTheme.kostColors.menunggak else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun AktivitasTerbaru(ringkasan: RingkasanBeranda, aksi: BerandaAksi) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakSedang)) {
        JudulSection(R.string.beranda_aktivitas_terbaru, R.string.beranda_riwayat, aksi.onRiwayat)
        if (ringkasan.aktivitasTerbaru.isEmpty()) {
            Text(
                text = stringResource(R.string.beranda_belum_ada_aktivitas),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            KartuKostKu(paddingDalam = Dimens.TebalBorder, modifier = Modifier.fillMaxWidth()) {
                ringkasan.aktivitasTerbaru.forEachIndexed { indeks, aktivitas ->
                    if (indeks > 0) {
                        HorizontalDivider(thickness = Dimens.TebalBorder, color = MaterialTheme.kostColors.borderHeader)
                    }
                    BarisAktivitas(aktivitas)
                }
            }
        }
    }
}

@Composable
private fun BarisAktivitas(aktivitas: AktivitasPembayaran) {
    val metode = stringResource(
        when (aktivitas.metode) {
            MetodePembayaran.TUNAI -> R.string.metode_tunai
            MetodePembayaran.TRANSFER -> R.string.metode_transfer
        },
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.JarakSedang),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.JarakSedang),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Dimens.UkuranIkonBulat)
                    .background(MaterialTheme.kostColors.lunasContainer, KostKuShape.Pil),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pembayaran_masuk),
                    contentDescription = null,
                    tint = MaterialTheme.kostColors.lunas,
                    modifier = Modifier.size(Dimens.UkuranIkonKecil),
                )
            }
            Column {
                Text(
                    text = aktivitas.namaPenghuni?.let { judulPenghuni(it, aktivitas.nomorKamar) }
                        ?: stringResource(R.string.beranda_aktivitas_tanpa_nama),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.beranda_aktivitas_detail, aktivitas.tanggalBayar.formatTanggal(), metode),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = stringResource(R.string.beranda_aktivitas_nominal, aktivitas.nominal.formatRupiah()),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.kostColors.lunas,
        )
    }
}

/** "Dimas • Kamar 03", atau hanya nama jika nomor kamar tidak ditemukan. */
@Composable
private fun judulPenghuni(nama: String, nomorKamar: String?): String =
    if (nomorKamar == null) nama else stringResource(R.string.beranda_aktivitas_judul, nama, nomorKamar)

private val aksiKosong = BerandaAksi({}, {}, {}, {}, {}, {}, {}, {})

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun BerandaContentPreview() {
    KostKuTheme {
        BerandaContent(
            uiState = BerandaUiState(
                isLoading = false,
                namaKos = "Kos Melati",
                ringkasan = RingkasanBeranda(
                    pemasukanBulanIni = 12_000_000,
                    totalTunggakan = 2_400_000,
                    totalKamar = 20,
                    kamarTerisi = 15,
                    kamarKosong = 5,
                    penghuniAktif = 15,
                    jumlahPerluPerhatian = 2,
                    perluPerhatian = listOf(
                        TagihanPerhatian(1, 3, "Dimas", "03", LocalDate.of(2026, 12, 1), 800_000, StatusTagihan.MENUNGGAK, false),
                        TagihanPerhatian(2, 4, "Andi", "04", LocalDate.of(2026, 12, 10), 800_000, StatusTagihan.BELUM, true),
                    ),
                    aktivitasTerbaru = listOf(
                        AktivitasPembayaran(1, "Rina", "01", LocalDate.of(2026, 12, 5), MetodePembayaran.TRANSFER, 800_000),
                        AktivitasPembayaran(2, "Siti", "05", LocalDate.of(2026, 12, 4), MetodePembayaran.TUNAI, 850_000),
                    ),
                ),
            ),
            aksi = aksiKosong,
        )
    }
}
