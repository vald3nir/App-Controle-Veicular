package com.vald3nir.controleveicular.presentation.features.vehicles.home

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
        title = stringResource(R.string.auth_logout_dialog_title),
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
        btnConfirmLabel = stringResource(R.string.auth_logout_confirm_button),
        btnCancelLabel = stringResource(R.string.auth_logout_cancel_button),
        onConfirm = {
            onDismissDialog()
            onConfirm()
        },
        onCancel = onDismissDialog,
    )
}