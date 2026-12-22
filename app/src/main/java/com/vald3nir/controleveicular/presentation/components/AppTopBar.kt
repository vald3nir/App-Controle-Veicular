package com.vald3nir.controleveicular.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitTopBar
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitTopBarWithAvatar

@Composable
internal fun TopBarWithAvatar(title: String, userImageUrl: String?, onAvatarClick: () -> Unit) {
    ToolkitTopBarWithAvatar(
        title = title,
        textCenterAligned = true,
        userImageUrl = userImageUrl,
        onAvatarClick = onAvatarClick
    )
}

@Composable
internal fun TopBar(
    title: String,
    onBackPressed: () -> Unit,
    menuIcon: ImageVector? = null,
    onClickMenu: () -> Unit = {},
) {
    ToolkitTopBar(
        title = title,
        textCenterAligned = true,
        leftIcon = ToolkitIconCatalog.ArrowBack,
        onClickLeftIcon = onBackPressed,
        rightIcon = menuIcon,
        onClickRightIcon = onClickMenu
    )
}