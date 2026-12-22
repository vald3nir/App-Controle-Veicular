package com.vald3nir.controleveicular.presentation.features.vehicles.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.vald3nir.controleveicular.R
import com.vald3nir.toolkit.auth.domain.AuthenticatedUserDTO
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.dialogs.ToolkitAlertDialog
import com.vald3nir.toolkit.designsystem.templates.ToolkitProfileContent

@Composable
internal fun LogoutDialog(
    user: AuthenticatedUserDTO?,
    onConfirm: () -> Unit,
    onDismissDialog: () -> Unit = {},
) {
    ToolkitAlertDialog(
        onDismissRequest = onDismissDialog,
        title = stringResource(R.string.logout_dialog_title),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)) {
                ToolkitProfileContent(
                    userName = user?.name,
                    userEmail = user?.email,
                    isAuthenticated = true,
                    userImageUrl = user?.photoUrl
                )
            }
        },
        btnConfirmLabel = stringResource(R.string.logout_dialog_btn_confirm),
        btnCancelLabel = stringResource(R.string.logout_dialog_btn_cancel),
        onConfirm = {
            onDismissDialog()
            onConfirm()
        },
        onCancel = onDismissDialog,
    )
}