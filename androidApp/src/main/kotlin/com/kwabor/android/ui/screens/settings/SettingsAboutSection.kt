package com.kwabor.android.ui.screens.settings

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.kwabor.android.BuildConfig
import com.kwabor.android.ui.screens.auth.AuthInlineMessage
import com.kwabor.shared.domain.auth.LegalDocumentType
import com.kwabor.shared.i18n.SettingsStrings
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class SettingsAboutActions(
    val loadDocumentUrl: suspend (LegalDocumentType) -> String?,
    val openDocument: (String) -> Boolean,
)

@Composable
internal fun SettingsAboutSection(strings: SettingsStrings, actions: SettingsAboutActions) {
    var requestedDocument by remember { mutableStateOf<LegalDocumentType?>(null) }
    var openFailed by remember { mutableStateOf(false) }

    LaunchedEffect(requestedDocument) {
        val type = requestedDocument ?: return@LaunchedEffect
        openFailed = false
        val url = actions.loadDocumentUrl(type)
        currentCoroutineContext().ensureActive()
        openFailed = url == null || !actions.openDocument(url)
        requestedDocument = null
    }

    SectionHeading(title = strings.aboutSectionTitle)
    Text("${strings.versionLabel} ${BuildConfig.VERSION_NAME}")
    TextButton(
        onClick = { requestedDocument = LegalDocumentType.Terms },
        enabled = requestedDocument == null,
    ) {
        Text(strings.termsDocumentTitle)
    }
    TextButton(
        onClick = { requestedDocument = LegalDocumentType.PrivacyPolicy },
        enabled = requestedDocument == null,
    ) {
        Text(strings.privacyDocumentTitle)
    }
    if (requestedDocument != null) LinearProgressIndicator()
    AuthInlineMessage(message = strings.legalDocumentOpenFailed.takeIf { openFailed }, isError = true)
}
