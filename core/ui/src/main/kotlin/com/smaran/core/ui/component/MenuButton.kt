package com.smaran.core.ui.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.smaran.core.ui.R
import com.smaran.core.ui.theme.Dimens

/**
 * Opens the side menu. Labelled with the word "Menu" so it is not an unexplained icon.
 * Same outlined style as the other secondary buttons (Cancel, Back), so the one filled
 * button on each page is always the main action.
 */
@Composable
fun MenuButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = Dimens.MinTouchTarget)) {
        Icon(Icons.Filled.Menu, contentDescription = null, modifier = Modifier.size(Dimens.IconSize))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.ui_menu), style = MaterialTheme.typography.labelLarge)
    }
}
