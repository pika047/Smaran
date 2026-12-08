package com.smaran.feature.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smaran.core.ui.component.MenuButton
import com.smaran.core.ui.theme.Dimens

@Composable
internal fun LanguageRoute(
    onOpenMenu: () -> Unit,
    viewModel: LanguageViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LanguageScreen(
        state = state,
        onOpenMenu = onOpenMenu,
        onChoose = { language ->
            if (viewModel.choose(language)) context.findActivity()?.recreate()
        },
    )
}

@Composable
internal fun LanguageScreen(
    state: LanguageUiState,
    onOpenMenu: () -> Unit,
    onChoose: (AppLanguage?) -> Unit,
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Dimens.ScreenPadding),
        ) {
            Spacer(Modifier.height(Dimens.ItemSpacing))
            MenuButton(onClick = onOpenMenu)
            Spacer(Modifier.height(Dimens.ItemSpacing))
            Text(stringResource(R.string.language_title), style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(Dimens.ItemSpacing))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                contentPadding = PaddingValues(bottom = Dimens.ItemSpacing),
                modifier = Modifier
                    .selectableGroup()
                    .navigationBarsPadding(),
            ) {
                item {
                    LanguageOption(
                        label = stringResource(R.string.language_phone),
                        selected = state.selected == null,
                        onClick = { onChoose(null) },
                    )
                }
                items(AppLanguage.entries) { language ->
                    LanguageOption(
                        label = language.nativeName,
                        selected = state.selected == language,
                        onClick = { onChoose(language) },
                    )
                }
            }
        }
    }
}

/** A large card per language; the chosen one is filled in and ticked. */
@Composable
private fun LanguageOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        colors = if (selected) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        } else {
            CardDefaults.cardColors()
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.MinTouchTarget)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.MinTouchTarget)
                .padding(horizontal = Dimens.ScreenPadding),
        ) {
            Text(label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (selected) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(Dimens.IconSize))
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
