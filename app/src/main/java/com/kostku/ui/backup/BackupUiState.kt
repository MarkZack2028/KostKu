package com.kostku.ui.backup

/**
 * State UI untuk layar Backup dan Restore.
 */
data class BackupUiState(
    val sedangProses: Boolean = false,
    val tampilkanDialogKonfirmasi: Boolean = false,
    val kontenJsonDipilih: String? = null,
    val namaBerkasDipilih: String? = null,
    val pesanSukses: String? = null,
    val pesanError: String? = null,
)
